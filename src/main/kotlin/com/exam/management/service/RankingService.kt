package com.exam.management.service

import com.exam.management.dao.ScoreDao
import com.exam.management.dao.StudentDao
import com.exam.management.model.Student

/**
 * 聚合方式枚举，用于科目排名时处理同一学生多次成绩记录
 */
enum class AggregationType {
    MAX,     // 最高分 - 适合选拔、评优场景
    LATEST,  // 最新一次 - 反映当前水平
    AVERAGE  // 平均分 - 综合考量历史表现
}

class RankingService {
    private val studentDao = StudentDao()
    private val scoreDao = ScoreDao()

    data class StudentAverage(val student: Student, val average: Double)
    data class SubjectAverage(val subject: String, val average: Double)
    data class ClassAverage(val className: String, val average: Double)

    fun calculateStudentAverage(studentId: String): Double {
        val student = studentDao.getStudentByStudentId(studentId) ?: return 0.0
        val scores = scoreDao.getScoresByStudentId(student.id)
        if (scores.isEmpty()) return 0.0
        return scores.map { it.score }.average()
    }

    fun getSubjectAverages(): List<SubjectAverage> {
        val scores = scoreDao.getAllScores()
        return scores.groupBy { it.subject }
            .map { (subject, scoreList) ->
                SubjectAverage(subject, scoreList.map { it.score }.average())
            }
            .sortedByDescending { it.average }
    }

    fun getClassAverages(): List<ClassAverage> {
        val students = studentDao.getAllStudents()
        val scores = scoreDao.getAllScores()
        
        // Map student database ID to student object for quick lookup
        val studentMap = students.associateBy { it.id }

        // Group scores by class name of the student
        val scoresByClass = scores.groupBy { 
            studentMap[it.studentId]?.className ?: "Unknown" 
        }

        return scoresByClass.map { (className, scoreList) ->
            ClassAverage(className, scoreList.map { it.score }.average())
        }.sortedByDescending { it.average }
    }

    fun rankStudentsByTotalScore(): List<Pair<Student, Double>> {
        val students = studentDao.getAllStudents()
        val scores = scoreDao.getAllScores()
        val studentMap = students.associateBy { it.id }

        val studentTotalScores = scores.groupBy { it.studentId }
            .mapNotNull { (studentId, scoreList) ->
                val student = studentMap[studentId]
                if (student != null) {
                    student to scoreList.sumOf { it.score }
                } else {
                    null
                }
            }
            .sortedByDescending { it.second }

        return studentTotalScores
    }
    
    /**
     * 按科目排名（支持聚合方式）
     * 当同一学生同一科目有多学期记录时，根据聚合方式计算代表分数
     * 
     * @param subject 科目名称
     * @param aggregation 聚合方式（默认为最高分）
     * @return 学生及其代表分数的列表，按分数降序排列
     */
    fun rankStudentsBySubject(
        subject: String, 
        aggregation: AggregationType = AggregationType.MAX
    ): List<Pair<Student, Double>> {
        val students = studentDao.getAllStudents()
        val scores = scoreDao.getAllScores().filter { it.subject.equals(subject, ignoreCase = true) }
        val studentMap = students.associateBy { it.id }
        
        // 按学生分组后聚合
        return scores.groupBy { it.studentId }
            .mapNotNull { (studentId, studentScores) ->
                val student = studentMap[studentId] ?: return@mapNotNull null
                
                val representativeScore = when (aggregation) {
                    AggregationType.MAX -> studentScores.maxOf { it.score }
                    AggregationType.LATEST -> studentScores.maxByOrNull { it.semester }?.score ?: 0.0
                    AggregationType.AVERAGE -> studentScores.map { it.score }.average()
                }
                
                student to representativeScore
            }
            .sortedByDescending { it.second }
    }

    /**
     * 班级内部排名 - 查看某个班级内学生的成绩排名
     * 
     * @param className 班级名称
     * @return 该班级学生及其总分的列表，按总分降序排列
     */
    fun rankStudentsInClass(className: String): List<Pair<Student, Double>> {
        val students = studentDao.getAllStudents()
            .filter { it.className.equals(className, ignoreCase = true) }
        val scores = scoreDao.getAllScores()
        val studentIds = students.map { it.id }.toSet()
        
        // 只计算该班级学生的成绩
        val studentTotalScores = scores
            .filter { it.studentId in studentIds }
            .groupBy { it.studentId }
            .mapNotNull { (studentId, scoreList) ->
                val student = students.find { it.id == studentId }
                if (student != null) {
                    student to scoreList.sumOf { it.score }
                } else {
                    null
                }
            }
            .sortedByDescending { it.second }
        
        return studentTotalScores
    }

    /**
     * 获取所有班级名称列表
     * 
     * @return 班级名称列表
     */
    fun getAllClassNames(): List<String> {
        return studentDao.getAllStudents()
            .map { it.className }
            .distinct()
            .sorted()
    }

    /**
     * 班级之间排名 - 比较各班级的整体成绩
     * 复用 getClassAverages() 方法
     * 
     * @return 班级平均分排名列表
     */
    fun rankClasses(): List<ClassAverage> {
        return getClassAverages()
    }
}
