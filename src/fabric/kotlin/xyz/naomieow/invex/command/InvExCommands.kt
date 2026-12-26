package xyz.naomieow.invex.command

import xyz.naomieow.invex.inspection
import xyz.naomieow.invex.playerNames
import me.lucko.fabric.api.permissions.v0.Permissions
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.GameProfileArgument
import xyz.naomieow.invex.InvEx
import xyz.naomieow.invex.InvExPermissions
import xyz.naomieow.invex.gui.AccSeeGUI
import xyz.naomieow.invex.gui.EndSeeGUI
import xyz.naomieow.invex.gui.InvSeeGUI
import xyz.naomieow.invex.gui.TrinketSeeGUI
import xyz.naomieow.invex.trinketsCompatLoaded

object InvExCommands {
    val invsee = Commands.literal("invsee")
        .requires(Permissions.require(InvExPermissions.INVSEE_COMMAND, 2))
        .then(
        Commands.argument("target", GameProfileArgument.gameProfile())
            .suggests(playerNames)
            .executes(SeeCommand.executes({ Permissions.check(it, InvExPermissions.IMMUNE_VIEW, false) }) { player, target ->
                InvSeeGUI(player, target).open()
            })
        )!!

    val endsee = Commands.literal("endsee")
        .requires(Permissions.require(InvExPermissions.ENDSEE_COMMAND, 2))
        .then(
            Commands.argument("target", GameProfileArgument.gameProfile())
                .suggests(playerNames)
                .executes(SeeCommand.executes({ Permissions.check(it, InvExPermissions.IMMUNE_VIEW, false) }) { player, target ->
                    EndSeeGUI(player, target).open()
                })
        )!!

    val trinketsee = Commands.literal("trinketsee")
        .requires(Permissions.require(InvExPermissions.TRINKETSEE_COMMAND, 2))
        .then(
            Commands.argument("target", GameProfileArgument.gameProfile())
                .suggests(playerNames)
                .executes(SeeCommand.executes({ Permissions.check(it, InvExPermissions.IMMUNE_VIEW, false) }) { player, target ->
                    TrinketSeeGUI(player, target).open()
                })
        )!!

    val accsee = Commands.literal("accsee")
        .requires(Permissions.require(InvExPermissions.ACCSEE_COMMAND, 2))
        .then(
            Commands.argument("target", GameProfileArgument.gameProfile())
                .suggests(playerNames)
                .executes(SeeCommand.executes({ Permissions.check(it, InvExPermissions.IMMUNE_VIEW, false) }) { player, target ->
                    AccSeeGUI(player, target).open()
                })
        )!!

    fun registerCommands() {
        CommandRegistrationCallback.EVENT.register { dispatcher, registry, env ->
            dispatcher.inspection(invsee)
            dispatcher.inspection(endsee)
            if (InvEx.isModLoaded("trinkets") && !trinketsCompatLoaded()) {
                dispatcher.inspection(trinketsee)
            }
            if (InvEx.isModLoaded("accessories")) {
                dispatcher.inspection(accsee)
            }
        }
    }
}