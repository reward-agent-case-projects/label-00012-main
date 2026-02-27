package com.exam.management.dao

import org.slf4j.LoggerFactory
import java.sql.Connection
import java.sql.DriverManager

object DatabaseConnection {
    private val logger = LoggerFactory.getLogger(DatabaseConnection::class.java)
    
    private val DB_HOST = System.getenv("DB_HOST") ?: "localhost"
    private val DB_PORT = System.getenv("DB_PORT") ?: "3306"
    private val DB_NAME = System.getenv("DB_NAME") ?: "student_management"
    private val USER = System.getenv("DB_USER") ?: "root"
    private val PASSWORD = System.getenv("DB_PASSWORD") ?: "zhu123456"

    private val URL = "jdbc:mysql://$DB_HOST:$DB_PORT/$DB_NAME?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"

    init {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver")
            logger.info("MySQL JDBC 驱动加载成功")
        } catch (e: ClassNotFoundException) {
            logger.error("MySQL JDBC 驱动加载失败: {}", e.message, e)
        }
    }

    fun getConnection(): Connection {
        logger.debug("正在获取数据库连接: host={}, port={}, database={}", DB_HOST, DB_PORT, DB_NAME)
        return DriverManager.getConnection(URL, USER, PASSWORD)
    }
}
