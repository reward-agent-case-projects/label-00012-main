package com.exam.management.service

import com.exam.management.dao.StudentDao
import com.exam.management.model.Student
import org.slf4j.LoggerFactory

/**
 * 校验结果类，包含是否有效和错误信息
 */
data class ValidationResult(val isValid: Boolean, val errorMessage: String = "")

class StudentService {
    private val logger = LoggerFactory.getLogger(StudentService::class.java)
    private val studentDao = StudentDao()

    companion object {
        // 校验常量
        private const val MAX_NAME_LENGTH = 50
        private const val MAX_STUDENT_ID_LENGTH = 20
        private const val MAX_CLASS_NAME_LENGTH = 20
        private val VALID_GENDERS = setOf("男", "女", "M", "F", "Male", "Female")
    }

    /**
     * 校验学生信息
     */
    fun validateStudent(student: Student): ValidationResult {
        // 学号校验
        if (student.studentId.isBlank()) {
            return ValidationResult(false, "学号不能为空")
        }
        if (student.studentId.length > MAX_STUDENT_ID_LENGTH) {
            return ValidationResult(false, "学号长度不能超过${MAX_STUDENT_ID_LENGTH}个字符")
        }
        if (!student.studentId.matches(Regex("^[A-Za-z0-9]+$"))) {
            return ValidationResult(false, "学号只能包含字母和数字")
        }

        // 姓名校验
        if (student.name.isBlank()) {
            return ValidationResult(false, "姓名不能为空")
        }
        if (student.name.length > MAX_NAME_LENGTH) {
            return ValidationResult(false, "姓名长度不能超过${MAX_NAME_LENGTH}个字符")
        }

        // 班级校验
        if (student.className.isBlank()) {
            return ValidationResult(false, "班级不能为空")
        }
        if (student.className.length > MAX_CLASS_NAME_LENGTH) {
            return ValidationResult(false, "班级名称长度不能超过${MAX_CLASS_NAME_LENGTH}个字符")
        }

        // 性别校验
        if (student.gender.isBlank()) {
            return ValidationResult(false, "性别不能为空")
        }
        if (!VALID_GENDERS.any { it.equals(student.gender, ignoreCase = true) }) {
            return ValidationResult(false, "性别格式无效，请输入: 男/女 或 M/F")
        }

        return ValidationResult(true)
    }

    fun addStudent(student: Student): Boolean {
        // 校验输入
        val validation = validateStudent(student)
        if (!validation.isValid) {
            logger.warn("添加学生校验失败: {}", validation.errorMessage)
            return false
        }

        // 检查学号是否已存在
        if (studentDao.exists(student.studentId)) {
            logger.warn("添加学生失败: 学号 {} 已存在", student.studentId)
            return false
        }

        return studentDao.addStudent(student)
    }

    fun getAllStudents(): List<Student> {
        return studentDao.getAllStudents()
    }

    fun getStudentByStudentId(studentId: String): Student? {
        return studentDao.getStudentByStudentId(studentId)
    }

    fun updateStudent(student: Student): Boolean {
        // 校验输入（更新时允许学号为已存在的）
        val validation = validateStudent(student)
        if (!validation.isValid) {
            logger.warn("更新学生校验失败: {}", validation.errorMessage)
            return false
        }

        if (!studentDao.exists(student.studentId)) {
            logger.warn("更新学生失败: 学号 {} 不存在", student.studentId)
            return false
        }
        return studentDao.updateStudent(student)
    }

    fun deleteStudent(studentId: String): Boolean {
        if (studentId.isBlank()) {
            logger.warn("删除学生失败: 学号不能为空")
            return false
        }
        if (!studentDao.exists(studentId)) {
            logger.warn("删除学生失败: 学号 {} 不存在", studentId)
            return false
        }
        return studentDao.deleteStudent(studentId)
    }

    /**
     * 获取校验错误信息（供 UI 层显示）
     */
    fun getValidationError(student: Student): String? {
        val validation = validateStudent(student)
        return if (validation.isValid) null else validation.errorMessage
    }
}
