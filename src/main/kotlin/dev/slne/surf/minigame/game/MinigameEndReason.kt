package dev.slne.surf.minigame.game

import dev.slne.surf.surfapi.core.api.messages.builder.SurfComponentBuilder

open class MinigameEndReason(val reason: SurfComponentBuilder.() -> Unit) {
    data object TimeUp : MinigameEndReason({
        variableValue("Die Zeit ist abgelaufen.")
    })
}