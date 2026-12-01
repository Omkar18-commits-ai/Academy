package com.academy.manager.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val DASHBOARD = "dashboard"
    const val STUDENTS_LIST = "students_list"
    const val STUDENT_DETAIL = "student_detail/{studentId}"
    const val ADD_ADMISSION = "add_admission"
    const val RECORD_PAYMENT = "record_payment/{studentId}"
    const val ATTENDANCE = "attendance"
    const val DUE_FOLLOW_UP = "due_follow_up"
    const val REPORTS = "reports"
    const val SETTINGS = "settings"
    const val RECEIPT = "receipt/{paymentId}"

    fun studentDetail(studentId: Long) = "student_detail/$studentId"
    fun recordPayment(studentId: Long) = "record_payment/$studentId"
    fun receipt(paymentId: Long) = "receipt/$paymentId"
}
