package com.wlsjr.picsivo.app.ui.licenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wlsjr.picsivo.app.ui.theme.*

data class License(
    val name: String,
    val license: String,
    val url: String = ""
)

private val openSourceLicenses = listOf(
    License("slimdeer", "MIT License", "https://github.com/nickel-org/slimdeer"),
    License("mozjpeg", "IJG License + BSD-3-Clause", "https://github.com/mozilla/mozjpeg"),
    License("libaom", "BSD 2-Clause License", "https://aomedia.org/"),
    License("libwebp", "BSD 3-Clause License", "https://developers.google.com/speed/webp"),
    License("fast-ssim2", "MIT License", "https://github.com/nickel-org/fast-ssim2"),
    License("Jetpack Compose", "Apache License 2.0", "https://developer.android.com/jetpack/compose"),
    License("Coil", "Apache License 2.0", "https://coil-kt.github.io/coil/"),
    License("Hilt / Dagger", "Apache License 2.0", "https://dagger.dev/hilt/"),
    License("Room", "Apache License 2.0", "https://developer.android.com/jetpack/androidx/releases/room"),
    License("Kotlin Coroutines", "Apache License 2.0", "https://github.com/Kotlin/kotlinx.coroutines")
)

@Composable
fun LicensesScreen(
    onBackClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .displayCutoutPadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, "返回", tint = TextPrimary)
            }
            Text("开源许可证", fontSize = 16.sp, color = TextPrimary)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppDimens.screenPaddingH),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "图小巧使用了以下开源组件",
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            openSourceLicenses.forEach { license ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(AppDimens.radiusMd),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            license.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            license.license,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = Primary
                        )
                        if (license.url.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                license.url,
                                fontSize = 11.sp,
                                color = TextTertiary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.navigationBarsPadding())
    }
}
