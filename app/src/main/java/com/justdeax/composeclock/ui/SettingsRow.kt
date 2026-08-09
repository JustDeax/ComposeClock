package com.justdeax.composeclock.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Absolute.SpaceBetween,
        content = content
    )
}

@Composable
fun ScreenSettingsRow(
    text: String,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    SettingsRow(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(
                start = 16.dp,
                top = 8.dp,
                end = 8.dp,
                bottom = 8.dp
            ),
        content = {
            Text(
                text = text,
                modifier = Modifier.weight(1f),
                softWrap = true,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.width(12.dp))
            content()
        }
    )
    FloatingSpacer()
}

@Composable
fun DialogSettingsRow(
    title: String,
    text: String,
    content: @Composable RowScope.() -> Unit
) {
    SettingsRow(
        Modifier.padding(
            start = 4.dp,
            top = 4.dp,
            end = 4.dp,
            bottom = 4.dp
        ),
        content = {
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    softWrap = true
                )
                Text(
                    text = text,
                    modifier = Modifier.padding(top = 4.dp),
                    softWrap = true
                )
            }
            Spacer(Modifier.width(12.dp))
            content()
        }
    )
}

@Composable
fun SheetSettingsRow(
    text: String,
    drawRes: Int,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    SettingsRow(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                start = 8.dp,
                top = 4.dp,
                end = 8.dp,
                bottom = 4.dp
            ),
        content = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    painter = painterResource(drawRes),
                    contentDescription = text
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = text,
                    maxLines = 1,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.width(8.dp))
            }
            content()
        }
    )
}

@Composable
fun SettingsTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(
            start = 8.dp,
            top = 16.dp,
            end = 8.dp,
            bottom = 8.dp
        ),
        style = MaterialTheme.typography.headlineMedium
    )
}