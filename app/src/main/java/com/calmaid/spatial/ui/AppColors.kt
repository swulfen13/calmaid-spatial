package com.calmaid.spatial.ui

import androidx.compose.ui.graphics.Color

/**
 * CalmAid brand colors, taken from the original app's light theme (src/index.css :root).
 * PICO's default window glass is light, so the light palette keeps the same contrast.
 * Only used for brand / emergency meaning; everything else uses PicoTheme roles.
 */
object AppColors {
    val primary = Color(0xFF1F6F66) // --primary
    val primaryInk = Color(0xFFFFFFFF) // --primary-ink
    val yes = Color(0xFF1F6F66) // --yes
    val no = Color(0xFF3D5A80) // --no
    val danger = Color(0xFFB42318) // --danger
    val call = Color(0xFFC0392B) // --call
    val onStrong = Color(0xFFFFFFFF)
}
