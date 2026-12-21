package com.wlsjr.picsivo.app.test

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wlsjr.picsivo.app.data.local.CompressionRecord
import com.wlsjr.picsivo.app.data.local.CompressionRecordDao
import com.wlsjr.picsivo.app.ui.detail.ImageDetailScreen
import com.wlsjr.picsivo.app.ui.history.HistoryScreen
import com.wlsjr.picsivo.app.viewmodel.DetailViewModel
import com.wlsjr.picsivo.app.viewmodel.HistoryViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.*
import org.junit.runner.RunWith
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

/**
 * 测试2: 历史列表及详情实际显示相同的年月日时分秒，核实 timestamp 参数传入。
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class TimestampDisplayTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Inject lateinit var dao: CompressionRecordDao
    @Inject lateinit var application: android.app.Application

    private val FIXED_TIMESTAMP = 1702634400000L // 2023-12-15 14:00:00 UTC
    private lateinit var expectedFormatted: String
    private var insertedRecordId: Long = 0

    @Before
    fun setup() = runBlocking {
        hiltRule.inject()
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        expectedFormatted = sdf.format(Date(FIXED_TIMESTAMP))

        val images = TestImageHelper.createThreeTestImages(composeRule.activity)
        val img = images[0]

        withContext(Dispatchers.IO) {
            dao.deleteAll()
            insertedRecordId = dao.insert(
                CompressionRecord(
                    inputPath = img.file.absolutePath,
                    outputPath = img.file.absolutePath,
                    inputFileName = "timestamp_test.png",
                    originalSize = 2048L,
                    compressedSize = 1024L,
                    format = "PNG",
                    qualityScore = 92,
                    processingTime = 150L,
                    taskType = "COMPRESS",
                    timestamp = FIXED_TIMESTAMP
                )
            )
        }
    }

    @After
    fun tearDown() = runBlocking {
        withContext(Dispatchers.IO) { dao.deleteAll() }
        TestActivityRegistry.content.value = null
        TestImageHelper.cleanup(composeRule.activity)
    }

    private fun historyVM() = HistoryViewModel(application, dao)
    private fun detailVM() = com.wlsjr.picsivo.app.viewmodel.DetailViewModel(application,
        com.wlsjr.picsivo.app.compress.CompressionStateHolder(), dao)

    @Test
    fun testHistoryList_showsTimestamp() {
        TestActivityRegistry.content.value = {
            HistoryScreen(onRecordClick = {}, viewModel = historyVM())
        }
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText(expectedFormatted).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(expectedFormatted).assertIsDisplayed()
        composeRule.onNodeWithText("timestamp_test.png").assertIsDisplayed()
    }

    @Test
    fun testDetailScreen_showsSameTimestamp() {
        TestActivityRegistry.content.value = {
            ImageDetailScreen(
                recordId = "h$insertedRecordId",
                onBackClick = {},
                viewModel = detailVM()
            )
        }
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText(expectedFormatted).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(expectedFormatted).assertIsDisplayed()
        composeRule.onNodeWithText("生成时间").assertIsDisplayed()
    }

    @Test
    fun testHistoryAndDetail_timestampMatch() {
        // 先显示 History
        TestActivityRegistry.content.value = {
            HistoryScreen(onRecordClick = {}, viewModel = historyVM())
        }
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText(expectedFormatted).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(expectedFormatted).assertExists()

        // 切换到 Detail
        TestActivityRegistry.content.value = {
            ImageDetailScreen(
                recordId = "h$insertedRecordId",
                onBackClick = {},
                viewModel = detailVM()
            )
        }
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText(expectedFormatted).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(expectedFormatted).assertIsDisplayed()
        composeRule.onNodeWithText("生成时间").assertIsDisplayed()
    }
}
