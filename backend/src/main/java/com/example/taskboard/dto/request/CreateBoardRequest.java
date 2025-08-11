package com.example.taskboard.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 보드 생성 요청 DTO
 */
@Data
public class CreateBoardRequest {
    
    @NotBlank(message = "보드 이름은 필수입니다")
    @Size(max = 255, message = "보드 이름은 255자를 초과할 수 없습니다")
    private String name;
}