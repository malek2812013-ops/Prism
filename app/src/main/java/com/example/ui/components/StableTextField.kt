package com.example.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp

/**
 * Cursor-safe OutlinedTextField for async-backed state (DataStore / Room / StateFlow).
 * Prevents cursor jumping backwards or swallowing Arabic/RTL IME compositions while typing.
 */
@Composable
fun StableOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    maxLength: Int = 64,
    singleLine: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    leadingIcon: @Composable (() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    var internal by remember { mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length))) }

    // Sync from external source ONLY when not actively focused (prevents DataStore round-trip cursor jumps!)
    LaunchedEffect(value, focused) {
        if (!focused && internal.text != value) {
            internal = TextFieldValue(text = value, selection = TextRange(value.length))
        }
    }

    OutlinedTextField(
        value = internal,
        onValueChange = { incoming ->
            val clipped = if (incoming.text.length > maxLength) {
                incoming.copy(
                    text = incoming.text.take(maxLength),
                    selection = TextRange(
                        incoming.selection.start.coerceAtMost(maxLength),
                        incoming.selection.end.coerceAtMost(maxLength)
                    )
                )
            } else {
                incoming
            }
            val textChanged = clipped.text != internal.text
            internal = clipped
            if (textChanged) {
                onValueChange(clipped.text)
            }
        },
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it) } },
        leadingIcon = leadingIcon,
        singleLine = singleLine,
        shape = shape,
        modifier = modifier.onFocusChanged { st -> focused = st.isFocused }
    )
}
