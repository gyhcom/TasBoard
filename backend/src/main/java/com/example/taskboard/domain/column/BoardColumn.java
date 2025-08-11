package com.example.taskboard.domain.column;

import com.example.taskboard.domain.board.Board;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;

/**
 * 보드 컬럼 엔티티
 * - Kanban 보드의 컬럼 (예: To Do, In Progress, Done)
 * - 보드와 N:1 관계, 순서 인덱스 관리
 */
@Entity
@Table(name = "board_columns")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BoardColumn {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id", nullable = false)
    private Board board;
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "order_index", nullable = false)
    private Integer orderIndex = 0;
    
    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}