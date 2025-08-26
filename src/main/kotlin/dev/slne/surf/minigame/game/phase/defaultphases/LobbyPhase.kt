package dev.slne.surf.minigame.game.phase.defaultphases

import dev.slne.surf.minigame.game.Minigame
import dev.slne.surf.minigame.game.phase.MinigamePhase
import dev.slne.surf.minigame.game.player.MinigamePlayer
import dev.slne.surf.surfapi.bukkit.api.extensions.server
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

open class LobbyPhase(
    game: Minigame,
    duration: Duration
) : MinigamePhase(game, duration) {

    override suspend fun prepare() {
        game.teleportToLobby()
    }

    override suspend fun start() {
        game.setPlayers(server.onlinePlayers.map { MinigamePlayer(it.uniqueId) })

        for (time in duration.inWholeSeconds downTo 1) {
            if (!game.active) {
                break
            }

            sendActionbarTimerAndPlaySound(time)

            delay(1.seconds)
        }
    }

}