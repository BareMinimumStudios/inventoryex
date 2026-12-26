package xyz.naomieow.invex

import com.mojang.brigadier.suggestion.SuggestionProvider
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ContainerListener
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.storage.LevelResource
import java.util.UUID
import java.util.WeakHashMap

private data class Names(val time: Long, val values: List<String>)
private val cachedNames = WeakHashMap<MinecraftServer, Names>()

val playerNames = SuggestionProvider<CommandSourceStack> { context, builder ->
    suggestPlayers(context.source.server, builder)
}

fun suggestPlayers(server: MinecraftServer, builder: SuggestionsBuilder) = with(builder) {
    val now = System.nanoTime()
    val names = cachedNames[server]?.takeIf { now - it.time < 30_000_000_000L } ?: run {
        val files = server.getWorldPath(LevelResource.PLAYER_DATA_DIR).toFile().listFiles().orEmpty()
        val values = files.mapNotNull { file ->
            if (file.extension != "dat") return@mapNotNull null
            val id = runCatching { UUID.fromString(file.nameWithoutExtension) }.getOrNull()
            id?.let { server.cachedName(it) }
        }
        Names(now, values).also { cachedNames[server] = it }
    }
    (server.playerList.players.asSequence().map { it.scoreboardName } + names.values)
        .filter { it.startsWith(builder.remaining, true) }
        .distinctBy { it.lowercase() }
        .forEach(builder::suggest)
    builder.buildFuture()
}

// Player inventory indices 36..39 correspond to vanilla menu slots 8..5.
fun ServerPlayer.accepts(index: Int, stack: ItemStack): Boolean =
    index !in 36..39 || (inventoryMenu as AbstractContainerMenu).getSlot(44 - index).mayPlace(stack)

fun AbstractContainerMenu.watchOfflineSlots(size: Int, persist: () -> Unit) {
    // A shift-click can report many slots for the same completed transaction.
    val saved = List(size) { getSlot(it).item.copy() }.toMutableList()
    var ready = false
    addSlotListener(object : ContainerListener {
        override fun slotChanged(menu: AbstractContainerMenu, index: Int, stack: ItemStack) {
            if (!ready || index !in saved.indices || ItemStack.matches(saved[index], stack)) return
            persist()
            for (i in saved.indices) saved[i] = menu.getSlot(i).item.copy()
        }
        override fun dataChanged(menu: AbstractContainerMenu, index: Int, value: Int) = Unit
    })
    ready = true
}
