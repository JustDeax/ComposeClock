package com.justdeax.composeclock.ui

import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun StopwatchButton(
    onClick: () -> Unit,
    modifier: Modifier,
    roundedCorner: Dp,
    idResource: Int,
    description: String?
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxHeight()
            .padding(8.dp),
        shape = RoundedCornerShape(roundedCorner)
    ) {
        Icon(
            painter = painterResource(idResource),
            contentDescription = description
        )
    }
}