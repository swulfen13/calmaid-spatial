package com.calmaid.spatial

import com.calmaid.spatial.ui.CalmAidApp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        // Main emergency panel (planar window), see AndroidManifest for its default size.
        DefaultWindowContainer {
            PicoTheme {
                CalmAidApp()
            }
        }
    }
