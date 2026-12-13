package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ContentRepository
import com.example.viewmodel.MainViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("AMU Entrance Guide", appName)
    }

    @Test
    fun `content repository loads all editable JSON assets`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ContentRepository(context)
        val bundle = repo.loadAllContent()

        assertTrue("Expected courses loaded", bundle.courses.size >= 10)
        assertTrue("Expected study notes loaded", bundle.studyNotes.size >= 5)
        assertTrue("Expected previous papers loaded", bundle.previousPapers.size >= 5)
        assertTrue("Expected mock tests loaded", bundle.mockTests.size >= 5)
        assertTrue("Expected daily practice questions loaded", bundle.dailyPractice.size >= 5)
        assertTrue("Expected updates loaded", bundle.updates.size >= 4)
        assertTrue("Expected roadmap steps loaded", bundle.extras.roadmap.size == 4)
        assertTrue("Expected FAQs loaded", bundle.extras.faqs.size >= 5)

        val bbaCourse = bundle.courses.first { it.id == "ug_bba" }
        assertFalse("BBA should require verifying latest guide", bbaCourse.isVerifiedPathway)
        assertTrue("All mock tests must be labelled DEMO", bundle.mockTests.all { it.isDemo })
    }

    @Test
    fun `mock test scoring calculates correct incorrect and skipped`() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = ContentRepository(app)
        val bundle = repo.loadAllContent()
        val test = bundle.mockTests.first()

        val viewModel = MainViewModel(app)
        val answers = mapOf(
            0 to test.questions[0].correctIndex,
            1 to (test.questions[1].correctIndex + 1) % 4,
        )
        val result = viewModel.submitMockTest(
            test = test,
            selectedAnswers = answers,
            markedForReview = setOf(1),
            timeSpentSeconds = 45,
        )

        assertEquals(1, result.correctCount)
        assertEquals(1, result.incorrectCount)
        assertEquals(test.questions.size - 2, result.skippedCount)
        assertEquals(1, result.score)
    }
}
