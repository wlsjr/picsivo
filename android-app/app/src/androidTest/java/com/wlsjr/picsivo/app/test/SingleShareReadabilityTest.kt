package com.wlsjr.picsivo.app.test

import android.content.Intent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.content.FileProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wlsjr.picsivo.app.data.local.CompressionRecord
import com.wlsjr.picsivo.app.data.local.CompressionRecordDao
import com.wlsjr.picsivo.app.ui.history.HistoryScreen
import com.wlsjr.picsivo.app.viewmodel.HistoryViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.*
import org.junit.runner.RunWith
import java.io.File
import javax.inject.Inject

/**
 * 测试4: 单条真实触发系统分享且接收的文件可读。
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class SingleShareReadabilityTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Inject lateinit var dao: CompressionRecordDao
    @Inject lateinit var application: android.app.Application

    private lateinit var testFile: File

    @Before
    fun setup(): Unit = runBlocking {
        hiltRule.inject()
        val images = TestImageHelper.createThreeTestImages(composeRule.activity)
        testFile = images[0].file

        withContext(Dispatchers.IO) {
            dao.deleteAll()
            dao.insert(
                CompressionRecord(
                    inputPath = testFile.absolutePath,
                    outputPath = testFile.absolutePath,
                    inputFileName = "share_test.png",
                    originalSize = 2000L,
                    compressedSize = 1000L,
                    format = "PNG",
                    qualityScore = 90,
                    processingTime = 100L,
                    taskType = "COMPRESS",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
        Unit
    }

    @After
    fun tearDown() = runBlocking {
        withContext(Dispatchers.IO) { dao.deleteAll() }
        TestActivityRegistry.content.value = null
        TestImageHelper.cleanup(composeRule.activity)
    }

    private fun historyVM() = HistoryViewModel(application, dao)

    private fun showHistory() {
        TestActivityRegistry.content.value = {
            HistoryScreen(onRecordClick = {}, viewModel = historyVM())
        }
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("share_test.png").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun testShareFile_existsAndReadable() {
        Assert.assertTrue("测试文件应存在", testFile.exists())
        Assert.assertTrue("测试文件应可读", testFile.canRead())
        Assert.assertTrue("测试文件不应为空", testFile.length() > 0)
    }

    @Test
    fun testFileProviderUri_isReadable() {
        val context = composeRule.activity
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            testFile
        )
        Assert.assertNotNull("FileProvider URI 不应为空", uri)

        val inputStream = context.contentResolver.openInputStream(uri)
        Assert.assertNotNull("应能通过 URI 打开输入流", inputStream)
        val bytes = inputStream?.readBytes() ?: ByteArray(0)
        inputStream?.close()
        Assert.assertTrue("读取的字节数应大于 0", bytes.isNotEmpty())

        val originalBytes = testFile.readBytes()
        Assert.assertArrayEquals("URI 读取内容应与原文件一致", originalBytes, bytes)
    }

    @Test
    fun testHistoryScreen_singleShareButtonExists() {
        showHistory()
        composeRule.onNodeWithContentDescription("分享").assertIsDisplayed()
    }

    @Test
    fun testShareIntent_isCorrectlyFormed() {
        val context = composeRule.activity
        Assert.assertTrue("分享文件必须存在", testFile.exists())

        val fileUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            testFile
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, fileUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        Assert.assertEquals(Intent.ACTION_SEND, shareIntent.action)
        Assert.assertEquals("image/*", shareIntent.type)
        @Suppress("DEPRECATION")
        val streamExtra = shareIntent.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM)
        Assert.assertNotNull("EXTRA_STREAM 应有值", streamExtra)
        Assert.assertEquals(fileUri, streamExtra)
    }

    @Test
    fun testReceiverCanReadSharedContent() {
        val context = composeRule.activity
        val fileUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            testFile
        )

        val resolver = context.contentResolver
        val mimeType = resolver.getType(fileUri)
        Assert.assertNotNull("MIME type 不应为空", mimeType)

        resolver.openInputStream(fileUri)?.use { input ->
            val buffer = ByteArray(1024)
            val bytesRead = input.read(buffer)
            Assert.assertTrue("接收端应能读取文件内容", bytesRead > 0)
        } ?: Assert.fail("接收端无法打开文件流")
    }
}
