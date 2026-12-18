package com.calmaid.spatial.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.calmaid.spatial.engine.Age
import com.calmaid.spatial.engine.Category
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SegmentControl
import com.pico.spatial.ui.design.SegmentControlDefaults
import com.pico.spatial.ui.design.SegmentItem
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.containerCornerRadius
import com.pico.spatial.ui.design.itemContentPadding
import com.pico.spatial.ui.design.textStyle
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect

/** Help screen: one obvious action, tap what is happening (CalmAid src/components/Home.tsx). */
@Composable
fun HomeScreen(
    age: Age,
    onAgeChange: (Age) -> Unit,
    onStart: (Category) -> Unit,
    onOpenTrainer: (() -> Unit)?,
    onOpenLearn: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("What is happening?", style = PicoTheme.typography.headlineMedium)
                Text(
                    "Tap one. I'll guide you one calm step at a time.",
                    style = PicoTheme.typography.bodyMedium,
                    color = PicoTheme.colorScheme.labelSecondary,
                )
            }
            Text("Who?", style = PicoTheme.typography.labelLarge, color = PicoTheme.colorScheme.labelSecondary)
            Spacer(Modifier.width(10.dp))
            AgeSwitch(age, onAgeChange)
        }

        // 3 x 3 quick buttons, urgent ones first, like the original grid.
        Category.QUICK.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { cat ->
                    QuickTile(cat, onClick = { onStart(cat) }, modifier = Modifier.weight(1f))
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { onStart(Category.UNKNOWN) }, size = ButtonDefaults.Regular) {
                Text("Something else")
            }
            Spacer(Modifier.weight(1f))
            if (onOpenLearn != null) Button(onClick = onOpenLearn, size = ButtonDefaults.Regular) { Text("Learn first aid") }
            if (onOpenTrainer != null) Button(
                onClick = onOpenTrainer,
                size = ButtonDefaults.Regular,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.primary, contentColor = AppColors.primaryInk),
            ) { Text("Practice CPR in 3D") }
        }
    }
}

@Composable
private fun AgeSwitch(age: Age, onAgeChange: (Age) -> Unit) {
    val size = SegmentControlDefaults.Regular
    SegmentControl(modifier = Modifier.height(size.height).width(300.dp), cornerRadius = size.containerCornerRadius()) {
        Age.entries.forEach { a ->
            SegmentItem(
                selected = a == age,
                onClick = { onAgeChange(a) },
                title = { Text(a.label) },
                contentPadding = size.itemContentPadding(),
                textStyle = size.textStyle(),
            )
        }
    }
}

@Composable
private fun QuickTile(cat: Category, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    // Hit target: shape -> fill -> hover -> click on the same box.
    Box(
        modifier
            .height(104.dp)
            .clip(shape)
            .background(PicoTheme.colorScheme.fillTertiary)
            .then(if (cat.urgent) Modifier.border(2.dp, AppColors.danger, shape) else Modifier)
            .spatialHoverEffect()
            .clickable(role = Role.Button, onClickLabel = "Start ${cat.label} guide", onClick = onClick)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(14.dp).clip(CircleShape)
                    .background(if (cat.urgent) AppColors.danger else AppColors.primary),
            )
            Text(cat.label, style = PicoTheme.typography.titleMedium)
        }
    }
}
