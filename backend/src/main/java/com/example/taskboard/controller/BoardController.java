package com.example.taskboard.controller;

import com.example.taskboard.domain.board.Board;
import com.example.taskboard.domain.board.BoardRepository;
import com.example.taskboard.domain.user.User;
import com.example.taskboard.domain.user.UserRepository;
import com.example.taskboard.dto.request.CreateBoardRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 보드 관리 컨트롤러
 * - CRUD 기본 기능과 검색, 페이지네이션 지원
 */
@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
@Slf4j
public class BoardController {
    
    private final BoardRepository boardRepository;
    private final UserRepository userRepository;
    
    @GetMapping
    public ResponseEntity<?> getBoards(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            HttpServletRequest request) {
        
        try {
            Long userId = (Long) request.getAttribute("userId");
            
            Sort.Direction sortDirection = direction.equals("desc") ? 
                Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
            
            Page<Board> boards = search.isEmpty() ? 
                boardRepository.findByOwnerId(userId, pageable) :
                boardRepository.findByOwnerIdAndNameContainingIgnoreCase(userId, search, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("boards", boards.getContent());
            response.put("totalElements", boards.getTotalElements());
            response.put("totalPages", boards.getTotalPages());
            response.put("currentPage", page);
            response.put("size", size);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Get boards failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "보드 목록 조회에 실패했습니다"));
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createBoard(
            @Valid @RequestBody CreateBoardRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = (Long) httpRequest.getAttribute("userId");
            
            User owner = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다"));
            
            Board board = Board.builder()
                .name(request.getName())
                .owner(owner)
                .build();
            
            board = boardRepository.save(board);
            
            return ResponseEntity.ok(board);
            
        } catch (Exception e) {
            log.error("Create board failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "보드 생성에 실패했습니다"));
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getBoard(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            
            Board board = boardRepository.findById(id)
                .orElse(null);
            
            if (board == null) {
                return ResponseEntity.notFound().build();
            }
            
            if (!board.getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 보드에 접근할 권한이 없습니다"));
            }
            
            return ResponseEntity.ok(board);
            
        } catch (Exception e) {
            log.error("Get board failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "보드 조회에 실패했습니다"));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBoard(
            @PathVariable Long id,
            @Valid @RequestBody CreateBoardRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = (Long) httpRequest.getAttribute("userId");
            
            Board board = boardRepository.findById(id)
                .orElse(null);
            
            if (board == null) {
                return ResponseEntity.notFound().build();
            }
            
            if (!board.getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 보드를 수정할 권한이 없습니다"));
            }
            
            board.setName(request.getName());
            board = boardRepository.save(board);
            
            return ResponseEntity.ok(board);
            
        } catch (Exception e) {
            log.error("Update board failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "보드 수정에 실패했습니다"));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBoard(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            
            Board board = boardRepository.findById(id)
                .orElse(null);
            
            if (board == null) {
                return ResponseEntity.notFound().build();
            }
            
            if (!board.getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 보드를 삭제할 권한이 없습니다"));
            }
            
            boardRepository.delete(board);
            
            return ResponseEntity.ok(Map.of("message", "보드가 삭제되었습니다"));
            
        } catch (Exception e) {
            log.error("Delete board failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "보드 삭제에 실패했습니다"));
        }
    }
}