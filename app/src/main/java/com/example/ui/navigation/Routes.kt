package com.example.ui.navigation

object Routes {
    const val HOME = "home"
    const val COURSES = "courses"
    const val PREPARE = "prepare"
    const val MOCK_TESTS = "mock_tests"
    const val COURSE_DETAIL = "course_detail/{courseId}"
    const val MOCK_ENGINE = "mock_engine/{testId}"
    const val MOCK_RESULT = "mock_result"
    const val SEARCH = "search"
    const val UPDATES = "updates"
    const val DASHBOARD = "dashboard"
    const val INFO = "info/{tabIndex}"

    fun courseDetail(courseId: String) = "course_detail/$courseId"
    fun mockEngine(testId: String) = "mock_engine/$testId"
    fun info(tabIndex: Int = 0) = "info/$tabIndex"
}

enum class PrepareTab(val index: Int) {
    NOTES(0),
    PAPERS(1),
    DAILY(2),
}

enum class InfoTab(val index: Int) {
    ABOUT(0),
    CONTACT(1),
    PRIVACY(2),
    TERMS(3),
    DISCLAIMER(4),
}
