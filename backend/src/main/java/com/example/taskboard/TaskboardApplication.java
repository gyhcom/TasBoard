package com.example.taskboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * TaskBoard 애플리케이션 메인 클래스
 * - React 학습용 Kanban 보드 서비스
 * - JWT 기반 인증, Spring Security 적용
 * - PostgreSQL + JPA + Flyway 마이그레이션
 */
@SpringBootApplication
public class TaskboardApplication {
    public static void main(String[] args) {
        SpringApplication.run(TaskboardApplication.class, args);
    }
}