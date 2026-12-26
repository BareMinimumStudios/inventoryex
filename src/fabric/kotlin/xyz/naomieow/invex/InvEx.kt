package xyz.naomieow.invex

import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
import xyz.naomieow.invex.gui.SeeGUI
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import xyz.naomieow.invex.command.InvExCommands

const val MOD_ID: String = "invex"
const val MOD_NAME: String = "InvEx"

object InvEx :
	ModInitializer,
	Logger by LoggerFactory.getLogger(MOD_NAME)
{
	override fun onInitialize() {
		InvExCommands.registerCommands()
        ServerPlayConnectionEvents.JOIN.register { listener, _, _ ->
            SeeGUI.invalidate(listener.player.uuid)
        }
		info("Peeping at player's inventories since 1984!")
	}

	fun isModLoaded(id: String): Boolean {
		return FabricLoader.getInstance().isModLoaded(id)
	}
}