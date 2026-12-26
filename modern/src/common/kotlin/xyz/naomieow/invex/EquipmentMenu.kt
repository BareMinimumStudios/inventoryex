package xyz.naomieow.invex

import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.SimpleContainer
import net.minecraft.world.SimpleMenuProvider
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ChestMenu
import net.minecraft.world.inventory.ContainerInput
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.inventory.Slot
import java.util.UUID

class EquipmentLayout(val name: String, val slots: List<Slot>, val current: () -> Boolean)

fun openEquipment(
    viewer: ServerPlayer, target: ServerPlayer, sessions: MutableMap<UUID, Any>,
    canView: () -> Boolean, canEdit: () -> Boolean
): Boolean {
    val layout = equipmentSlots(target) ?: return false
    val size = layout.slots.size
    if (size !in 1..54) {
        viewer.sendSystemMessage(Component.literal("${layout.name} has $size slots. Supported range is 1 to 54."))
        return false
    }
    val players = target.level().server.playerList
    val online = players.getPlayer(target.uuid)
    val token = Any()
    if (online == null && sessions.putIfAbsent(target.uuid, token) != null) return false
    fun valid() = players.getPlayer(target.uuid) === online &&
        (online != null || sessions[target.uuid] === token) && canView() && layout.current()
    val title = Component.literal("${layout.name} - ").append(target.name)
    var opened = false
    try {
        opened = viewer.openMenu(SimpleMenuProvider({ id, inventory, _ ->
            object : ChestMenu(MenuType.GENERIC_9x6, id, inventory, SimpleContainer(54), 6) {
                init {
                    layout.slots.forEachIndexed { index, slot ->
                        slot.index = index
                        slots[index] = slot
                    }
                }

                override fun stillValid(player: Player) = valid()

                override fun clicked(slotId: Int, button: Int, type: ContainerInput, player: Player) {
                    // Only ordinary pickup/placement can use the equipment mod's own slot checks.
                    if (!valid() || !canEdit() || type != ContainerInput.PICKUP ||
                        slotId !in slots.indices || slotId in size until 54) {
                        broadcastFullState()
                        return
                    }
                    super.clicked(slotId, button, type, player)
                    if (online == null && sessions[target.uuid] === token) target.saveOfflineInventory()
                    if (!layout.current()) viewer.closeContainer()
                }

                override fun removed(player: Player) {
                    sessions.remove(target.uuid, token)
                    super.removed(player)
                }
            }
        }, title)).isPresent
        return opened
    } finally {
        if (!opened) sessions.remove(target.uuid, token)
    }
}
