package xyz.naomieow.invex

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.builder.LiteralArgumentBuilder

fun <S> CommandDispatcher<S>.inspection(
    command: LiteralArgumentBuilder<S>, shortcut: Boolean = true
) {
    val node = command.build()
    register(LiteralArgumentBuilder.literal<S>("invex").then(node))
    // A redirect keeps another mod's argument nodes out of the dedicated command.
    if (shortcut && root.getChild(node.name) == null) {
        register(LiteralArgumentBuilder.literal<S>(node.name).requires(node.requirement).redirect(node))
    }
}
