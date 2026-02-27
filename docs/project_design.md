# 项目设计文档 (Project Design)

## 1. 系统架构 (System Architecture)

```mermaid
flowchart TD
    subgraph UI_Layer [Presentation Layer]
        ConsoleUI[ConsoleUI.kt]
        Main[Main.kt]
    end

    subgraph Service_Layer [Service Layer]
        StudentService[StudentService.kt]
        ScoreService[ScoreService.kt]
        RankingService[RankingService.kt]
    end

    subgraph DAO_Layer [Data Access Layer]
        StudentDao[StudentDao.kt]
        ScoreDao[ScoreDao.kt]
        DBConn[DatabaseConnection.kt]
    end

    subgraph Database [Database]
        MySQL[(MySQL DB)]
    end

    Main --> ConsoleUI
    ConsoleUI --> StudentService
    ConsoleUI --> ScoreService
    ConsoleUI --> RankingService
    
    StudentService --> StudentDao
    ScoreService --> ScoreDao
    RankingService --> StudentDao
    RankingService --> ScoreDao
    
    StudentDao --> DBConn
    ScoreDao --> DBConn
    DBConn --> MySQL
```

## 2. 数据库设计 (ER Diagram)

```mermaid
erDiagram
    STUDENTS ||--o{ SCORES : has
    STUDENTS {
        int id PK
        string name
        string student_id UK
        string class_name
        string gender
        date birth_date
    }
    SCORES {
        int id PK
        int student_id FK
        string subject
        double score
        string semester
    }
```

## 3. 接口清单 (API List)

虽然本项目为控制台应用，但逻辑层封装了如下 Service 接口：

### StudentService
- `addStudent(student: Student): Boolean`
- `getAllStudents(): List<Student>`
- `getStudentByStudentId(studentId: String): Student?`
- `updateStudent(student: Student): Boolean`
- `deleteStudent(studentId: String): Boolean`

### ScoreService
- `addScore(studentId: String, subject: String, scoreValue: Double, semester: String): Boolean`
- `getScoresByStudentId(studentId: String): List<Score>`
- `updateScore(scoreId: Int, newScore: Double): Boolean`
- `deleteScore(scoreId: Int): Boolean`

### RankingService
- `calculateStudentAverage(studentId: String): Double`
- `getSubjectAverages(): List<SubjectAverage>`
- `getClassAverages(): List<ClassAverage>`
- `rankStudentsByTotalScore(): List<Pair<Student, Double>>`
- `rankStudentsBySubject(subject: String): List<Pair<Student, Double>>`

## 4. UI/UX 规范
- **交互模式**: 命令行菜单交互
- **输入验证**: 防止空输入、类型转换错误
- **输出格式**: 使用 ASCII 表格对齐显示数据
- **反馈机制**: 操作成功或失败均有明确文字提示
