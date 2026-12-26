package xyz.naomieow.invex

import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.permissions.PermissionLevel

object FabricAccess {
    private val nodes = mutableMapOf<String, Identifier>()
    private fun id(key: String) = nodes.getOrPut(key) {
        Identifier.fromNamespaceAndPath("invex", key.removePrefix("invex."))
    }

    fun check(player: ServerPlayer, key: String, level: Int) =
        (player as PermissionContextOwner).checkPermission(id(key), PermissionLevel.byId(level))

    fun check(player: ServerPlayer, key: String, fallback: Boolean) =
        (player as PermissionContextOwner).checkPermission(id(key), fallback)
}
