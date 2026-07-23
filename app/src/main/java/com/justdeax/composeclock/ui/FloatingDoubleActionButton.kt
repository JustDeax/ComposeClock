package com.justdeax.composeclock.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.justdeax.composeclock.R

@Composable
fun FloatingStandardDoubleActionButton(
    modifier: Modifier = Modifier,
    firstAction: () -> Unit,
    secondAction: () -> Unit
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedButton(
            onClick = firstAction,
            modifier = Modifier
                .width(90.dp)
                .height(90.dp)
                .padding(8.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.round_fit_screen_24),
                contentDescription = stringResource(R.string.open_screen_saver)
            )
        }
        AnimatedButton(
            onClick = secondAction,
            modifier = Modifier
                .width(100.dp)
                .height(100.dp)
                .padding(8.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(
                painter = painterResource(R.drawable.round_add_24),
                contentDescription = stringResource(R.string.add)
            )
        }
    }
}