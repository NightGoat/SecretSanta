package com.nightgoat.secretsanta

import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.random.Random

data class State(
    val participants: MutableList<Pair<String, String>> = mutableListOf(),
    var pairs: MutableMap<String, String> = mutableMapOf(),
    val restrictions: MutableSet<Pair<String, String>> = mutableSetOf(),
    val status: String = ""
)

class SecretSantaEngine {

    val platform = getPlatform()
    val state = MutableStateFlow(State())
    val participants
        get() = state.value.participants

    val restrictions
        get() = state.value.restrictions

    val pairs
        get() = state.value.pairs

    fun updateStatus(text: String) {
        updateState {
            it.copy(status = text)
        }
    }

    fun reset() {
        updateState {
            State()
        }
    }

    fun addRestrictions(pair: Pair<String, String>) {
        updateState {
            it.copy(
                restrictions = (it.restrictions + pair).toMutableSet()
            )
        }
    }

    fun updateState(modification: (State) -> State) {
        state.value = modification(state.value)
    }

    fun addPair(gifter: String, participant: String) {
        val newPair = mutableMapOf(gifter to participant)
        updateState {
            it.copy(
                pairs = (it.pairs + newPair).toMutableMap()
            )
        }
    }

    fun removePair(gifter: String) {
        updateState {
            val temp = it.pairs
            temp.remove(gifter)
            it.copy(
                pairs = temp
            )
        }
    }

    fun clearPairs() {
        updateState {
            it.copy(pairs = mutableMapOf())
        }
    }

    fun generatePairs() {
        when {
            participants.size < 2 -> {
                updateStatus("Need at least 2 participants")
                return
            }

            participants.size == 3 && restrictions.isNotEmpty() -> {
                updateStatus("Impossible to find combination for 3 people with restrictions in place")
                return
            }
        }

        clearPairs()
        val names = participants.map { it.first }
        val availableRecipients = names.toMutableSet()

        val shuffledNames = names.shuffled(Random)

        val success = backtrack(shuffledNames, availableRecipients)
        if (success) {
            updateStatus("Pairs generated")
        } else {
            updateStatus("Impossible to generate pairs")
        }
    }

    fun backtrack(
        gifters: List<String>,
        availableRecipients: MutableSet<String>,
        currentIndex: Int = 0
    ): Boolean {
        if (currentIndex == gifters.size) {
            return true
        }

        val gifter = gifters[currentIndex]

        val possible = availableRecipients
            .filter { recipient ->
                recipient != gifter && !isRestricted(gifter, recipient)
            }
            .shuffled(Random)

        for (recipient in possible) {
            addPair(gifter, recipient)
            availableRecipients.remove(recipient)

            if (backtrack(gifters, availableRecipients, currentIndex + 1)) {
                return true
            }

            removePair(gifter)
            availableRecipients.add(recipient)
        }
        return false
    }

    private fun isRestricted(person: String, recipient: String): Boolean {
        return restrictions.contains(person to recipient) || restrictions.contains(recipient to person)
    }

    fun printPairs() {
        if (pairs.isEmpty()) {
            updateStatus("Generate pairs first.")
        } else {
            pairs.forEach { (giver, receiver) ->
                val wishlist = participants.find { it.first == receiver }?.second ?: ""
                val text = buildString {
                    appendLine("Hello, $giver!")
                    appendLine("please buy a present for $receiver.")
                    if (wishlist.isNotBlank()) append("his wishlist is: $wishlist")
                }
                platform.printPairs(giver, text)
            }
            updateStatus("Txt file printed")
        }
    }

    fun saveConfig() {
        platform.saveConfig(
            Config(
                participants = participants,
                restrictions = restrictions
            )
        )
    }

    fun loadConfig() {
        val config = platform.loadConfig()
        updateState {
            State(
                participants = config.participants.toMutableList(),
                restrictions = config.restrictions.toMutableSet()
            )
        }
    }
}