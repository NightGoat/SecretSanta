package com.nightgoat.secretsanta

class JVMPlatform : Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
    override fun printPairs(giver: String, text: String) {
        java.io.File("output/${giver}_gift.txt").writeText(text)
    }

    override fun saveConfig(
        config: Config
    ) {
        DataSerializer.saveData(config)
    }

    override fun loadConfig(): Config {
        return DataSerializer.loadData()
    }
}

actual fun getPlatform(): Platform = JVMPlatform()