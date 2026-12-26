package xyz.naomieow.invex

import java.util.function.Predicate
import net.minecraft.commands.CommandSourceStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.Container
import net.minecraft.world.inventory.Slot

open class InspectionSlot(container: Container, index: Int, x: Int, y: Int) :
    Slot(container, index, x, y)

fun visibility(access: (ServerPlayer) -> Boolean) = Predicate<CommandSourceStack> { it.player?.let(access) == true }

fun modernNames(access: (ServerPlayer) -> Boolean) = playerNames
