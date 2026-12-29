// =============================================================================
// HYDRA-UMC-WATCH - app/src/test/java/com/hydraumc/watch/ScreenTextFitTest.kt
// Copyright (C) 2026 JuanenRac (Electro Hobby 3D) <electrohobby3d@gmail.com>
// GPL-3.0 - see LICENSE
// =============================================================================
package com.hydraumc.watch

import android.content.res.Configuration
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.hydraumc.watch.protocol.SyncMessage
import com.hydraumc.watch.update.AppOffer
import com.hydraumc.watch.update.AppUpdateStage
import com.hydraumc.watch.update.AppUpdateStatus
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * No text of the watch screen is cut, in the eight languages, on a small round screen and on a small square one. The screen
 * is composed with every optional line and button, very tall so that the lazy list draws all of them.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w192dp-h3000dp-watch-xhdpi")
class ScreenTextFitTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private data class Screen(val language: String, val round: Boolean)

    private val screens = listOf("en", "es", "de", "fr", "it", "ja", "pt", "zh")
        .flatMap { language -> listOf(Screen(language, true), Screen(language, false)) }

    @Test
    fun noTextIsCutInAnyLanguageOnRoundOrSquareScreens() {
        var current by mutableStateOf(screens.first())
        // The content is put in the activity of the app: the test build has no other activity to compose in.
        rule.runOnUiThread { rule.activity.setContent {
            val base = ApplicationProvider.getApplicationContext<android.content.Context>()
            val configuration = Configuration(base.resources.configuration).apply {
                setLocale(Locale.forLanguageTag(current.language))
                screenWidthDp = 192
                screenLayout = (screenLayout and Configuration.SCREENLAYOUT_ROUND_MASK.inv()) or
                    if (current.round) Configuration.SCREENLAYOUT_ROUND_YES else Configuration.SCREENLAYOUT_ROUND_NO
            }
            val context = base.createConfigurationContext(configuration)
            key(current) {
                CompositionLocalProvider(LocalContext provides context, LocalConfiguration provides configuration) {
                    Box(Modifier.requiredSize(192.dp, 3000.dp)) { FullScreen() }
                }
            }
        } }
        val cut = mutableListOf<String>()
        var texts = 0
        for (screen in screens) {
            current = screen
            rule.waitForIdle()
            val nodes = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
                .fetchSemanticsNodes()
            // Every line and button of the full screen must have been drawn, otherwise the check would pass on nothing.
            assertTrue("$screen drew only ${nodes.size} texts", nodes.size >= 20)
            for (node in nodes) {
                val layouts = mutableListOf<TextLayoutResult>()
                rule.runOnIdle { node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts) }
                val layout = layouts.firstOrNull() ?: continue
                texts++
                if (layout.hasVisualOverflow) cut += "$screen: ${layout.layoutInput.text}"
            }
        }
        assertTrue(texts >= screens.size * 20)
        assertEquals(emptyList<String>(), cut)
    }

    @androidx.compose.runtime.Composable
    private fun FullScreen() {
        HydraWatchApp(
            latestVoiceTranscript = "status of the cell",
            voiceStatus = "ok",
            safetyLimits = SyncMessage.SafetyLimitsStatus(1, true, true, true, "medium", 30),
            safetyArmed = "motionMaxPreset",
            appUpdate = AppUpdateStatus(AppUpdateStage.OFFERED, AppOffer("10.10.10", 1L, 1L, "00")),
            companionAvailable = false,
            confirmOffered = true,
            presenceAvailable = true,
        )
    }
}
