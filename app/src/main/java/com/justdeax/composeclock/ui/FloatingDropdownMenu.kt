package com.justdeax.composeclock.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
    text: String,
    @DrawableRes drawRes: Int,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit = {}
) {
    DropdownMenuItem(
        text = {
            SettingsRow {
                Text(
                    text = text,
                    modifier = Modifier.weight(1f),
                    softWrap = true
                )
                Spacer(Modifier.width(12.dp))
                content()
            }
        },
        leadingIcon = {
            Icon(
                painter = painterResource(drawRes),
                contentDescription = null
            )
        },
        onClick = onClick,
    )
}

@Composable
fun ExpandDropdownMenu(expand: () -> Unit) {
    FilledIconButton(
        onClick = expand,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(
            painter = painterResource(R.drawable.round_more_vert_24),
            contentDescription = stringResource(R.string.open_menu),
        )
    }
}
