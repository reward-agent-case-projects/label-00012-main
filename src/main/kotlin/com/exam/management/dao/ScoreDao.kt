package com.exam.management.dao

import com.exam.management.model.Score
import org.slf4j.LoggerFactory
import java.sql.ResultSet

class ScoreDao {
    private val logger = LoggerFactory.getLogger(ScoreDao::class.java)

    fun addScore(score: Score): Boolean {
        val sql = "INSERT INTO scores (student_id, subject, score, semester) VALUES (?, ?, ?, ?)"
        
        return try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareStatement(sql).use { stmt ->
                    stmt.setInt(1, score.studentId)
                    stmt.setString(2, score.subject)
                    stmt.setDouble(3, score.score)
                    stmt.setString(4, score.semester)
                    val result = stmt.executeUpdate() > 0
                    if (result) {
                        logger.info("添加成绩成功: studentId={}, subject={}, score={}, semester={}", 
                            score.studentId, score.subject, score.score, score.semester)
                    }
                    result
                }
            }
        } catch (e: Exception) {
            logger.error("添加成绩失败: studentId={}, subject={}, 错误: {}", 
                score.studentId, score.subject, e.message, e)
            false
        }
    }

    fun getScoresByStudentId(studentId: Int): List<Score> {
        val scores = mutableListOf<Score>()
        val sql = "SELECT * FROM scores WHERE student_id = ?"
        
        try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareStatement(sql).use { stmt ->
                    stmt.setInt(1, studentId)
                    val rs = stmt.executeQuery()
                    while (rs.next()) {
                        scores.add(mapRowToScore(rs))
                    }
                }
            }
            logger.debug("查询学生成绩成功: studentId={}, 共 {} 条记录", studentId, scores.size)
        } catch (e: Exception) {
            logger.error("查询学生成绩失败: studentId={}, 错误: {}", studentId, e.message, e)
        }
        return scores
    }

    fun getAllScores(): List<Score> {
        val scores = mutableListOf<Score>()
        val sql = "SELECT * FROM scores"
        
        try {
            DatabaseConnection.getConnection().use { conn ->
                conn.createStatement().use { stmt ->
                    val rs = stmt.executeQuery(sql)
                    while (rs.next()) {
                        scores.add(mapRowToScore(rs))
                    }
                }
            }
            logger.debug("查询所有成绩成功, 共 {} 条记录", scores.size)
        } catch (e: Exception) {
            logger.error("查询所有成绩失败: {}", e.message, e)
        }
        return scores
    }

    fun updateScore(score: Score): Boolean {
        if (score.id == 0) {
            logger.warn("更新成绩失败: 无效的成绩ID")
            return false
        }
        
        val sql = "UPDATE scores SET score = ? WHERE id = ?"
        
        return try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareStatement(sql).use { stmt ->
                    stmt.setDouble(1, score.score)
                    stmt.setInt(2, score.id)
                    val result = stmt.executeUpdate() > 0
                    if (result) {
                        logger.info("更新成绩成功: id={}, newScore={}", score.id, score.score)
                    } else {
                        logger.warn("更新成绩失败，记录不存在: id={}", score.id)
                    }
                    result
                }
            }
        } catch (e: Exception) {
            logger.error("更新成绩失败: id={}, 错误: {}", score.id, e.message, e)
            false
        }
    }

    fun deleteScore(id: Int): Boolean {
        val sql = "DELETE FROM scores WHERE id = ?"
        
        return try {
            DatabaseConnection.getConnection().use { conn ->
                conn.prepareStatement(sql).use { stmt ->
                    stmt.setInt(1, id)
                    val result = stmt.executeUpdate() > 0
                    if (result) {
                        logger.info("删除成绩成功: id={}", id)
                    } else {
                        logger.warn("删除成绩失败，记录不存在: id={}", id)
                    }
                    result
                }
            }
        } catch (e: Exception) {
            logger.error("删除成绩失败: id={}, 错误: {}", id, e.message, e)
            false
        }
    }

    private fun mapRowToScore(rs: ResultSet): Score {
        return Score(
            id = rs.getInt("id"),
            studentId = rs.getInt("student_id"),
            subject = rs.getString("subject"),
            score = rs.getDouble("score"),
            semester = rs.getString("semester")
        )
    }
}
