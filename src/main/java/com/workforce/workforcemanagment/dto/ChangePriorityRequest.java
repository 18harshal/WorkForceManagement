package com.workforce.workforcemanagment.dto;

import jakarta.annotation.Priority;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
public class ChangePriorityRequest {
    private Priority priority;

}
