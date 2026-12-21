package com.wlsjr.picsivo.app.test

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
import javax.inject.Inject

/**
 * 测试3: 有记录时右上两个独立入口（分享/删除），先选择再确认，
 * 取消无副作用，选中两条确认删除仅余第三条，确认分享接收两张。
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class HistoryBatchOperationsTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Inject lateinit var dao: CompressionRecordDao
    @Inject lateinit var application: android.app.Application

    private val testTimestamp = System.currentTimeMillis()

    @Before
    fun setup() = runBlocking {
        hiltRule.inject()
        val images = TestImageHelper.createThreeTestImages(composeRule.activity)

        withContext(Dispatchers.IO) {
            dao.deleteAll()
            images.forEachIndexed { index, img ->
                dao.insert(
                    CompressionRecord(
                        inputPath = img.file.absolutePath,
                        outputPath = img.file.absolutePath,
                        inputFileName = img.label,
                        originalSize = 2000L - index * 200,
                        compressedSize = 1000L - index * 100,
                        format = "PNG",
                        qualityScore = 90,
                        processingTime = 100L,
                        taskType = "COMPRESS",
                        timestamp = testTimestamp + index * 1000
                    )
                )
            }
        }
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
            composeRule.onAllNodesWithText("RED_IMG_001").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun testHistoryScreen_showsShareAndDeleteEntries() {
        showHistory()
        composeRule.onNodeWithContentDescription("批量分享").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("批量删除").assertIsDisplayed()
    }

    @Test
    fun testCancelDelete_noSideEffects() {
        showHistory()

        // 点击批量删除进入多选模式
        composeRule.onNodeWithContentDescription("批量删除").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithText("取消").fetchSemanticsNodes().isNotEmpty()
        }

        // 点击取消退出多选
        composeRule.onNodeWithText("取消").performClick()
        composeRule.waitForIdle()

        // 断言：3 条记录全部还在
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithText("RED_IMG_001").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("RED_IMG_001").assertIsDisplayed()
        composeRule.onNodeWithText("GREEN_IMG_002").assertIsDisplayed()
        composeRule.onNodeWithText("BLUE_IMG_003").assertIsDisplayed()

        val count = runBlocking {
            withContext(Dispatchers.IO) { dao.getRecordCountOnce() }
        }
        Assert.assertEquals(3, count)
    }

    @Test
    fun testCancelShare_noSideEffects() {
        showHistory()

        // 点击批量分享进入多选模式
        composeRule.onNodeWithContentDescription("批量分享").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithText("取消").fetchSemanticsNodes().isNotEmpty()
        }

        // 不选择任何项，直接取消
        composeRule.onNodeWithText("取消").performClick()
        composeRule.waitForIdle()

        // 3 条记录全部还在
        composeRule.onNodeWithText("RED_IMG_001").assertIsDisplayed()
        composeRule.onNodeWithText("GREEN_IMG_002").assertIsDisplayed()
        composeRule.onNodeWithText("BLUE_IMG_003").assertIsDisplayed()

        val count = runBlocking {
            withContext(Dispatchers.IO) { dao.getRecordCountOnce() }
        }
        Assert.assertEquals(3, count)
    }

    @Test
    fun testSelectTwoConfirmDelete_onlyThirdRemains() {
        showHistory()

        // 点击批量删除
        composeRule.onNodeWithContentDescription("批量删除").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithText("取消").fetchSemanticsNodes().isNotEmpty()
        }

        // 选择第1条和第2条
        composeRule.onNodeWithText("RED_IMG_001").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("GREEN_IMG_002").performClick()
        composeRule.waitForIdle()

        // 验证选择了 2 项
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithText("已选择 2 项").fetchSemanticsNodes().isNotEmpty()
        }

        // 点击删除按钮（MultiSelectTopBar 中的 "🗑️删除"）
        composeRule.onNodeWithText("🗑️删除").performClick()
        composeRule.waitForIdle()

        // 确认删除对话框出现
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithText("确认删除").fetchSemanticsNodes().isNotEmpty()
        }

        // 对话框内点击确认删除（与 "取消" 同级的 "删除"）
        composeRule.onNode(
            hasText("删除") and hasAnySibling(hasText("取消"))
        ).performClick()
        composeRule.waitForIdle()

        // 断言：仅第三条记录保留
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("BLUE_IMG_003").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("RED_IMG_001").assertDoesNotExist()
        composeRule.onNodeWithText("GREEN_IMG_002").assertDoesNotExist()
        composeRule.onNodeWithText("BLUE_IMG_003").assertIsDisplayed()

        val count = runBlocking {
            withContext(Dispatchers.IO) { dao.getRecordCountOnce() }
        }
        Assert.assertEquals(1, count)
    }

    @Test
    fun testSelectTwoConfirmShare_showsTwoCount() {
        showHistory()

        // 点击批量分享
        composeRule.onNodeWithContentDescription("批量分享").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithText("取消").fetchSemanticsNodes().isNotEmpty()
        }

        // 选择第1条和第2条
        composeRule.onNodeWithText("RED_IMG_001").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("GREEN_IMG_002").performClick()
        composeRule.waitForIdle()

        // 验证选择了 2 项
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithText("已选择 2 项").fetchSemanticsNodes().isNotEmpty()
        }

        // 点击分享按钮
        composeRule.onNodeWithText("📤分享").performClick()
        composeRule.waitForIdle()

        // 确认分享对话框出现
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodesWithText("确认分享").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("分享选中的 2 张图片？").assertIsDisplayed()
    }
}
