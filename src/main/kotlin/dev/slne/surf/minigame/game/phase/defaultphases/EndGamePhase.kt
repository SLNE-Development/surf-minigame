package dev.slne.surf.minigame.game.phase.defaultphases

import dev.slne.surf.minigame.game.Minigame
import dev.slne.surf.minigame.game.MinigameEndReason
import dev.slne.surf.minigame.game.phase.MinigamePhase
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

open class EndGamePhase(
    game: Minigame,
    duration: Duration
) : MinigamePhase(game, duration) {
    override suspend fun start() {
        game.stopGame(MinigameEndReason.TimeUp)
        game.teleportToLobby()

        for (time in duration.inWholeSeconds downTo 0) {
            sendActionbarTimerAndPlaySound(time)

            delay(1.seconds)
        }
    }
}