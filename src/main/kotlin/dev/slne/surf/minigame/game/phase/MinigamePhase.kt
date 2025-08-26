package dev.slne.surf.minigame.game.phase

import com.github.shynixn.mccoroutine.folia.entityDispatcher
import dev.slne.surf.minigame.game.Minigame
import dev.slne.surf.minigame.game.MinigameEndReason
import dev.slne.surf.minigame.game.phase.lifecycle.NoOpLifecycle
import dev.slne.surf.minigame.game.phase.lifecycle.PhaseLifecycle
import dev.slne.surf.minigame.game.utils.TimeUtil
import dev.slne.surf.minigame.plugin
import dev.slne.surf.surfapi.core.api.messages.Colors
import dev.slne.surf.surfapi.core.api.messages.adventure.Sound
import dev.slne.surf.surfapi.core.api.util.objectSetOf
import dev.slne.surf.surfapi.core.api.util.toObjectSet
import it.unimi.dsi.fastutil.objects.ObjectSet
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import net.kyori.adventure.sound.Sound
import java.util.concurrent.TimeUnit
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import org.bukkit.Sound as BukkitSound

abstract class MinigamePhase(
    val game: Minigame,
    val duration: Duration,

    val canPlayersJoin: Boolean = true,
    val isPlayerDamageable: Boolean = false,

    val announceDurations: ObjectSet<Duration> = objectSetOf(
        2.hours,
        60.minutes,
        30.minutes,
        15.minutes,
        10.minutes,
        5.minutes,
        60.seconds,
        30.seconds,
        15.seconds,
        10.seconds,
        5.seconds,
        4.seconds,
        3.seconds,
        2.seconds,
        1.seconds,
    )
) {

    var beforePrepare: PhaseLifecycle = NoOpLifecycle
    var afterPrepare: PhaseLifecycle = NoOpLifecycle
    var beforeStart: PhaseLifecycle = NoOpLifecycle
    var afterStart: PhaseLifecycle = NoOpLifecycle
    var beforeEnd: PhaseLifecycle = NoOpLifecycle
    var afterEnd: PhaseLifecycle = NoOpLifecycle
    var beforeReset: PhaseLifecycle = NoOpLifecycle
    var afterReset: PhaseLifecycle = NoOpLifecycle

    private val announceSeconds by lazy {
        announceDurations.map { it.inWholeSeconds }.toObjectSet()
    }

    open suspend fun prepare() {}
    open suspend fun start() {}
    open suspend fun end(reason: MinigameEndReason) {}
    open suspend fun reset() {}

    suspend fun internalPrepare() {
        beforePrepare?.handle()
        prepare()
        afterPrepare?.handle()
    }

    suspend fun internalStart() {
        beforeStart?.handle()
        start()
        afterStart?.handle()
    }

    suspend fun internalEnd(reason: MinigameEndReason) {
        beforeEnd?.handle()
        end(reason)
        afterEnd?.handle()
    }

    suspend fun internalReset() {
        beforeReset?.handle()
        reset()
        afterReset?.handle()
    }

    suspend fun sendActionbarTimerAndPlaySound(currentSecond: Long) = coroutineScope {
        val announce = announceSeconds

        game.players.forEach { minigamePlayer ->
            val player = minigamePlayer.bukkitPlayer ?: return@forEach

            withContext(plugin.entityDispatcher(player)) {
                player.sendActionBar(
                    TimeUtil.formatTimestamp(
                        TimeUnit.SECONDS,
                        currentSecond,
                        Colors.VARIABLE_VALUE
                    )
                )

                if (currentSecond in announce) {
                    player.playSound(Sound {
                        type(BukkitSound.BLOCK_NOTE_BLOCK_PLING)
                        pitch(2f)
                        volume(.5f)
                        source(Sound.Source.BLOCK)
                    }, Sound.Emitter.self())
                }
            }
        }
    }
}