package com.exam.management.dao

import com.exam.management.model.Student
import org.slf4j.LoggerFactory
import java.sql.Date
import java.sql.ResultSet

class StudentDao {
    private val logger = LoggerFactory.getLogger(StudentDao::class.java)

    fun addStudent(student: Student): Boolean {
        val sql = "INSERT INTO students (name, student_id, class_name, gender, birth_date) VALUES (?, ?, ?, ?, ?)"
        
        return try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareStatement(sql).use { stmt ->
                    stmt.setString(1, student.name)
                    stmt.setString(2, student.studentId)
                    stmt.setString(3, student.className)
                    stmt.setString(4, student.gender)
                    stmt.setDate(5, student.birthDate?.let { Date.valueOf(it) })
                    val result = stmt.executeUpdate() > 0
                    if (result) {
                        logger.info("添加学生成功: studentId={}, name={}", student.studentId, student.name)
                    }
                    result
                }
            }
        } catch (e: Exception) {
            logger.error("添加学生失败: studentId={}, name={}, 错误: {}", 
                student.studentId, student.name, e.message, e)
            false
        }
    }

    fun getAllStudents(): List<Student> {
        val students = mutableListOf<Student>()
        val sql = "SELECT * FROM students"
        
        try {
            DatabaseConnection.getConnection().use { conn ->
                conn.createStatement().use { stmt ->
                    val rs = stmt.executeQuery(sql)
                    while (rs.next()) {
                        students.add(mapRowToStudent(rs))
                    }
                }
            }
            logger.debug("查询所有学生成功, 共 {} 条记录", students.size)
        } catch (e: Exception) {
            logger.error("查询所有学生失败: {}", e.message, e)
        }
        return students
    }

    fun getStudentByStudentId(studentId: String): Student? {
        val sql = "SELECT * FROM students WHERE student_id = ?"
        
        try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareStatement(sql).use { stmt ->
                    stmt.setString(1, studentId)
                    val rs = stmt.executeQuery()
                    if (rs.next()) {
                        val student = mapRowToStudent(rs)
                        logger.debug("查询学生成功: studentId={}", studentId)
                        return student
                    }
                }
            }
            logger.debug("未找到学生: studentId={}", studentId)
        } catch (e: Exception) {
            logger.error("查询学生失败: studentId={}, 错误: {}", studentId, e.message, e)
        }
        return null
    }

    fun updateStudent(student: Student): Boolean {
        val sql = "UPDATE students SET name = ?, class_name = ?, gender = ?, birth_date = ? WHERE student_id = ?"
        
        return try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareStatement(sql).use { stmt ->
                    stmt.setString(1, student.name)
                    stmt.setString(2, student.className)
                    stmt.setString(3, student.gender)
                    stmt.setDate(4, student.birthDate?.let { Date.valueOf(it) })
                    stmt.setString(5, student.studentId)
                    val result = stmt.executeUpdate() > 0
                    if (result) {
                        logger.info("更新学生成功: studentId={}", student.studentId)
                    } else {
                        logger.warn("更新学生失败，记录不存在: studentId={}", student.studentId)
                    }
                    result
                }
            }
        } catch (e: Exception) {
            logger.error("更新学生失败: studentId={}, 错误: {}", student.studentId, e.message, e)
            false
        }
    }

    fun deleteStudent(studentId: String): Boolean {
        val sql = "DELETE FROM students WHERE student_id = ?"
        
        return try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareStatement(sql).use { stmt ->
                    stmt.setString(1, studentId)
                    val result = stmt.executeUpdate() > 0
                    if (result) {
                        logger.info("删除学生成功: studentId={}", studentId)
                    } else {
                        logger.warn("删除学生失败，记录不存在: studentId={}", studentId)
                    }
                    result
                }
            }
        } catch (e: Exception) {
            logger.error("删除学生失败: studentId={}, 错误: {}", studentId, e.message, e)
            false
        }
    }
    
    fun exists(studentId: String): Boolean {
        return getStudentByStudentId(studentId) != null
    }

    private fun mapRowToStudent(rs: ResultSet): Student {
        return Student(
            id = rs.getInt("id"),
            name = rs.getString("name"),
            studentId = rs.getString("student_id"),
            className = rs.getString("class_name"),
            gender = rs.getString("gender"),
            birthDate = rs.getDate("birth_date")?.toLocalDate()
        )
    }
}
