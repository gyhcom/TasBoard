package com.example.taskboard.domain.column;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 보드 컬럼 리포지토리
 * - 보드별 컬럼 조회, 순서 정렬 지원
 */
@Repository
public interface BoardColumnRepository extends JpaRepository<BoardColumn, Long> {
    
    List<BoardColumn> findByBoardIdOrderByOrderIndexAsc(Long boardId);
    
    void deleteByBoardId(Long boardId);
}