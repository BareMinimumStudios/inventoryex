package xyz.naomieow.invex

import eu.pb4.sgui.api.ClickType as SguiClickType
import eu.pb4.sgui.api.gui.SimpleGui
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.GameProfileArgument
import net.minecraft.server.level.ServerPlayer
import me.lucko.fabric.api.permissions.v0.Permissions
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import xyz.naomieow.invex.command.SeeCommand
import java.util.UUID

object ModernFabric : ModInitializer {
    private val offlineSessions = mutableMapOf<UUID, Any>()

    override fun onInitialize() {
        ServerPlayConnectionEvents.JOIN.register { listener, _, _ ->
            offlineSessions.remove(listener.player.uuid)
        }
        CommandRegistrationCallback.EVENT.register { dispatcher, _, _ ->
            for ((name, ender) in listOf("invsee" to false, "endsee" to true)) {
                dispatcher.register(Commands.literal(name)
                    .requires { it.player != null && Permissions.check(it, if (ender) InvExPermissions.ENDSEE_COMMAND else InvExPermissions.INVSEE_COMMAND, 2) }
                    .then(Commands.argument("target", GameProfileArgument.gameProfile())
                        .executes(SeeCommand.executes({ Permissions.check(it, InvExPermissions.IMMUNE_VIEW, false) }) { viewer, target ->
                            open(viewer, target, ender)
                        })))
            }
        }
    }

    private fun open(viewer: ServerPlayer, target: ServerPlayer, ender: Boolean): Boolean {
        val players = target.level().server.playerList
        val online = players.getPlayer(target.uuid)
        val token = Any()
        if (online == null && offlineSessions.putIfAbsent(target.uuid, token) != null) return false
        fun valid() = players.getPlayer(target.uuid) === online &&
            (online != null || offlineSessions[target.uuid] === token) && Permissions.check(viewer, if (ender) InvExPermissions.ENDSEE_COMMAND else InvExPermissions.INVSEE_COMMAND, 2) &&
            !Permissions.check(target, InvExPermissions.IMMUNE_VIEW, false)
        fun editable() = valid() && Permissions.check(viewer, if (ender) InvExPermissions.ENDSEE_MODIFY else InvExPermissions.INVSEE_MODIFY, 3) &&
            !Permissions.check(target, InvExPermissions.IMMUNE_MODIFY, false) && (ender || viewer !== target)
        val container = if (ender) target.enderChestInventory else target.inventory
        val gui = object : SimpleGui(if (ender) MenuType.GENERIC_9x3 else MenuType.GENERIC_9x5, viewer, false) {
            private var edited = false

            override fun onAnyClick(index: Int, type: SguiClickType?, action: ContainerInput?): Boolean {
                if (!editable()) return false
                edited = true
                return true
            }

            override fun onTick() {
                if (!valid()) close()
            }

            override fun onRemoved() {
                if (offlineSessions.remove(target.uuid, token) && edited) target.saveOfflineInventory()
                super.onRemoved()
            }
        }
        gui.title = target.displayName
        repeat(container.containerSize.coerceAtMost(if (ender) 27 else 41)) { index ->
            gui.setSlot(if (ender) index else inventoryMenuSlot(index), object : Slot(container, index, 0, 0) {
                override fun mayPlace(stack: ItemStack) = editable()
                override fun mayPickup(player: Player) = editable()
            })
        }
        return gui.open().also { if (!it) offlineSessions.remove(target.uuid, token) }
    }
}
