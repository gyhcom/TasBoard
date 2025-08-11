package com.example.taskboard.domain.board;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 보드 리포지토리
 * - 페이지네이션과 검색 기능 지원
 */
@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {
    
    Page<Board> findByOwnerId(Long ownerId, Pageable pageable);
    
    @Query("SELECT b FROM Board b WHERE b.owner.id = :ownerId AND " +
           "(:search IS NULL OR LOWER(b.name) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Board> findByOwnerIdAndNameContainingIgnoreCase(
        @Param("ownerId") Long ownerId,
        @Param("search") String search,
        Pageable pageable
    );
}