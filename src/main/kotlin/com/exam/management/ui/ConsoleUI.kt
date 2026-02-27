package com.exam.management.ui

import com.exam.management.model.Student
import com.exam.management.service.AggregationType
import com.exam.management.service.RankingService
import com.exam.management.service.ScoreService
import com.exam.management.service.StudentService
import java.time.LocalDate
import java.time.format.DateTimeParseException

class ConsoleUI {
    private val studentService = StudentService()
    private val scoreService = ScoreService()
    private val rankingService = RankingService()

    fun start() {
        while (true) {
            println("\n=== 学生成绩管理系统 ===")
            println("1. 学生信息管理")
            println("2. 成绩管理")
            println("3. 成绩统计")
            println("4. 学生排名")
            println("5. 退出系统")
            print("请选择功能: ")

            when (readlnOrNull()?.trim()) {
                "1" -> studentManagementMenu()
                "2" -> scoreManagementMenu()
                "3" -> statisticsMenu()
                "4" -> rankingMenu()
                "5" -> {
                    println("感谢使用，再见！")
                    return
                }
                else -> println("输入无效，请重试。")
            }
        }
    }

    private fun studentManagementMenu() {
        while (true) {
            println("\n--- 学生信息管理 ---")
            println("1. 添加学生信息")
            println("2. 查询学生信息")
            println("3. 修改学生信息")
            println("4. 删除学生信息")
            println("5. 返回主菜单")
            print("请选择: ")

            when (readlnOrNull()?.trim()) {
                "1" -> addStudent()
                "2" -> queryStudent()
                "3" -> updateStudent()
                "4" -> deleteStudent()
                "5" -> return
                else -> println("输入无效，请重试。")
            }
        }
    }

    private fun addStudent() {
        println("\n[添加学生]")
        print("请输入姓名: ")
        val name = readlnOrNull() ?: ""
        print("请输入学号 (字母和数字): ")
        val studentId = readlnOrNull() ?: ""
        print("请输入班级: ")
        val className = readlnOrNull() ?: ""
        print("请输入性别 (男/女 或 M/F): ")
        val gender = readlnOrNull() ?: ""
        print("请输入出生日期 (YYYY-MM-DD, 可选): ")
        val dateStr = readlnOrNull()
        
        val birthDate = try {
            if (!dateStr.isNullOrBlank()) LocalDate.parse(dateStr) else null
        } catch (e: DateTimeParseException) {
            println("日期格式错误，将忽略出生日期。")
            null
        }

        val student = Student(name = name, studentId = studentId, className = className, gender = gender, birthDate = birthDate)
        
        // 先进行校验并显示详细错误信息
        val validationError = studentService.getValidationError(student)
        if (validationError != null) {
            println("输入校验失败: $validationError")
            return
        }
        
        if (studentService.addStudent(student)) {
            println("学生添加成功！")
        } else {
            println("学生添加失败，该学号可能已存在。")
        }
    }

    private fun queryStudent() {
        println("\n[查询学生]")
        println("1. 查询所有学生")
        println("2. 按学号查询")
        print("请选择: ")
        when (readlnOrNull()?.trim()) {
            "1" -> {
                val students = studentService.getAllStudents()
                printStudentsTable(students)
            }
            "2" -> {
                print("请输入学号: ")
                val id = readlnOrNull() ?: ""
                val student = studentService.getStudentByStudentId(id)
                if (student != null) {
                    printStudentsTable(listOf(student))
                } else {
                    println("未找到该学号的学生。")
                }
            }
            else -> println("无效选择")
        }
    }

    private fun updateStudent() {
        println("\n[修改学生]")
        print("请输入要修改的学生学号: ")
        val studentId = readlnOrNull() ?: ""
        val existing = studentService.getStudentByStudentId(studentId)
        if (existing == null) {
            println("未找到该学号的学生。")
            return
        }
        
        println("当前信息: $existing")
        println("请输入新信息 (直接回车保持原值):")
        
        print("姓名 [${existing.name}]: ")
        val nameInput = readlnOrNull()
        val name = if (nameInput.isNullOrBlank()) existing.name else nameInput

        print("班级 [${existing.className}]: ")
        val classInput = readlnOrNull()
        val className = if (classInput.isNullOrBlank()) existing.className else classInput

        print("性别 [${existing.gender}]: ")
        val genderInput = readlnOrNull()
        val gender = if (genderInput.isNullOrBlank()) existing.gender else genderInput

        print("出生日期 [${existing.birthDate}]: ")
        val dateInput = readlnOrNull()
        val birthDate = try {
            if (!dateInput.isNullOrBlank()) LocalDate.parse(dateInput) else existing.birthDate
        } catch (e: Exception) {
            println("日期格式错误，保持原值。")
            existing.birthDate
        }

        val updated = existing.copy(name = name, className = className, gender = gender, birthDate = birthDate)
        if (studentService.updateStudent(updated)) {
            println("修改成功！")
        } else {
            println("修改失败。")
        }
    }

    private fun deleteStudent() {
        println("\n[删除学生]")
        print("请输入要删除的学生学号: ")
        val studentId = readlnOrNull() ?: ""
        if (studentService.deleteStudent(studentId)) {
            println("删除成功！")
        } else {
            println("删除失败。")
        }
    }

    private fun scoreManagementMenu() {
        while (true) {
            println("\n--- 成绩管理 ---")
            println("1. 添加学生成绩")
            println("2. 查询学生成绩")
            println("3. 修改学生成绩")
            println("4. 删除学生成绩")
            println("5. 返回主菜单")
            print("请选择: ")

            when (readlnOrNull()?.trim()) {
                "1" -> addScore()
                "2" -> queryScore()
                "3" -> updateScore()
                "4" -> deleteScore()
                "5" -> return
                else -> println("输入无效，请重试。")
            }
        }
    }

    private fun addScore() {
        println("\n[添加成绩]")
        print("请输入学号: ")
        val studentId = readlnOrNull() ?: ""
        print("请输入科目: ")
        val subject = readlnOrNull() ?: ""
        print("请输入分数 (0-100): ")
        val scoreStr = readlnOrNull()
        val score = scoreStr?.toDoubleOrNull()
        if (score == null) {
            println("分数格式错误，请输入数字。")
            return
        }
        print("请输入学期 (如 2024-1 或 2024春): ")
        val semester = readlnOrNull() ?: ""

        // 先进行校验并显示详细错误信息
        val validationError = scoreService.getValidationError(subject, score, semester)
        if (validationError != null) {
            println("输入校验失败: $validationError")
            return
        }

        if (scoreService.addScore(studentId, subject, score, semester)) {
            println("成绩添加成功！")
        } else {
            println("成绩添加失败，请检查学号是否存在。")
        }
    }

    private fun queryScore() {
        println("\n[查询成绩]")
        print("请输入学号: ")
        val studentId = readlnOrNull() ?: ""
        val scores = scoreService.getScoresByStudentId(studentId)
        if (scores.isEmpty()) {
            println("未找到该学生的成绩记录。")
        } else {
            println("学号: $studentId 的成绩列表:")
            println("| ID | 科目 | 分数 | 学期 |")
            println("|----|------|------|------|")
            scores.forEach {
                println("| ${it.id} | ${it.subject} | ${it.score} | ${it.semester} |")
            }
        }
    }

    private fun updateScore() {
        println("\n[修改成绩]")
        print("请输入成绩记录ID (可通过查询获取): ")
        val idStr = readlnOrNull()
        val id = idStr?.toIntOrNull()
        if (id == null || id <= 0) {
            println("ID无效，请输入正整数。")
            return
        }
        
        print("请输入新分数 (0-100): ")
        val scoreStr = readlnOrNull()
        val score = scoreStr?.toDoubleOrNull()
        if (score == null) {
            println("分数格式无效，请输入数字。")
            return
        }
        if (score < 0 || score > 100) {
            println("分数必须在0到100之间。")
            return
        }

        if (scoreService.updateScore(id, score)) {
            println("成绩修改成功！")
        } else {
            println("成绩修改失败，请检查记录ID是否存在。")
        }
    }

    private fun deleteScore() {
        println("\n[删除成绩]")
        print("请输入成绩记录ID: ")
        val idStr = readlnOrNull()
        val id = idStr?.toIntOrNull()
        if (id == null) {
            println("ID无效。")
            return
        }

        if (scoreService.deleteScore(id)) {
            println("成绩删除成功！")
        } else {
            println("成绩删除失败。")
        }
    }

    private fun statisticsMenu() {
        while (true) {
            println("\n--- 统计分析 ---")
            println("1. 计算某学生平均分")
            println("2. 按科目计算平均分")
            println("3. 按班级计算平均分")
            println("4. 返回主菜单")
            print("请选择: ")

            when (readlnOrNull()?.trim()) {
                "1" -> {
                    print("请输入学号: ")
                    val sid = readlnOrNull() ?: ""
                    val avg = rankingService.calculateStudentAverage(sid)
                    println("学生 $sid 的平均分是: %.2f".format(avg))
                }
                "2" -> {
                    val avgs = rankingService.getSubjectAverages()
                    println("科目平均分排名:")
                    avgs.forEach { println("${it.subject}: %.2f".format(it.average)) }
                }
                "3" -> {
                    val avgs = rankingService.getClassAverages()
                    println("班级平均分排名:")
                    avgs.forEach { println("${it.className}: %.2f".format(it.average)) }
                }
                "4" -> return
                else -> println("无效选择")
            }
        }
    }

    private fun rankingMenu() {
        while (true) {
            println("\n--- 排名功能 ---")
            println("1. 按总分排名")
            println("2. 按科目排名")
            println("3. 按班级排名")
            println("4. 返回主菜单")
            print("请选择: ")

            when (readlnOrNull()?.trim()) {
                "1" -> {
                    val ranks = rankingService.rankStudentsByTotalScore()
                    println("学生总分排名:")
                    println("| 名次 | 学号 | 姓名 | 总分 |")
                    ranks.forEachIndexed { index, pair ->
                        println("| ${index + 1} | ${pair.first.studentId} | ${pair.first.name} | ${pair.second} |")
                    }
                }
                "2" -> rankBySubjectMenu()
                "3" -> rankByClassMenu()
                "4" -> return
                else -> println("无效选择")
            }
        }
    }

    private fun rankBySubjectMenu() {
        print("请输入科目名称: ")
        val subject = readlnOrNull() ?: ""
        if (subject.isBlank()) {
            println("科目名称不能为空。")
            return
        }

        println("\n请选择聚合方式（处理同一学生多学期记录）:")
        println("1. 最高分 - 取该学生该科目的最高分")
        println("2. 最新一次 - 取最近学期的成绩")
        println("3. 平均分 - 计算所有学期的平均分")
        print("请选择: ")

        val aggregation = when (readlnOrNull()?.trim()) {
            "1" -> AggregationType.MAX
            "2" -> AggregationType.LATEST
            "3" -> AggregationType.AVERAGE
            else -> {
                println("无效选择，默认使用最高分。")
                AggregationType.MAX
            }
        }

        val aggregationName = when (aggregation) {
            AggregationType.MAX -> "最高分"
            AggregationType.LATEST -> "最新一次"
            AggregationType.AVERAGE -> "平均分"
        }

        val ranks = rankingService.rankStudentsBySubject(subject, aggregation)
        if (ranks.isEmpty()) {
            println("未找到科目 [$subject] 的成绩记录。")
            return
        }

        println("\n科目 [$subject] 排名 (聚合方式: $aggregationName):")
        println("| 名次 | 学号 | 姓名 | 班级 | 分数 |")
        println("-".repeat(55))
        ranks.forEachIndexed { index, pair ->
            println("| ${index + 1} | ${pair.first.studentId} | ${pair.first.name} | ${pair.first.className} | ${"%.2f".format(pair.second)} |")
        }
    }

    private fun rankByClassMenu() {
        while (true) {
            println("\n--- 班级排名 ---")
            println("1. 班级内部排名（查看某班级学生排名）")
            println("2. 班级之间排名（比较各班级成绩）")
            println("3. 返回")
            print("请选择: ")

            when (readlnOrNull()?.trim()) {
                "1" -> {
                    val classNames = rankingService.getAllClassNames()
                    if (classNames.isEmpty()) {
                        println("暂无班级数据。")
                        continue
                    }
                    
                    println("\n可选班级: ${classNames.joinToString(", ")}")
                    print("请输入班级名称: ")
                    val className = readlnOrNull() ?: ""
                    if (className.isBlank()) {
                        println("班级名称不能为空。")
                        continue
                    }

                    val ranks = rankingService.rankStudentsInClass(className)
                    if (ranks.isEmpty()) {
                        println("未找到班级 [$className] 的学生或成绩记录。")
                        continue
                    }

                    println("\n班级 [$className] 内部排名:")
                    println("| 名次 | 学号 | 姓名 | 总分 |")
                    println("-".repeat(45))
                    ranks.forEachIndexed { index, pair ->
                        println("| ${index + 1} | ${pair.first.studentId} | ${pair.first.name} | ${"%.2f".format(pair.second)} |")
                    }
                }
                "2" -> {
                    val ranks = rankingService.rankClasses()
                    if (ranks.isEmpty()) {
                        println("暂无班级成绩数据。")
                        continue
                    }

                    println("\n班级之间排名（按平均分）:")
                    println("| 名次 | 班级 | 平均分 |")
                    println("-".repeat(35))
                    ranks.forEachIndexed { index, classAvg ->
                        println("| ${index + 1} | ${classAvg.className} | ${"%.2f".format(classAvg.average)} |")
                    }
                }
                "3" -> return
                else -> println("无效选择")
            }
        }
    }

    private fun printStudentsTable(students: List<Student>) {
        if (students.isEmpty()) {
            println("没有学生记录。")
            return
        }
        val format = "| %-10s | %-12s | %-10s | %-6s | %-12s |"
        println(String.format(format, "姓名", "学号", "班级", "性别", "出生日期"))
        println("-".repeat(60))
        students.forEach { s ->
            println(String.format(format, s.name, s.studentId, s.className, s.gender, s.birthDate ?: ""))
        }
    }
}
