package com.wlsjr.picsivo.app.ui.home.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wlsjr.picsivo.app.ui.theme.AppDimens
import com.wlsjr.picsivo.app.ui.theme.TextTertiary

@Composable
fun PrivacyBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(AppDimens.privacyBannerHeight),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🛡️", fontSize = 12.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            "所有图片在本地处理，不上传任何数据",
            fontSize = 11.sp,
            color = TextTertiary
        )
    }
}
