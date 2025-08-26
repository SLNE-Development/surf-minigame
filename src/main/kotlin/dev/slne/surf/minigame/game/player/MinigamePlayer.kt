package dev.slne.surf.minigame.game.player

import dev.slne.surf.surfapi.bukkit.api.extensions.server
import java.util.*

data class MinigamePlayer(
    val uuid: UUID,
) {
    val bukkitPlayer get() = server.getPlayer(uuid)
}