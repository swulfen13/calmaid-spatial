package com.calmaid.spatial.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text

/**
 * Always-visible emergency banner (CalmAid src/components/EmergencyBanner.tsx).
 * A headset cannot place a phone call, so the banner tells the user to call first
 * and keeps the "Not breathing? Start CPR" shortcut one click away on every screen.
 */
@Composable
fun EmergencyBanner(onStartCpr: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AppColors.danger)
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Emergency? Call 112 / your local number first.",
            style = PicoTheme.typography.titleSmall,
            color = AppColors.onStrong,
            modifier = Modifier.weight(1f),
        )
        Button(
            onClick = onStartCpr,
            size = ButtonDefaults.Small,
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.onStrong,
                contentColor = AppColors.danger,
            ),
        ) { Text("Not breathing? Start CPR") }
    }
}

/** Medical disclaimer, same wording as the original home screen. */
@Composable
fun Disclaimer(modifier: Modifier = Modifier) {
    Text(
        text = "CalmAid gives general first-aid guidance for lay people. It does not replace " +
            "emergency services or a doctor. In a life-threatening situation, always call " +
            "112 / your local emergency number first.",
        style = PicoTheme.typography.bodySmall,
        color = PicoTheme.colorScheme.labelTertiary,
        modifier = modifier,
    )
}
