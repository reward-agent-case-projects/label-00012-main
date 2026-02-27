# 构建阶段：使用 Gradle 编译
FROM eclipse-temurin:17-jdk AS builder

WORKDIR /app

# 复制 Gradle 配置和源码
COPY gradle ./gradle
COPY src ./src
COPY build.gradle.kts settings.gradle.kts gradle.properties ./
COPY gradlew ./
COPY gradlew.bat ./

# 赋予执行权限并构建（installDist 生成可执行分发）
RUN chmod +x gradlew && ./gradlew installDist --no-daemon

# 运行阶段：仅包含 JRE 和构建产物
FROM eclipse-temurin:17-jre

WORKDIR /app

# 从构建阶段复制安装目录
COPY --from=builder /app/build/install/student-score-management ./

# 应用需交互式终端（docker-compose 中 stdin_open + tty）
ENTRYPOINT ["./bin/student-score-management"]
