# Kotlin 学生成绩管理系统

一个基于 Kotlin 和 MySQL 的控制台学生成绩管理系统，实现了学生信息管理、成绩录入、统计分析及排名功能。

## 功能特性
- **学生管理**: 增删改查学生基本信息。
- **成绩管理**: 录入、修改、查询成绩。
- **统计分析**: 计算个人平均分、科目平均分、班级平均分。
- **排名系统**: 支持按总分或单科成绩进行排名。

## 环境要求
- JDK 17+
- Kotlin 1.9+
- MySQL 8.0+
- Gradle (自带 Wrapper 或本地安装)

## 快速开始

### 1. 数据库配置
首先确保 MySQL 服务已启动。使用 `docs/schema.sql` 初始化数据库。

```bash
mysql -u root -p < docs/schema.sql
```

**注意**: 默认数据库配置在 `src/main/kotlin/com/exam/management/dao/DatabaseConnection.kt` 中。
系统支持通过环境变量配置数据库连接信息（见下文 Docker 运行部分），如果本地运行且未设置环境变量，将使用默认值。

### 2. 构建项目
在项目根目录下运行 Gradle 构建：

```bash
./gradlew build
```

### 3. 运行程序
使用 Gradle 运行 Application：

```bash
./gradlew run --console=plain
```

或者在 IntelliJ IDEA 中直接运行 `src/main/kotlin/com/exam/management/Main.kt`。

## Docker 运行

本项目支持使用 Docker Compose 一键启动完整的开发环境（包含应用和 MySQL 数据库）。

### 1. 启动服务
```bash
docker-compose up -d
```
这将启动 MySQL 数据库（端口映射 3307，避免与本地 MySQL 冲突）并自动构建应用镜像。数据库初始化脚本 `docs/schema.sql` 会自动执行。

### 2. 运行应用
由于这是一个控制台交互式应用，需要通过以下命令连接到正在运行的应用容器：

```bash
docker attach student-score-management
```
注意：如果容器重启过，可以直接使用 `docker start -ai student-score-management` 启动并进入。

或者，如果只想单独运行应用连接到已有的数据库：

```bash
docker build -t student-score-management .
docker run -it --rm \
  -e DB_HOST=host.docker.internal \
  -e DB_PASSWORD=your_password \
  student-score-management
```

## 项目结构
```
src/main/kotlin/com/exam/management/
├── dao/          # 数据访问层 (JDBC)
├── model/        # 数据模型 (Data Classes)
├── service/      # 业务逻辑层
├── ui/           # 控制台交互层
└── Main.kt       # 程序入口
```
