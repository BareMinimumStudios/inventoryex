package xyz.naomieow.invex

import eu.pb4.sgui.api.ClickType as SguiClickType
import eu.pb4.sgui.api.gui.SimpleGui
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.GameProfileArgument
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.MenuType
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
            if (equipmentInstalled()) {
                val view = InvExPermissions.TRINKETSEE_COMMAND
                val access: (ServerPlayer) -> Boolean = { FabricAccess.check(it, view, 2) }
                dispatcher.inspection(Commands.literal("trinketsee")
                    .requires(visibility(access))
                    .then(Commands.argument("target", GameProfileArgument.gameProfile())
                        .suggests(modernNames(access))
                        .executes(SeeCommand.executes(access, { FabricAccess.check(it, InvExPermissions.IMMUNE_VIEW, false) }) { viewer, target ->
                            openEquipment(viewer, target, offlineSessions,
                                { FabricAccess.check(viewer, view, 2) && !FabricAccess.check(target, InvExPermissions.IMMUNE_VIEW, false) },
                                { FabricAccess.check(viewer, InvExPermissions.TRINKETSEE_MODIFY, 3) && !FabricAccess.check(target, InvExPermissions.IMMUNE_MODIFY, false) })
                        })))
            }
            for ((name, ender) in listOf("invsee" to false, "endsee" to true)) {
                val access: (ServerPlayer) -> Boolean = { FabricAccess.check(it, if (ender) InvExPermissions.ENDSEE_COMMAND else InvExPermissions.INVSEE_COMMAND, 2) }
                dispatcher.inspection(Commands.literal(name)
                    .requires(visibility(access))
                    .then(Commands.argument("target", GameProfileArgument.gameProfile())
                        .suggests(modernNames(access))
                        .executes(SeeCommand.executes(access, { FabricAccess.check(it, InvExPermissions.IMMUNE_VIEW, false) }) { viewer, target ->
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
            (online != null || offlineSessions[target.uuid] === token) && FabricAccess.check(viewer, if (ender) InvExPermissions.ENDSEE_COMMAND else InvExPermissions.INVSEE_COMMAND, 2) &&
            !FabricAccess.check(target, InvExPermissions.IMMUNE_VIEW, false)
        fun editable() = valid() && FabricAccess.check(viewer, if (ender) InvExPermissions.ENDSEE_MODIFY else InvExPermissions.INVSEE_MODIFY, 3) &&
            !FabricAccess.check(target, InvExPermissions.IMMUNE_MODIFY, false) && (ender || viewer !== target)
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
            gui.setSlot(if (ender) index else inventoryMenuSlot(index), object : InspectionSlot(container, index, 0, 0) {
                override fun mayPlace(stack: ItemStack) = editable() && target.accepts(index, stack)
                override fun getMaxStackSize(): Int = if (index in 36..39) 1 else super.getMaxStackSize()
                override fun mayPickup(player: Player) = editable()
            })
        }
        return gui.open().also { opened ->
            if (!opened) offlineSessions.remove(target.uuid, token)
            else if (online == null) viewer.containerMenu.watchOfflineSlots(if (ender) 27 else 41) {
                if (offlineSessions[target.uuid] === token) target.saveOfflineInventory()
            }
        }
    }
}
