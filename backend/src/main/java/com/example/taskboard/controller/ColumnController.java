package com.example.taskboard.controller;

import com.example.taskboard.domain.board.Board;
import com.example.taskboard.domain.board.BoardRepository;
import com.example.taskboard.domain.column.BoardColumn;
import com.example.taskboard.domain.column.BoardColumnRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 보드 컬럼 관리 컨트롤러
 */
@RestController
@RequestMapping("/api/columns")
@RequiredArgsConstructor
@Slf4j
public class ColumnController {
    
    private final BoardColumnRepository columnRepository;
    private final BoardRepository boardRepository;
    
    @Data
    static class CreateColumnRequest {
        @NotNull(message = "보드 ID는 필수입니다")
        private Long boardId;
        
        @NotBlank(message = "컬럼 이름은 필수입니다")
        private String name;
        
        private Integer orderIndex = 0;
    }
    
    @GetMapping
    public ResponseEntity<?> getColumns(
            @RequestParam Long boardId,
            HttpServletRequest request) {
        
        try {
            Long userId = (Long) request.getAttribute("userId");
            
            Board board = boardRepository.findById(boardId).orElse(null);
            if (board == null || !board.getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 보드에 접근할 권한이 없습니다"));
            }
            
            List<BoardColumn> columns = columnRepository.findByBoardIdOrderByOrderIndexAsc(boardId);
            
            return ResponseEntity.ok(columns);
            
        } catch (Exception e) {
            log.error("Get columns failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "컬럼 목록 조회에 실패했습니다"));
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createColumn(
            @Valid @RequestBody CreateColumnRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = (Long) httpRequest.getAttribute("userId");
            
            Board board = boardRepository.findById(request.getBoardId()).orElse(null);
            if (board == null || !board.getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 보드에 접근할 권한이 없습니다"));
            }
            
            BoardColumn column = BoardColumn.builder()
                .board(board)
                .name(request.getName())
                .orderIndex(request.getOrderIndex())
                .build();
            
            column = columnRepository.save(column);
            
            return ResponseEntity.ok(column);
            
        } catch (Exception e) {
            log.error("Create column failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "컬럼 생성에 실패했습니다"));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateColumn(
            @PathVariable Long id,
            @Valid @RequestBody CreateColumnRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = (Long) httpRequest.getAttribute("userId");
            
            BoardColumn column = columnRepository.findById(id).orElse(null);
            if (column == null) {
                return ResponseEntity.notFound().build();
            }
            
            if (!column.getBoard().getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 컬럼을 수정할 권한이 없습니다"));
            }
            
            column.setName(request.getName());
            column.setOrderIndex(request.getOrderIndex());
            column = columnRepository.save(column);
            
            return ResponseEntity.ok(column);
            
        } catch (Exception e) {
            log.error("Update column failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "컬럼 수정에 실패했습니다"));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteColumn(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            
            BoardColumn column = columnRepository.findById(id).orElse(null);
            if (column == null) {
                return ResponseEntity.notFound().build();
            }
            
            if (!column.getBoard().getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 컬럼을 삭제할 권한이 없습니다"));
            }
            
            columnRepository.delete(column);
            
            return ResponseEntity.ok(Map.of("message", "컬럼이 삭제되었습니다"));
            
        } catch (Exception e) {
            log.error("Delete column failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "컬럼 삭제에 실패했습니다"));
        }
    }
}