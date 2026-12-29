package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.models.HomeSlotItem
import com.example.ui.PrismLockViewModel
import com.example.ui.theme.LocalMoodTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemTransformSheet(
    item: HomeSlotItem,
    viewModel: PrismLockViewModel,
    onDismiss: () -> Unit,
) {
    val mood = LocalMoodTheme.current
    var rotation by remember(item.id) { mutableFloatStateOf(item.rotationZ) }
    var scale by remember(item.id) { mutableFloatStateOf(item.scale) }
    var tiltX by remember(item.id) { mutableFloatStateOf(item.tiltX) }
    var tiltY by remember(item.id) { mutableFloatStateOf(item.tiltY) }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = mood.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("DIY Transform", style = MaterialTheme.typography.headlineSmall, color = mood.onSurface)
            Text(
                "Rotate, scale and tilt this app, folder or widget independently.",
                style = MaterialTheme.typography.bodySmall,
                color = mood.onSurfaceMuted
            )

            TransformSlider("Rotation", "${rotation.roundToInt()}°", rotation, -180f..180f) { rotation = it }
            TransformSlider("Scale", "${(scale * 100).roundToInt()}%", scale, 0.5f..2f) { scale = it }
            TransformSlider("Tilt X", "${tiltX.roundToInt()}°", tiltX, -45f..45f) { tiltX = it }
            TransformSlider("Tilt Y", "${tiltY.roundToInt()}°", tiltY, -45f..45f) { tiltY = it }

            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        rotation = 0f
                        scale = 1f
                        tiltX = 0f
                        tiltY = 0f
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Reset") }
                OutlinedButton(
                    onClick = {
                        viewModel.applyTransformToAllItems(rotation, scale, tiltX, tiltY)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Apply to all") }
            }
            Button(
                onClick = {
                    viewModel.updateHomeItemTransform(item, rotation, scale, tiltX, tiltY)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) { Text("Save transform") }
        }
    }
}

@Composable
private fun TransformSlider(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    val mood = LocalMoodTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = mood.onSurfaceMuted)
        Text(valueLabel, style = MaterialTheme.typography.labelSmall, color = mood.primary)
    }
    Slider(value = value, onValueChange = onValueChange, valueRange = range)
}
