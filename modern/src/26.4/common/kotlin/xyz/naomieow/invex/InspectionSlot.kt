package xyz.naomieow.invex

import net.minecraft.commands.CommandSourceStack
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.permissions.PermissionProviderCheck
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion
import net.minecraft.world.Container
import net.minecraft.world.inventory.Slot

open class InspectionSlot(container: Container, index: Int, x: Int, y: Int) :
    Slot(container, index, x, y, Section.CONTAINER)

// 26.4 serializes command requirements. Check custom nodes on the server before
// suggesting names or resolving a profile, including non-operator staff grants.
fun visibility(access: (ServerPlayer) -> Boolean) = PermissionProviderCheck.ALWAYS_PASS.cast<CommandSourceStack>()

fun modernNames(access: (ServerPlayer) -> Boolean) = ServerOnlyCustomSuggestion { server, context, builder ->
    val player = context.source.entity() as? ServerPlayer
    if (player != null && access(player)) suggestPlayers(server, builder) else builder.buildFuture()
}.toBrigadier<CommandSourceStack>()
