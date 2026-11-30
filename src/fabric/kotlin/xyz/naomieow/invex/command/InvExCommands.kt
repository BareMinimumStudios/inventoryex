package xyz.naomieow.invex.command

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.suggestion.SuggestionProvider
import me.lucko.fabric.api.permissions.v0.Permissions
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.GameProfileArgument
import net.minecraft.world.level.storage.LevelResource
import java.util.UUID
import xyz.naomieow.invex.InvEx
import xyz.naomieow.invex.InvExPermissions
import xyz.naomieow.invex.gui.AccSeeGUI
import xyz.naomieow.invex.gui.EndSeeGUI
import xyz.naomieow.invex.gui.InvSeeGUI
import xyz.naomieow.invex.gui.TrinketSeeGUI
import xyz.naomieow.invex.trinketsCompatLoaded

object InvExCommands {
    // TODO(naomieow): Custom ArgumentType that pulls from offline players too instead of
    // a string suggestion provider
    val SUGGEST_NAMES = SuggestionProvider<CommandSourceStack> { ctx, builder ->
        val stringReader = StringReader(ctx.input)
        stringReader.cursor = builder.start
        val prefix = stringReader.readString()

        ctx.source.server.getWorldPath(LevelResource.PLAYER_DATA_DIR).toFile()
            .listFiles { file -> file.extension == "dat" }
            .orEmpty()
            .asSequence()
            .mapNotNull { file ->
                val uuid = runCatching { UUID.fromString(file.nameWithoutExtension) }.getOrNull()
                uuid?.let { ctx.source.server.profileCache?.get(it)?.orElse(null)?.name }
            }
            .plus(ctx.source.onlinePlayerNames.asSequence())
            .filter { it.startsWith(prefix, true) }
            .distinctBy { it.lowercase() }
            .forEach(builder::suggest)

        builder.buildFuture()
    }

    val invsee = Commands.literal("invsee")
        .requires(Permissions.require(InvExPermissions.INVSEE_COMMAND, 2))
        .then(
        Commands.argument("target", GameProfileArgument.gameProfile())
            .suggests(SUGGEST_NAMES)
            .executes(SeeCommand.executes({ Permissions.check(it, InvExPermissions.IMMUNE_VIEW, false) }) { player, target ->
                InvSeeGUI(player, target).open()
            })
        )!!

    val endsee = Commands.literal("endsee")
        .requires(Permissions.require(InvExPermissions.ENDSEE_COMMAND, 2))
        .then(
            // TODO(naomieow): Custom ArgumentType that pulls from offline players too
            Commands.argument("target", GameProfileArgument.gameProfile())
                .suggests(SUGGEST_NAMES)
                .executes(SeeCommand.executes({ Permissions.check(it, InvExPermissions.IMMUNE_VIEW, false) }) { player, target ->
                    EndSeeGUI(player, target).open()
                })
        )!!

    val trinketsee = Commands.literal("trinketsee")
        .requires(Permissions.require(InvExPermissions.TRINKETSEE_COMMAND, 2))
        .then(
            // TODO(naomieow): Custom ArgumentType that pulls from offline players too
            Commands.argument("target", GameProfileArgument.gameProfile())
                .suggests(SUGGEST_NAMES)
                .executes(SeeCommand.executes({ Permissions.check(it, InvExPermissions.IMMUNE_VIEW, false) }) { player, target ->
                    TrinketSeeGUI(player, target).open()
                })
        )!!

    val accsee = Commands.literal("accsee")
        .requires(Permissions.require(InvExPermissions.ACCSEE_COMMAND, 2))
        .then(
            // TODO(naomieow): Custom ArgumentType that pulls from offline players too
            Commands.argument("target", GameProfileArgument.gameProfile())
                .suggests(SUGGEST_NAMES)
                .executes(SeeCommand.executes({ Permissions.check(it, InvExPermissions.IMMUNE_VIEW, false) }) { player, target ->
                    AccSeeGUI(player, target).open()
                })
        )!!

    fun registerCommands() {
        CommandRegistrationCallback.EVENT.register { dispatcher, registry, env ->
            dispatcher.register(invsee)
            dispatcher.register(endsee)
            if (InvEx.isModLoaded("trinkets") && !trinketsCompatLoaded()) {
                dispatcher.register(trinketsee)
            }
            if (InvEx.isModLoaded("accessories")) {
                dispatcher.register(accsee)
            }
        }
    }
}