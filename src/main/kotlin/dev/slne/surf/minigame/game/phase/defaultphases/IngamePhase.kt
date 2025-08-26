package dev.slne.surf.minigame.game.phase.defaultphases

import com.github.shynixn.mccoroutine.folia.entityDispatcher
import dev.slne.surf.minigame.game.Minigame
import dev.slne.surf.minigame.game.MinigameEndReason
import dev.slne.surf.minigame.game.phase.MinigamePhase
import dev.slne.surf.minigame.game.phase.lifecycle.NoOpLifecycle
import dev.slne.surf.minigame.game.phase.lifecycle.PhaseLifecycle
import dev.slne.surf.minigame.plugin
import dev.slne.surf.surfapi.core.api.messages.adventure.Sound
import dev.slne.surf.surfapi.core.api.messages.adventure.sendText
import dev.slne.surf.surfapi.core.api.messages.builder.SurfComponentBuilder
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import net.kyori.adventure.sound.Sound
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit
import kotlin.time.toDuration
import org.bukkit.Sound as BukkitSound

open class IngamePhase(
    game: Minigame,
    duration: Duration
) : MinigamePhase(game, duration) {

    var beforeTick: PhaseLifecycle = NoOpLifecycle
    var afterTick: PhaseLifecycle = NoOpLifecycle

    open fun tick(currentTime: Duration) {

    }

    override suspend fun start() {
        announceStart()

        for (time in duration.inWholeSeconds downTo 0) {
            beforeTick?.handle()
            tick(time.toDuration(DurationUnit.SECONDS))
            afterTick?.handle()

            sendActionbarTimerAndPlaySound(time)

            delay(1.seconds)
        }
    }

    private suspend fun announceStart() {
        game.players.forEach { minigamePlayer ->
            val player = minigamePlayer.bukkitPlayer ?: return@forEach

            withContext(plugin.entityDispatcher(player)) {
                player.playSound(Sound {
                    type(BukkitSound.ENTITY_ENDER_DRAGON_GROWL)
                    volume(.75f)
                    pitch(.75f)
                    source(Sound.Source.HOSTILE)
                })
            }
        }
    }

    override suspend fun end(reason: MinigameEndReason) {
        announceEnd(reason)
    }

    private suspend fun announceEnd(reason: MinigameEndReason) {
        val message = SurfComponentBuilder.builder().apply(reason.reason).build()

        game.players.forEach { minigamePlayer ->
            val player = minigamePlayer.bukkitPlayer ?: return@forEach

            withContext(plugin.entityDispatcher(player)) {
                player.playSound(Sound {
                    type(BukkitSound.ENTITY_ENDER_DRAGON_GROWL)
                    volume(.75f)
                    pitch(.75f)
                    source(Sound.Source.HOSTILE)
                })

                player.sendText {
                    appendNewPrefixedLine()
                    appendNewPrefixedLine()
                    spacer("-".repeat(20))
                    appendNewPrefixedLine()
                    appendNewPrefixedLine()

                    info("Das Spiel ist zu Ende!")

                    appendNewPrefixedLine()
                    appendNewPrefixedLine()

                    append(message)

                    appendNewPrefixedLine()
                    appendNewPrefixedLine()
                    spacer("-".repeat(20))
                    appendNewPrefixedLine()
                }
            }
        }
    }
}