package xyz.naomieow.invex

import com.mojang.authlib.GameProfile
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.player.Player

expect fun Player.`invex$saveData`()
expect fun MinecraftServer.getOfflinePlayer(gameProfile: GameProfile): ServerPlayer?
fun inventoryMenuSlot(index: Int): Int = when (index) {
    in 0..8 -> index + 27
    in 9..35 -> index - 9
    else -> index
}