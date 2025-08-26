package dev.slne.surf.minigame

import com.github.shynixn.mccoroutine.folia.SuspendingJavaPlugin
import dev.slne.surf.minigame.game.Minigame
import dev.slne.surf.minigame.game.phase.MinigamePhaseManager

val plugin get() = SurfMinigame.instance.plugin

class SurfMinigame(
    val plugin: SuspendingJavaPlugin
) {
    var currentGame: Minigame? = null
    var phaseManager: MinigamePhaseManager? = null

    companion object {
        lateinit var instance: SurfMinigame

        fun initialize(plugin: SuspendingJavaPlugin) {
            instance = SurfMinigame(plugin)
        }
    }
}