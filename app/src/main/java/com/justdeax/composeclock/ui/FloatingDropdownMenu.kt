package com.justdeax.composeclock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.R

@Composable
fun FloatingDropdownMenu(
    expanded: Boolean,
    shrink: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    DropdownMenu(
        modifier = Modifier
            .padding(vertical = 4.dp)
            .defaultMinSize(minWidth = 200.dp),
        expanded = expanded,
        onDismissRequest = shrink,
        shape = RoundedCornerShape(30.dp),
        content = content
    )
}

@Composable
fun FloatingDropdownMenuItem(
    text: @Composable () -> Unit,
    idResource: Int,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = text,
        leadingIcon = {
            Icon(
                painter = painterResource(idResource),
                contentDescription = null
            )
        },
        onClick = onClick,
    )
}

@Composable
fun FloatingSpacer() {
    Spacer(
        modifier = Modifier
            .defaultMinSize(minWidth = 200.dp)
            .fillMaxWidth()
            .height(5.dp)
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .background(MaterialTheme.colorScheme.secondaryContainer)
    )
}

@Composable
fun ExpandDropdownMenu(expand: () -> Unit) {
    IconButton(
        onClick = expand
    ) {
        Icon(
            painter = painterResource(R.drawable.round_more_vert_24),
            contentDescription = null,
        )
    }
}