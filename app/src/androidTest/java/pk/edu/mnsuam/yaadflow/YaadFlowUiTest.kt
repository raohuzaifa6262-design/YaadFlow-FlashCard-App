package pk.edu.mnsuam.yaadflow

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class YaadFlowUiTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun todayDashboard_showsQueueAndNavigatesToInsights() {
        rule.onNodeWithText("Ready to recall?").assertIsDisplayed()
        rule.onNodeWithText("Start Reviewing").assertIsDisplayed()
        rule.onNodeWithText("Insights").performClick()
        rule.onNodeWithText("Learning Insights").assertIsDisplayed()
        rule.onNodeWithText("Algorithm Lab: FSRS-5 vs SM-2").assertIsDisplayed()
    }

    @Test
    fun startStudySession_revealsAnswerAndFsrsButtons() {
        rule.onNodeWithText("Start Reviewing").performClick()
        rule.onNodeWithText("Show Answer").assertIsDisplayed().performClick()
        rule.onNodeWithText("Again").assertIsDisplayed()
        rule.onNodeWithText("Good").assertIsDisplayed()
        rule.onNodeWithText("Easy").assertIsDisplayed()
    }
}
