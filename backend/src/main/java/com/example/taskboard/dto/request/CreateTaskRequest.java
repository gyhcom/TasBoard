package com.example.taskboard.dto.request;

import com.example.taskboard.domain.task.Priority;
import com.example.taskboard.domain.task.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 태스크 생성 요청 DTO
 */
@Data
public class CreateTaskRequest {
    
    @NotNull(message = "보드 ID는 필수입니다")
    private Long boardId;
    
    @NotNull(message = "컬럼 ID는 필수입니다")
    private Long columnId;
    
    @NotBlank(message = "제목은 필수입니다")
    @Size(max = 500, message = "제목은 500자를 초과할 수 없습니다")
    private String title;
    
    private String description;
    
    private Priority priority = Priority.MEDIUM;
    
    private Status status = Status.OPEN;
    
    private LocalDateTime dueDate;
    
    private String[] tags;
    
    private Long assigneeId;
}