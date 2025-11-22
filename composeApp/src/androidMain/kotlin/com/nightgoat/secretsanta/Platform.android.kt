package com.nightgoat.secretsanta

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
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

actual fun getPlatform(): Platform = AndroidPlatform()