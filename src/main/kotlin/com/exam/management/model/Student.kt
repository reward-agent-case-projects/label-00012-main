package com.exam.management.model

import java.time.LocalDate

data class Student(
    val id: Int = 0,
    val name: String,
    val studentId: String,
    val className: String,
    val gender: String,
    val birthDate: LocalDate? = null
)
