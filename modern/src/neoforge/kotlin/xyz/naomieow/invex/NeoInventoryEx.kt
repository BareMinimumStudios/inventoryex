package xyz.naomieow.invex

import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.GameProfileArgument
import net.minecraft.resources.Identifier
import net.minecraft.server.permissions.Permission
import net.minecraft.server.permissions.PermissionLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.SimpleContainer
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ChestMenu
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.ItemStack
import java.util.UUID
import net.neoforged.bus.api.EventPriority
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.RegisterCommandsEvent
import net.neoforged.neoforge.event.entity.player.PlayerEvent
import net.neoforged.neoforge.server.permission.PermissionAPI
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent
import net.neoforged.neoforge.server.permission.nodes.PermissionNode
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes
import xyz.naomieow.invex.command.SeeCommand

@Mod("invex")
class NeoInventoryEx {
    private val offlineMenus = mutableMapOf<UUID, Any>()
    private fun node(key: String, level: Int?) =
        PermissionNode(Identifier.fromNamespaceAndPath("invex", key.removePrefix("invex.")), PermissionTypes.BOOLEAN, { player, _, _ ->
            level != null && player?.permissions()?.hasPermission(Permission.HasCommandLevel(PermissionLevel.byId(level))) == true
        })

    private val curioView = node(InvExPermissions.CURIOSEE_COMMAND, 2)
    private val curioEdit = node(InvExPermissions.CURIOSEE_MODIFY, 3)
    private val inventoryView = node(InvExPermissions.INVSEE_COMMAND, 2)
    private val inventoryEdit = node(InvExPermissions.INVSEE_MODIFY, 3)
    private val enderView = node(InvExPermissions.ENDSEE_COMMAND, 2)
    private val enderEdit = node(InvExPermissions.ENDSEE_MODIFY, 3)
    private val viewImmune = node(InvExPermissions.IMMUNE_VIEW, null)
    private val editImmune = node(InvExPermissions.IMMUNE_MODIFY, null)

    init {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ::registerCommands)
        NeoForge.EVENT_BUS.addListener(::registerPermissions)
        NeoForge.EVENT_BUS.addListener { event: PlayerEvent.PlayerLoggedInEvent -> offlineMenus.remove(event.entity.uuid) }
    }

    private fun registerPermissions(event: PermissionGatherEvent.Nodes) {
        if (equipmentInstalled()) event.addNodes(curioView, curioEdit)
        event.addNodes(inventoryView, inventoryEdit, enderView, enderEdit, viewImmune, editImmune)
    }

    private fun hasPermission(target: ServerPlayer, permission: PermissionNode<Boolean>): Boolean {
        val online = target.level().server.playerList.getPlayer(target.uuid)
        return if (online != null) PermissionAPI.getPermission(online, permission)
        else PermissionAPI.getOfflinePermission(target.uuid, permission)
    }

    private fun registerCommands(event: RegisterCommandsEvent) {
        if (equipmentInstalled()) {
            val access: (ServerPlayer) -> Boolean = { PermissionAPI.getPermission(it, curioView) }
            event.dispatcher.inspection(Commands.literal("curiosee")
                .requires(visibility(access))
                .then(Commands.argument("target", GameProfileArgument.gameProfile())
                    .suggests(modernNames(access))
                    .executes(SeeCommand.executes(access, { hasPermission(it, viewImmune) }) { viewer, target ->
                        openEquipment(viewer, target, offlineMenus,
                            { hasPermission(viewer, curioView) && !hasPermission(target, viewImmune) },
                            { hasPermission(viewer, curioEdit) && !hasPermission(target, editImmune) })
                    })))
        }
        register(event, "invsee", inventoryView, inventoryEdit, false)
        register(event, "endsee", enderView, enderEdit, true)
    }

    private fun register(
        event: RegisterCommandsEvent,
        name: String,
        view: PermissionNode<Boolean>,
        edit: PermissionNode<Boolean>,
        ender: Boolean
    ) {
        val access: (ServerPlayer) -> Boolean = { PermissionAPI.getPermission(it, view) }
        event.dispatcher.inspection(Commands.literal(name)
            .requires(visibility(access))
            .then(Commands.argument("target", GameProfileArgument.gameProfile())
                .suggests(modernNames(access))
                .executes(SeeCommand.executes(access, { hasPermission(it, viewImmune) }) { viewer, target ->
                    val container = if (ender) target.enderChestInventory else target.inventory
                    val rows = if (ender) 3 else 5
                    val onlineAtOpen = target.level().server.playerList.getPlayer(target.uuid)
                    val offlineSession = Any()
                    val valid = {
                        target.level().server.playerList.getPlayer(target.uuid) === onlineAtOpen &&
                            (onlineAtOpen != null || offlineMenus[target.uuid] === offlineSession) &&
                            PermissionAPI.getPermission(viewer, view) && !hasPermission(target, viewImmune)
                    }
                    val editable = {
                        (ender || viewer !== target) && valid() && PermissionAPI.getPermission(viewer, edit) && !hasPermission(target, editImmune)
                    }
                    val indices = IntArray(rows * 9) { -1 }
                    for (index in 0 until container.containerSize.coerceAtMost(if (ender) 27 else 41)) {
                        indices[if (ender) index else inventoryMenuSlot(index)] = index
                    }
                    val displayed = object : SimpleContainer(indices.size) {
                        override fun getItem(slot: Int): ItemStack =
                            indices.getOrNull(slot)?.takeIf { it >= 0 }?.let(container::getItem) ?: ItemStack.EMPTY

                        override fun setItem(slot: Int, stack: ItemStack) {
                            if (editable()) indices.getOrNull(slot)?.takeIf { it >= 0 }?.let { container.setItem(it, stack) }
                        }

                        override fun removeItem(slot: Int, amount: Int): ItemStack =
                            if (editable()) indices.getOrNull(slot)?.takeIf { it >= 0 }
                                ?.let { container.removeItem(it, amount) } ?: ItemStack.EMPTY else ItemStack.EMPTY

                        override fun removeItemNoUpdate(slot: Int): ItemStack =
                            if (editable()) indices.getOrNull(slot)?.takeIf { it >= 0 }
                                ?.let(container::removeItemNoUpdate) ?: ItemStack.EMPTY else ItemStack.EMPTY

                        override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean =
                            indices.getOrNull(slot)?.let { it >= 0 && target.accepts(it, stack) } == true && editable()

                        override fun setChanged() = container.setChanged()
                    }
                    if (onlineAtOpen == null && offlineMenus.putIfAbsent(target.uuid, offlineSession) != null) return@executes false
                    val opened = viewer.openMenu(SimpleMenuProvider({ id, inventory, _ ->
                        InventoryMenu(id, inventory, displayed, rows, indices, valid, editable) { edited ->
                            val wasCurrent = offlineMenus.remove(target.uuid, offlineSession)
                            if (edited && wasCurrent && target.level().server.playerList.getPlayer(target.uuid) == null) {
                                target.saveOfflineInventory()
                            }
                        }
                    }, target.displayName ?: target.name)).isPresent
                    if (!opened) offlineMenus.remove(target.uuid, offlineSession)
                    if (opened && onlineAtOpen == null) {
                        viewer.containerMenu.watchOfflineSlots(indices.size) {
                            if (offlineMenus[target.uuid] === offlineSession) target.saveOfflineInventory()
                        }
                    }
                    opened
                })), shortcut = name != "invsee" || !ModList.get().isLoaded("neoessentials"))
    }
}

private class InventoryMenu(
    id: Int,
    inventory: Inventory,
    container: SimpleContainer,
    rows: Int,
    indices: IntArray,
    private val valid: () -> Boolean,
    private val editable: () -> Boolean,
    private val close: (Boolean) -> Unit
) : ChestMenu(if (rows == 3) MenuType.GENERIC_9x3 else MenuType.GENERIC_9x5, id, inventory, container, rows) {
    private var edited = false

    init {
        for (i in indices.indices) {
            val original = slots[i]
            slots[i] = object : InspectionSlot(container, i, original.x, original.y) {
                override fun mayPlace(stack: ItemStack): Boolean = container.canPlaceItem(i, stack)
                override fun getMaxStackSize(): Int = if (indices[i] in 36..39) 1 else super.getMaxStackSize()
                override fun mayPickup(player: Player): Boolean = indices[i] >= 0 && editable()
            }.apply { index = i }
        }
    }

    override fun stillValid(player: Player): Boolean = valid()

    override fun clicked(slotId: Int, button: Int, type: ContainerInput, player: Player) {
        if (!editable()) {
            // Cross-slot actions can mutate stacks in place, bypassing container setters.
            broadcastFullState()
            return
        }
        super.clicked(slotId, button, type, player)
        edited = true
    }

    override fun removed(player: Player) {
        super.removed(player)
        close(edited)
    }
}
