package com.workforce.workforcemanagment.dto;

import jakarta.annotation.Priority;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTaskRequest {
    private String title;
    private Long assignedStaffId;
    private LocalDate startDate;
    private LocalDate dueDate;
    private Priority priority;

}
