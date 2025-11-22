package com.nightgoat.secretsanta

import platform.UIKit.UIDevice

class IOSPlatform : Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
    override fun printPairs(giver: String, text: String) {
        TODO("Not yet implemented")
    }

    override fun saveConfig(
        config: Config
    ) {
        TODO("Not yet implemented")
    }

    override fun loadConfig(): Config {
        TODO("Not yet implemented")
    }
}

actual fun getPlatform(): Platform = IOSPlatform()