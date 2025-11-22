package com.nightgoat.secretsanta

interface Platform {
    val name: String
    fun printPairs(giver: String, text: String)
    fun saveConfig(config: Config)
    fun loadConfig(): Config
}

expect fun getPlatform(): Platform

data class Config(
    val participants: List<Pair<String, String>>,
    val restrictions: Set<Pair<String, String>>
)