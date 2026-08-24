package com.justdeax.composeclock.ui.dialog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.justdeax.composeclock.R
import com.justdeax.composeclock.activity.TextActionButton
import com.justdeax.composeclock.ui.Typography

@Composable
fun DonationDialog(
    isPortrait: Boolean,
    onDismiss: () -> Unit
) {
    FloatingDialog(
        isPortrait = isPortrait,
        title = {
            Row {
                Icon(
                    painter = painterResource(R.drawable.round_favorite_24),
                    contentDescription = null
                )
                Text(
                    text = "Support Development",
                    style = Typography.headlineMedium
                )
            }
        },
        text = {
            val state = rememberScrollState()
            val uriHandler = LocalUriHandler.current
            val titleTextStyle = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Column(Modifier.verticalScroll(state)) {
                Text(
                    text = "Compose Clock is a free, ad-free, open-source app built in my free time. Your support fuels future high-quality open-source projects!",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal
                )
                Text(
                    text = "\nRecommend:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                TextActionButton(
                    onClick = { uriHandler.openUri("https://github.com/JustDeax") },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = Color(0xFFFF5A16),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.kofi_symbol),
                        contentDescription = null
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Support me on Ko-Fi",
                        style = titleTextStyle,
                        color = Color(0xFF202020),
                        softWrap = true
                    )
                }
                Text(
                    text = "\nOther method:",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                TextActionButton(
                    onClick = { uriHandler.openUri("https://github.com/JustDeax") },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = Color(0xFFF6F6F6),
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 0.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.boosty_symbol),
                        contentDescription = null
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Support me on Boosty",
                        style = titleTextStyle,
                        color = Color(0xFF242B2C),
                        softWrap = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("No, maybe later")
            }
        },
        onDismissRequest = {}
    )
}