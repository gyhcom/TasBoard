package com.example.taskboard.domain.task;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 태스크 리포지토리
 * - 복잡한 검색 조건 지원 (제목, 태그, 상태, 우선순위)
 * - 페이지네이션 및 정렬 기능
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    Page<Task> findByBoardId(Long boardId, Pageable pageable);
    
    Page<Task> findByColumnId(Long columnId, Pageable pageable);
    
    /**
     * 태스크 통합 검색
     * - 제목 검색 (대소문자 무시)
     * - 태그 배열 검색 (PostgreSQL ANY 연산자)
     * - 상태 및 우선순위 필터링
     */
    @Query("""
        SELECT t FROM Task t 
        WHERE t.board.id = :boardId
        AND (:query IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%')))
        AND (:status IS NULL OR t.status = :status)
        AND (:priority IS NULL OR t.priority = :priority)
        """)
    Page<Task> findTasksWithFilters(
        @Param("boardId") Long boardId,
        @Param("query") String query,
        @Param("status") Status status,
        @Param("priority") Priority priority,
        Pageable pageable
    );
    
    /**
     * 태그 검색을 위한 네이티브 쿼리
     * PostgreSQL 배열 연산자 활용
     */
    @Query(value = """
        SELECT * FROM tasks t 
        WHERE t.board_id = :boardId
        AND (:tag IS NULL OR :tag = ANY(t.tags))
        """, nativeQuery = true)
    Page<Task> findTasksByTag(
        @Param("boardId") Long boardId,
        @Param("tag") String tag,
        Pageable pageable
    );
    
    void deleteByBoardId(Long boardId);
    
    void deleteByColumnId(Long columnId);
}