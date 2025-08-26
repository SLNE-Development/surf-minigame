package dev.slne.surf.minigame.game

import com.github.shynixn.mccoroutine.folia.regionDispatcher
import dev.slne.surf.minigame.game.player.MinigamePlayer
import dev.slne.surf.minigame.plugin
import dev.slne.surf.surfapi.core.api.util.freeze
import dev.slne.surf.surfapi.core.api.util.objectSetOf
import kotlinx.coroutines.withContext
import org.bukkit.Location

class Minigame(
    val lobbyLocation: Location
) {
    var active: Boolean = false

    private val _players = objectSetOf<MinigamePlayer>()
    val players get() = _players.freeze()

    fun setPlayers(players: Collection<MinigamePlayer>) {
        _players.clear()
        _players.addAll(players)
    }

    suspend fun stopGame(endReason: MinigameEndReason) {

    }

    suspend fun teleportToLobby() = withContext(plugin.regionDispatcher(lobbyLocation)) {
        players.forEach { minigamePlayer ->
            val player = minigamePlayer.bukkitPlayer ?: return@forEach

            player.teleportAsync(lobbyLocation)
        }
    }
}