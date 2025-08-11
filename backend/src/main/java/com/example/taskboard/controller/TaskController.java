package com.example.taskboard.controller;

import com.example.taskboard.domain.board.Board;
import com.example.taskboard.domain.board.BoardRepository;
import com.example.taskboard.domain.column.BoardColumn;
import com.example.taskboard.domain.column.BoardColumnRepository;
import com.example.taskboard.domain.task.Priority;
import com.example.taskboard.domain.task.Status;
import com.example.taskboard.domain.task.Task;
import com.example.taskboard.domain.task.TaskRepository;
import com.example.taskboard.domain.user.User;
import com.example.taskboard.domain.user.UserRepository;
import com.example.taskboard.dto.request.CreateTaskRequest;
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
 * 태스크 관리 컨트롤러
 * - React 학습을 위한 핵심 기능들 구현
 * - 검색, 필터링, 페이지네이션, 정렬 모두 지원
 */
@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Slf4j
public class TaskController {
    
    private final TaskRepository taskRepository;
    private final BoardRepository boardRepository;
    private final BoardColumnRepository columnRepository;
    private final UserRepository userRepository;
    
    @GetMapping
    public ResponseEntity<?> getTasks(
            @RequestParam Long boardId,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) Priority priority,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            HttpServletRequest request) {
        
        try {
            Long userId = (Long) request.getAttribute("userId");
            
            // 보드 권한 체크
            Board board = boardRepository.findById(boardId).orElse(null);
            if (board == null || !board.getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 보드에 접근할 권한이 없습니다"));
            }
            
            Sort.Direction sortDirection = direction.equals("desc") ? 
                Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sort));
            
            Page<Task> tasks = taskRepository.findTasksWithFilters(
                boardId, query, status, priority, pageable);
            
            Map<String, Object> response = new HashMap<>();
            response.put("tasks", tasks.getContent());
            response.put("totalElements", tasks.getTotalElements());
            response.put("totalPages", tasks.getTotalPages());
            response.put("currentPage", page);
            response.put("size", size);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Get tasks failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "태스크 목록 조회에 실패했습니다"));
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createTask(
            @Valid @RequestBody CreateTaskRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = (Long) httpRequest.getAttribute("userId");
            
            // 보드 및 컬럼 검증
            Board board = boardRepository.findById(request.getBoardId()).orElse(null);
            if (board == null || !board.getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 보드에 접근할 권한이 없습니다"));
            }
            
            BoardColumn column = columnRepository.findById(request.getColumnId()).orElse(null);
            if (column == null || !column.getBoard().getId().equals(request.getBoardId())) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "올바르지 않은 컬럼입니다"));
            }
            
            User assignee = null;
            if (request.getAssigneeId() != null) {
                assignee = userRepository.findById(request.getAssigneeId()).orElse(null);
            }
            
            Task task = Task.builder()
                .board(board)
                .column(column)
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .status(request.getStatus())
                .dueDate(request.getDueDate())
                .tags(request.getTags())
                .assignee(assignee)
                .build();
            
            task = taskRepository.save(task);
            
            return ResponseEntity.ok(task);
            
        } catch (Exception e) {
            log.error("Create task failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "태스크 생성에 실패했습니다"));
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getTask(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            
            Task task = taskRepository.findById(id).orElse(null);
            if (task == null) {
                return ResponseEntity.notFound().build();
            }
            
            if (!task.getBoard().getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 태스크에 접근할 권한이 없습니다"));
            }
            
            return ResponseEntity.ok(task);
            
        } catch (Exception e) {
            log.error("Get task failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "태스크 조회에 실패했습니다"));
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody CreateTaskRequest request,
            HttpServletRequest httpRequest) {
        
        try {
            Long userId = (Long) httpRequest.getAttribute("userId");
            
            Task task = taskRepository.findById(id).orElse(null);
            if (task == null) {
                return ResponseEntity.notFound().build();
            }
            
            if (!task.getBoard().getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 태스크를 수정할 권한이 없습니다"));
            }
            
            // 필요시 컬럼 변경
            if (!task.getColumn().getId().equals(request.getColumnId())) {
                BoardColumn newColumn = columnRepository.findById(request.getColumnId()).orElse(null);
                if (newColumn != null && newColumn.getBoard().getId().equals(task.getBoard().getId())) {
                    task.setColumn(newColumn);
                }
            }
            
            User assignee = null;
            if (request.getAssigneeId() != null) {
                assignee = userRepository.findById(request.getAssigneeId()).orElse(null);
            }
            
            task.setTitle(request.getTitle());
            task.setDescription(request.getDescription());
            task.setPriority(request.getPriority());
            task.setStatus(request.getStatus());
            task.setDueDate(request.getDueDate());
            task.setTags(request.getTags());
            task.setAssignee(assignee);
            
            task = taskRepository.save(task);
            
            return ResponseEntity.ok(task);
            
        } catch (Exception e) {
            log.error("Update task failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "태스크 수정에 실패했습니다"));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTask(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            
            Task task = taskRepository.findById(id).orElse(null);
            if (task == null) {
                return ResponseEntity.notFound().build();
            }
            
            if (!task.getBoard().getOwner().getId().equals(userId)) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "해당 태스크를 삭제할 권한이 없습니다"));
            }
            
            taskRepository.delete(task);
            
            return ResponseEntity.ok(Map.of("message", "태스크가 삭제되었습니다"));
            
        } catch (Exception e) {
            log.error("Delete task failed: {}", e.getMessage());
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "태스크 삭제에 실패했습니다"));
        }
    }
}