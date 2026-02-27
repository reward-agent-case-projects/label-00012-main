package com.exam.management.model

data class Score(
    val id: Int = 0,
    val studentId: Int,
    val subject: String,
    val score: Double,
    val semester: String
)
