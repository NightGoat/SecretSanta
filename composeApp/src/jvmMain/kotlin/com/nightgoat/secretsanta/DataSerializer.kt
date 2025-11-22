package com.nightgoat.secretsanta

import java.io.File

object DataSerializer {
    private const val FILE_NAME = "secret_santa_data.txt"
    private const val RESTRICTIONS_DELIMITER = "--- RESTRICTIONS ---"

    fun saveData(
        config: Config
    ) {
        val participants = config.participants
        val restrictions = config.restrictions
        val file = File(FILE_NAME)

        val participantLines = participants.map { "${it.first},${it.second}" }

        val restrictionLines = restrictions.map { "${it.first}->${it.second}" }

        val content = participantLines + RESTRICTIONS_DELIMITER + restrictionLines

        try {
            file.writeText(content.joinToString("\n"))
        } catch (e: Exception) {
            println("Error: ${e.message}")
        }
    }

    fun loadData(): Config {
        val file = File(FILE_NAME)
        if (!file.exists()) {
            println("Not found: $FILE_NAME")
            return Config(mutableListOf(), mutableSetOf())
        }

        val participants = mutableListOf<Pair<String, String>>()
        val restrictions = mutableSetOf<Pair<String, String>>()

        try {
            val lines = file.readLines()
            var readingRestrictions = false

            for (line in lines) {
                if (line.trim() == RESTRICTIONS_DELIMITER) {
                    readingRestrictions = true
                    continue
                }

                if (line.isBlank()) continue

                if (!readingRestrictions) {
                    val parts = line.split(',', limit = 2)
                    if (parts.size == 2) {
                        participants.add(parts[0].trim() to parts[1].trim())
                    }
                } else {
                    val parts = line.split("->", limit = 2)
                    if (parts.size == 2) {
                        restrictions.add(parts[0].trim() to parts[1].trim())
                    }
                }
            }
            println("Loaded: $FILE_NAME")
        } catch (e: Exception) {
            println("Error: ${e.message}")
        }

        return Config(participants, restrictions)
    }
}