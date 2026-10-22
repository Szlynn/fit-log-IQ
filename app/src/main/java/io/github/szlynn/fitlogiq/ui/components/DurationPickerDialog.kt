package io.github.szlynn.fitlogiq.ui.components

import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val ITEM_HEIGHT: Dp = 48.dp

// Number of visible items in the picker. Must be odd so there is a clear centre slot.
private const val VISIBLE_ITEMS = 5

// Number of empty padding items added before the first real value and after the last.
// This allows the first and last real values to scroll to the centre.
private const val PADDING = VISIBLE_ITEMS / 2  // = 2

@Composable
fun DurationPickerDialog(
    hours: Int,
    minutes: Int,
    seconds: Int,
    onConfirm: (hours: Int, minutes: Int, seconds: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    // The list layout is: [2 padding] [0..max] [2 padding]
    // To show value V centred, the first visible item must be the padding item at index (V + PADDING - PADDING) = V.
    // But since padding items come first, the real value V is at list index (PADDING + V).
    // After snap, firstVisibleItemIndex points to the top-left visible item.
    // The centred item is at firstVisibleItemIndex + PADDING.
    // So: selectedValue = firstVisibleItemIndex + PADDING - PADDING = firstVisibleItemIndex
    // Wait — let's be precise:
    //
    // List indices:  0       1       2       3       4       5       ...   PADDING+count   PADDING+count+1
    // Contents:   [pad]   [pad]   [ 0 ]   [ 1 ]   [ 2 ]   [ 3 ]   ...   [count-1]       [pad]   [pad]
    //
    // To centre value V: scroll so that index (PADDING + V) is in the centre slot.
    // Centre slot = firstVisibleItemIndex + PADDING (0-based from top of visible area).
    // So: PADDING + V = firstVisibleItemIndex + PADDING  →  V = firstVisibleItemIndex.
    //
    // Initial scroll: to show value V centred, set initialFirstVisibleItemIndex = V.
    // (Because the centre slot = index 0 + PADDING = PADDING, and we want PADDING+V there,
    //  so firstVisible = PADDING + V - PADDING = V.) ✓

    val hourState = rememberLazyListState(initialFirstVisibleItemIndex = hours)
    val minuteState = rememberLazyListState(initialFirstVisibleItemIndex = minutes)
    val secondState = rememberLazyListState(initialFirstVisibleItemIndex = seconds)

    val selectedHour by remember { derivedStateOf { hourState.firstVisibleItemIndex.coerceIn(0, 23) } }
    val selectedMinute by remember { derivedStateOf { minuteState.firstVisibleItemIndex.coerceIn(0, 59) } }
    val selectedSecond by remember { derivedStateOf { secondState.firstVisibleItemIndex.coerceIn(0, 59) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedHour, selectedMinute, selectedSecond) }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        title = { Text("Duration") },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PickerColumn(state = hourState, count = 24, label = "h", selectedIndex = selectedHour)
                Text(":", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 4.dp))
                PickerColumn(state = minuteState, count = 60, label = "min", selectedIndex = selectedMinute)
                Text(":", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 4.dp))
                PickerColumn(state = secondState, count = 60, label = "sec", selectedIndex = selectedSecond)
            }
        },
    )
}

@Composable
private fun PickerColumn(
    state: androidx.compose.foundation.lazy.LazyListState,
    count: Int,
    label: String,
    selectedIndex: Int,
) {
    val snapFling = rememberSnapFlingBehavior(lazyListState = state)
    val columnWidth = 52.dp
    val listHeight = ITEM_HEIGHT * VISIBLE_ITEMS
    // The centre indicator lines sit around the middle slot of the visible area
    val centerTop = ITEM_HEIGHT * PADDING
    val centerBottom = ITEM_HEIGHT * (PADDING + 1)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(4.dp))

        Box(modifier = Modifier.width(columnWidth).height(listHeight)) {
            LazyColumn(
                state = state,
                flingBehavior = snapFling,
                modifier = Modifier.height(listHeight).width(columnWidth),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Leading padding – lets value 0 scroll to centre
                items(PADDING) {
                    Spacer(Modifier.height(ITEM_HEIGHT).width(columnWidth))
                }
                items(count) { index ->
                    val isSelected = index == selectedIndex
                    Box(
                        modifier = Modifier
                            .height(ITEM_HEIGHT)
                            .width(columnWidth),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = index.toString().padStart(2, '0'),
                            modifier = Modifier.alpha(if (isSelected) 1f else 0.35f),
                            style = if (isSelected) {
                                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            } else {
                                MaterialTheme.typography.bodyMedium
                            },
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                // Trailing padding – lets the last value scroll to centre
                items(PADDING) {
                    Spacer(Modifier.height(ITEM_HEIGHT).width(columnWidth))
                }
            }

            // Indicator lines around the centre slot
            HorizontalDivider(
                modifier = Modifier.width(columnWidth).padding(top = centerTop),
                color = MaterialTheme.colorScheme.primary,
            )
            HorizontalDivider(
                modifier = Modifier.width(columnWidth).padding(top = centerBottom),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
