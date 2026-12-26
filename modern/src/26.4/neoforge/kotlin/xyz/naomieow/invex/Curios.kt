package xyz.naomieow.invex

import net.minecraft.server.level.ServerPlayer
import net.neoforged.fml.ModList
import top.theillusivec4.curios.api.CuriosApi
import top.theillusivec4.curios.common.inventory.CurioSlot

fun equipmentInstalled() = ModList.get().isLoaded("curios")

fun equipmentSlots(target: ServerPlayer): EquipmentLayout? {
    val inventory = CuriosApi.getCuriosInventoryOrNull(target) ?: return null
    val groups = inventory.curios.toMap()
    val sizes = groups.mapValues { it.value.slots }
    val slots = groups.flatMap { (id, group) ->
        List(group.slots) { i ->
            CurioSlot(target, group.stacks, i, id, 0, 0, group.renders, group.activeStates,
                group.canToggleRendering(), false)
        }
    }
    return EquipmentLayout("Curios", slots) {
        groups.size == inventory.curios.size && groups.all { (id, group) ->
            inventory.curios[id] === group && group.slots == sizes[id]
        }
    }
}
