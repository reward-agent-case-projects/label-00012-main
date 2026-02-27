package com.exam.management.service

import com.exam.management.dao.ScoreDao
import com.exam.management.dao.StudentDao
import com.exam.management.model.Score
import org.slf4j.LoggerFactory

class ScoreService {
    private val logger = LoggerFactory.getLogger(ScoreService::class.java)
    private val scoreDao = ScoreDao()
    private val studentDao = StudentDao()

    companion object {
        // 校验常量
        private const val MAX_SUBJECT_LENGTH = 20
        private const val MAX_SEMESTER_LENGTH = 20
        private const val MIN_SCORE = 0.0
        private const val MAX_SCORE = 100.0
        // 学期格式正则：支持 "2024-1", "2024-2", "2024春", "2024秋", "2024-2025-1" 等格式
        private val SEMESTER_PATTERN = Regex("^\\d{4}(-\\d{4})?[-]?[1-2春秋]?$")
        // 常见科目列表（可扩展）
        private val COMMON_SUBJECTS = setOf(
            "语文", "数学", "英语", "物理", "化学", "生物", "历史", "地理", "政治",
            "Chinese", "Math", "English", "Physics", "Chemistry", "Biology", "History", "Geography", "Politics"
        )
    }

    /**
     * 校验成绩输入
     */
    data class ScoreValidationResult(val isValid: Boolean, val errorMessage: String = "")

    fun validateScoreInput(subject: String, scoreValue: Double, semester: String): ScoreValidationResult {
        // 科目校验
        if (subject.isBlank()) {
            return ScoreValidationResult(false, "科目名称不能为空")
        }
        if (subject.length > MAX_SUBJECT_LENGTH) {
            return ScoreValidationResult(false, "科目名称长度不能超过${MAX_SUBJECT_LENGTH}个字符")
        }

        // 分数校验
        if (scoreValue < MIN_SCORE || scoreValue > MAX_SCORE) {
            return ScoreValidationResult(false, "分数必须在${MIN_SCORE.toInt()}到${MAX_SCORE.toInt()}之间")
        }

        // 学期校验
        if (semester.isBlank()) {
            return ScoreValidationResult(false, "学期不能为空")
        }
        if (semester.length > MAX_SEMESTER_LENGTH) {
            return ScoreValidationResult(false, "学期长度不能超过${MAX_SEMESTER_LENGTH}个字符")
        }
        if (!SEMESTER_PATTERN.matches(semester)) {
            return ScoreValidationResult(false, "学期格式无效，请使用如 '2024-1' 或 '2024春' 格式")
        }

        return ScoreValidationResult(true)
    }

    fun addScore(studentId: String, subject: String, scoreValue: Double, semester: String): Boolean {
        // 校验学号
        if (studentId.isBlank()) {
            logger.warn("添加成绩失败: 学号不能为空")
            return false
        }

        val student = studentDao.getStudentByStudentId(studentId)
        if (student == null) {
            logger.warn("添加成绩失败: 学号 {} 对应的学生不存在", studentId)
            return false
        }
        
        // 校验成绩输入
        val validation = validateScoreInput(subject, scoreValue, semester)
        if (!validation.isValid) {
            logger.warn("添加成绩校验失败: {}", validation.errorMessage)
            return false
        }

        val score = Score(
            studentId = student.id,
            subject = subject,
            score = scoreValue,
            semester = semester
        )
        return scoreDao.addScore(score)
    }

    fun getScoresByStudentId(studentId: String): List<Score> {
        if (studentId.isBlank()) {
            logger.warn("查询成绩失败: 学号不能为空")
            return emptyList()
        }
        val student = studentDao.getStudentByStudentId(studentId) ?: return emptyList()
        return scoreDao.getScoresByStudentId(student.id)
    }

    fun updateScore(scoreId: Int, newScore: Double): Boolean {
        if (scoreId <= 0) {
            logger.warn("更新成绩失败: 无效的成绩ID {}", scoreId)
            return false
        }
        if (newScore < MIN_SCORE || newScore > MAX_SCORE) {
            logger.warn("更新成绩失败: 分数必须在{}到{}之间", MIN_SCORE.toInt(), MAX_SCORE.toInt())
            return false
        }
        return scoreDao.updateScore(Score(id = scoreId, studentId = 0, subject = "", score = newScore, semester = ""))
    }

    fun deleteScore(scoreId: Int): Boolean {
        if (scoreId <= 0) {
            logger.warn("删除成绩失败: 无效的成绩ID {}", scoreId)
            return false
        }
        return scoreDao.deleteScore(scoreId)
    }

    /**
     * 获取校验错误信息（供 UI 层显示）
     */
    fun getValidationError(subject: String, scoreValue: Double, semester: String): String? {
        val validation = validateScoreInput(subject, scoreValue, semester)
        return if (validation.isValid) null else validation.errorMessage
    }
}
