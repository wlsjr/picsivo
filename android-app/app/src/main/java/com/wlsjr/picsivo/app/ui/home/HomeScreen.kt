package com.wlsjr.picsivo.app.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.wlsjr.picsivo.app.ui.home.components.*
import com.wlsjr.picsivo.app.ui.theme.AppBackground
import com.wlsjr.picsivo.app.ui.theme.AppDimens
import com.wlsjr.picsivo.app.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onNavigateToProgress: () -> Unit = {},
    onNavigateToResults: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val selectedImages by viewModel.selectedImages.collectAsState()

    val pickImages = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.onImagesSelected(uris)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .displayCutoutPadding()
    ) {
        // 1. Header 行
        HeaderRow()

        // 2. Branding 区域
        BrandingSection()

        // 3-4. 主内容区
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = AppDimens.screenPaddingH)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // 3. 上传卡片
            UploadCard(
                selectedImages = selectedImages,
                onImagePickerClick = { pickImages.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                onFolderPickerClick = { pickImages.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                onClearImages = { viewModel.clearImages() }
            )

            // 4. 隐私横幅
            PrivacyBanner()

            // 5. 压缩说明 + 按钮
            CompressOnlyCard(
                imageCount = selectedImages.size,
                onCompressClick = {
                    viewModel.startCompression()
                    onNavigateToProgress()
                },
                isCtaEnabled = viewModel.canStartCompression()
            )
        }

        // 底部安全区
        Spacer(modifier = Modifier.navigationBarsPadding())
    }
}
