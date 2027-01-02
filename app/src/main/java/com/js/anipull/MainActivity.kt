package com.js.anipull

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Edge-to-edge on purpose: the app itself adds statusBarsPadding
        // / navigationBarsPadding, so the top bar sits below the status
        // bar instead of under it (the bug in the last debug build).
        enableEdgeToEdge()
        // dev2.46: hold the (black-themed) system splash until
        // the Lottie composition is parsed, then let it exit and
        // only then start Lottie progress from frame 0 — the
        // dev2.45 start was eaten by the grey system splash +
        // black gap. Only when the splash will actually play
        // (cold process, onboarding already done); 2.5s cap so
        // a parse failure never traps launch.
        val onboardingPrefs = getSharedPreferences("anipull_onboarding", MODE_PRIVATE)
        val splashWillPlay = !SplashGate.played &&
            onboardingPrefs.getBoolean("done", false) &&
            onboardingPrefs.getBoolean("before_you_start_shown_v75", false)
        if (android.os.Build.VERSION.SDK_INT >= 31 && splashWillPlay) {
            // Platform SplashScreen has no keep-condition (that's
            // the core-splashscreen lib); the pre-draw gate is
            // the platform equivalent: first frame waits until
            // the composition is parsed (2.5s cap).
            val startMs = System.currentTimeMillis()
            window.decorView.viewTreeObserver.addOnPreDrawListener(
                object : android.view.ViewTreeObserver.OnPreDrawListener {
                    override fun onPreDraw(): Boolean {
                        val ready = SplashGate.compositionReady ||
                            System.currentTimeMillis() - startMs >= 2500
                        if (ready) {
                            window.decorView.viewTreeObserver
                                .removeOnPreDrawListener(this)
                        }
                        return ready
                    }
                },
            )
            splashScreen.setOnExitAnimationListener { view ->
                view.remove()
                SplashGate.systemSplashExited = true
            }
        } else {
            SplashGate.systemSplashExited = true
        }
        super.onCreate(savedInstanceState)
        // Load saved accent/theme before first composition, so the
        // app never flashes default pink on launch.
        loadThemePrefs(this)
        // dev2.46: decode b64 font assets (Museo wordmark + SF
        // headings) before first composition.
        initBundledFonts(this)
        // dev2.45: first launch on mobile data -> "download only
        // on Wi-Fi" defaults OFF (it would block every download).
        // Only when wifi_only was never set; existing users who
        // toggled it are untouched. Wi-Fi first launch keeps ON.
        val settingsPrefs = getSharedPreferences("anipull_settings", MODE_PRIVATE)
        if (!settingsPrefs.contains("wifi_only")) {
            val cm = getSystemService(android.net.ConnectivityManager::class.java)
            if (cm?.isActiveNetworkMetered == true) {
                settingsPrefs.edit().putBoolean("wifi_only", false).apply()
            }
        }
        // 4.9 fix 9: install crash-log handler before any UI, so
        // crashes during startup are also recorded (see CrashLogs.kt).
        CrashLogs.install(this)
        // 2.0-dev1.5: register the app context for Cronet (the
        // Chromium network stack the Pahe engine replays its
        // clearance through). Cheap — only stores the context; the
        // engine itself is created lazily on the first Pahe call.
        CronetHttp.setContext(applicationContext)
        setContent {
            AnipullTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AnipullApp()
                }
            }
        }
    }
}
