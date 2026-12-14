package com.wlsjr.picsivo.app.ui.home.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.wlsjr.picsivo.app.ui.theme.*

@Composable
fun UploadCard(
    selectedImages: List<Uri>,
    onImagePickerClick: () -> Unit,
    onFolderPickerClick: () -> Unit,
    onClearImages: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppDimens.radiusLg),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        if (selectedImages.isEmpty()) {
            EmptyUploadZone(
                onImagePickerClick = onImagePickerClick,
                onFolderPickerClick = onFolderPickerClick
            )
        } else {
            SelectedFilesDisplay(
                images = selectedImages,
                onClear = onClearImages
            )
        }
    }
}

@Composable
private fun EmptyUploadZone(
    onImagePickerClick: () -> Unit,
    onFolderPickerClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 14.dp)
            .border(
                width = 2.dp,
                color = Border,
                shape = RoundedCornerShape(AppDimens.radiusMd)
            )
            .padding(16.dp, 12.dp, 16.dp, 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(AppDimens.uploadIconSize)
                .clip(CircleShape)
                .background(PrimaryLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CloudUpload,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "拖拽图片或文件夹到此处",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
        Text(
            "支持 PNG、JPEG 格式，可多选",
            fontSize = 12.sp,
            color = TextTertiary
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onImagePickerClick,
                modifier = Modifier
                    .weight(1f)
                    .height(AppDimens.buttonHeight),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(AppDimens.radiusMd),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("🖼️ 选择图片", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            OutlinedButton(
                onClick = onFolderPickerClick,
                modifier = Modifier
                    .weight(1f)
                    .height(AppDimens.buttonHeight),
                border = BorderStroke(1.5.dp, Primary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Primary),
                shape = RoundedCornerShape(AppDimens.radiusMd),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text("📁 选择文件夹", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SelectedFilesDisplay(
    images: List<Uri>,
    onClear: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "已选择 ${images.size} 张图片",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            TextButton(
                onClick = onClear,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("清除", fontSize = 12.sp, color = Error)
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            itemsIndexed(images) { _, uri ->
                Box(
                    modifier = Modifier
                        .size(AppDimens.thumbnailSize)
                        .clip(RoundedCornerShape(AppDimens.radiusSm))
                ) {
                    AsyncImage(
                        model = uri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}
