package xyz.naomieow.invex

import eu.pb4.trinkets.api.TrinketSlotUtils
import eu.pb4.trinkets.api.TrinketsApi
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack

fun equipmentInstalled() = FabricLoader.getInstance().isModLoaded("trinkets_updated")

fun equipmentSlots(target: ServerPlayer): EquipmentLayout? {
    val attachment = TrinketsApi.getAttachment(target) ?: return null
    val groups = attachment.inventories.toMap()
    val sizes = groups.mapValues { it.value.containerSize }
    val slots = groups.values.flatMap { inventory ->
        List(inventory.containerSize) { i ->
            val access = inventory.getOrCreateSlotAccess(i)
            object : Slot(inventory, i, 0, 0, Section.CONTAINER) {
                override fun mayPlace(stack: ItemStack) = TrinketSlotUtils.mayPlace(access, stack)
                override fun mayPickup(player: Player) = TrinketSlotUtils.mayPickup(access, item)
                override fun getMaxStackSize(stack: ItemStack) = access.maxStackSize(stack)
            }
        }
    }
    return EquipmentLayout("Trinkets", slots) {
        groups.size == attachment.inventories.size && groups.all { (id, inv) ->
            attachment.inventories[id] === inv && inv.containerSize == sizes[id]
        }
    }
}
