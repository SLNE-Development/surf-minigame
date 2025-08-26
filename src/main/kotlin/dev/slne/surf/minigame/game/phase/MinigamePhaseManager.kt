package dev.slne.surf.minigame.game.phase

import dev.slne.surf.minigame.game.Minigame
import dev.slne.surf.minigame.game.MinigameEndReason
import dev.slne.surf.minigame.game.phase.defaultphases.EndGamePhase
import dev.slne.surf.minigame.game.phase.defaultphases.IngamePhase
import dev.slne.surf.minigame.game.phase.defaultphases.LobbyPhase
import dev.slne.surf.surfapi.core.api.util.objectListOf
import kotlinx.coroutines.*
import org.gradle.internal.impldep.kotlinx.coroutines.CoroutineScope
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class MinigamePhaseManager(
    val game: Minigame,
) {
    private val phases = objectListOf<MinigamePhase>()
    private var phaseJob: Job? = null

    fun addPhase(phase: MinigamePhase) {
        check(!isRunning) { "Cannot add phases while phases are running!" }

        phases.add(phase)
    }

    fun addDefaultPhases(
        lobbyDuration: Duration = 15.seconds,
        ingameDuration: Duration = 15.minutes,
        endDuration: Duration = 15.seconds
    ) {
        addPhase(LobbyPhase(game, lobbyDuration))
        addPhase(IngamePhase(game, ingameDuration))
        addPhase(EndGamePhase(game, endDuration))
    }

    var currentPhase: MinigamePhase? = null
        private set

    var isRunning: Boolean = false
        private set

    suspend fun prepareGame() {
        check(!isRunning) { "Cannot prepare game while phases are running!" }

        isRunning = true

        runPhasesSequentially { phase ->
            phase.prepare()
        }
    }

    suspend fun startGame() {
        check(isRunning) { "Game is not running" }

        runPhasesSequentially { phase ->
            phase.start()
        }
    }

    suspend fun endGame(reason: MinigameEndReason) {
        check(isRunning) { "Game is not running" }

        runPhasesSequentially { phase ->
            phase.end(reason)
        }

        isRunning = false
    }

    suspend fun resetGame() {
        runPhasesSequentially { phase ->
            phase.reset()
        }
    }

    private suspend fun runPhasesSequentially(action: suspend (MinigamePhase) -> Unit) {
        val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

        phaseJob = scope.launch {
            for (phase in phases) {
                try {
                    currentPhase = phase
                    action(phase)
                } catch (e: CancellationException) {
                    currentPhase = null
                    throw e
                }

                yield()
            }
        }.also {
            it.join()
        }
    }

    suspend fun cancelImmediately() {
        phaseJob?.cancelAndJoin()

        phaseJob = null
        currentPhase = null

        resetGame()

        isRunning = false
    }
}