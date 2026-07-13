package com.justdeax.composeclock.ui.dialog

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RadioDialog(
    title: String,
    desc: String,
    isPortrait: Boolean,
    defaultIndex: Int,
    options: Array<String>,
    onDismiss: () -> Unit,
    confirmText: String,
    onConfirm: (Int) -> Unit
) {
    var selectedIndex by remember(defaultIndex) { mutableIntStateOf(defaultIndex) }

    FloatingDialog(
        isPortrait = isPortrait,
        title = { Text(title) },
        text = {
            LazyColumn(modifier = Modifier.selectableGroup()) {
                item {
                    Text(
                        modifier = Modifier.padding(bottom = 12.dp),
                        text = desc,
                        fontSize = 14.sp,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                itemsIndexed(options) { index, text ->
                    val isSelected = (index == selectedIndex)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .padding(horizontal = 4.dp)
                            .selectable(
                                selected = isSelected,
                                onClick = { selectedIndex = index },
                                role = Role.RadioButton
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            selected = isSelected,
                            onClick = null
                        )
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(selectedIndex)
                }
            ) {
                Text(confirmText)
            }
        },
        onDismissRequest = onDismiss
    )
}