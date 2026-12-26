package xyz.naomieow.invex

import com.mojang.authlib.GameProfile
import java.util.UUID
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ClientInformation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.players.NameAndId
import net.minecraft.util.ProblemReporter
import xyz.naomieow.invex.mixin.PlayerStorageAccessor
import net.minecraft.world.level.storage.TagValueInput

private fun MinecraftServer.playerStorage() = (this as PlayerStorageAccessor).`invex$getPlayerStorage`()

fun MinecraftServer.getOfflinePlayer(profile: NameAndId): ServerPlayer? {
    playerList.getPlayer(profile.id())?.let { return it }
    val saved = playerStorage().load(profile).orElse(null) ?: return null
    val dimension = Identifier.tryParse(saved.getStringOr("Dimension", "minecraft:overworld"))
    val level = dimension?.let { getLevel(ResourceKey.create(Registries.DIMENSION, it)) } ?: return null
    return ServerPlayer(this, level, GameProfile(profile.id(), profile.name()), ClientInformation.createDefault()).apply {
        load(TagValueInput.create(ProblemReporter.DISCARDING, registryAccess(), saved))
    }
}

fun ServerPlayer.saveOfflineInventory() {
    val server = level().server
    if (server.playerList.getPlayer(uuid) == null) server.playerStorage().save(this)
}

fun inventoryMenuSlot(index: Int): Int = when (index) {
    in 0..8 -> index + 27
    in 9..35 -> index - 9
    else -> index
}

fun MinecraftServer.cachedName(id: UUID): String? = services().nameToIdCache().get(id).orElse(null)?.name()
