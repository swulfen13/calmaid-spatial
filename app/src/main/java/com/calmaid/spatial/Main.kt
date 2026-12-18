package com.calmaid.spatial

import com.calmaid.spatial.trainer.TrainerSession
import com.calmaid.spatial.ui.CalmAidApp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        // Emergency panel (planar window, see AndroidManifest for its default size).
        // The 3D CPR mannequin renders inside it with real depth, so it never hides behind the panel.
        DefaultWindowContainer {
            PicoTheme {
                CalmAidApp(
                    onOpenTrainer = { TrainerSession.open = true },
                    onCloseTrainer = { TrainerSession.closed() },
                )
            }
        }
    }
