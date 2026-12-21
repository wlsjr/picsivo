package com.wlsjr.picsivo.app.test

import android.net.Uri
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.wlsjr.picsivo.app.compress.CompressionResult
import com.wlsjr.picsivo.app.compress.CompressionStateHolder
import com.wlsjr.picsivo.app.compress.FileStorage
import com.wlsjr.picsivo.app.compress.OutputFormat
import com.wlsjr.picsivo.app.ui.detail.ImageDetailScreen
import com.wlsjr.picsivo.app.ui.results.ResultsScreen
import com.wlsjr.picsivo.app.viewmodel.DetailViewModel
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.*
import org.junit.runner.RunWith
import javax.inject.Inject

/**
 * 测试1: 结果页依次打开三项并重开，断言图像身份。
 */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class ResultsNavigationTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<TestActivity>()

    @Inject lateinit var stateHolder: CompressionStateHolder
    @Inject lateinit var application: android.app.Application
    @Inject lateinit var fileStorage: FileStorage

    private lateinit var testImages: List<TestImageHelper.TestImage>

    @Before
    fun setup() {
        hiltRule.inject()
        // 创建测试图片（在 @Before 中做，activity 已启动）
        testImages = TestImageHelper.createThreeTestImages(composeRule.activity)

        val results = testImages.mapIndexed { index, img ->
            CompressionResult(
                inputSize = 1000 + index * 100,
                outputSize = 500 + index * 50,
                outputBytes = ByteArray(0),
                outputFormat = OutputFormat.PNG,
                inputFileName = img.label,
                inputUri = Uri.fromFile(img.file),
                outputUri = Uri.fromFile(img.file),
                inputPath = img.file.absolutePath,
                processingTime = (100 + index * 10).toLong()
            )
        }
        stateHolder.reset()
        stateHolder.setResults(results)
    }

    @After
    fun tearDown() {
        stateHolder.reset()
        TestActivityRegistry.content.value = null
        TestImageHelper.cleanup(composeRule.activity)
    }

    private fun resultsViewModel() = com.wlsjr.picsivo.app.viewmodel.ResultsViewModel(application, stateHolder, fileStorage)

    @Test
    fun testResultsScreen_showsThreeItems() {
        // Set content AFTER activity is launched; MutableState triggers recomposition
        TestActivityRegistry.content.value = {
            ResultsScreen(
                onImageClick = {},
                onBackToHome = {},
                viewModel = resultsViewModel()
            )
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("RED_IMG_001").assertIsDisplayed()
        composeRule.onNodeWithText("GREEN_IMG_002").assertIsDisplayed()
        composeRule.onNodeWithText("BLUE_IMG_003").assertIsDisplayed()
    }

    @Test
    fun testDetailItem0_showsRED() {
        stateHolder.setSelectedResult(0)
        TestActivityRegistry.content.value = {
            ImageDetailScreen(
                recordId = "r0",
                onBackClick = {},
                viewModel = detailViewModelInjected()
            )
        }
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("RED_IMG_001").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("RED_IMG_001").assertIsDisplayed()
    }

    @Test
    fun testDetailItem1_showsGREEN() {
        stateHolder.setSelectedResult(1)
        TestActivityRegistry.content.value = {
            ImageDetailScreen(
                recordId = "r1",
                onBackClick = {},
                viewModel = detailViewModelInjected()
            )
        }
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("GREEN_IMG_002").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("GREEN_IMG_002").assertIsDisplayed()
    }

    @Test
    fun testDetailItem2_showsBLUE() {
        stateHolder.setSelectedResult(2)
        TestActivityRegistry.content.value = {
            ImageDetailScreen(
                recordId = "r2",
                onBackClick = {},
                viewModel = detailViewModelInjected()
            )
        }
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("BLUE_IMG_003").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("BLUE_IMG_003").assertIsDisplayed()
    }

    @Test
    fun testReopenItem0_afterViewingItem2_showsRED() {
        // 先查看 item 2
        stateHolder.setSelectedResult(2)
        TestActivityRegistry.content.value = {
            ImageDetailScreen(
                recordId = "r2",
                onBackClick = {},
                viewModel = detailViewModelInjected()
            )
        }
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("BLUE_IMG_003").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("BLUE_IMG_003").assertIsDisplayed()

        // 重新打开 item 0
        stateHolder.setSelectedResult(0)
        TestActivityRegistry.content.value = {
            ImageDetailScreen(
                recordId = "r0",
                onBackClick = {},
                viewModel = detailViewModelInjected()
            )
        }
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithText("RED_IMG_001").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("RED_IMG_001").assertIsDisplayed()
        composeRule.onNodeWithText("BLUE_IMG_003").assertDoesNotExist()
    }

    @Inject lateinit var dao: com.wlsjr.picsivo.app.data.local.CompressionRecordDao

    private fun detailViewModelInjected() = DetailViewModel(application, stateHolder, dao)
}
