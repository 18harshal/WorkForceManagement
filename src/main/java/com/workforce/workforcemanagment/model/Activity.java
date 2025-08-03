package com.workforce.workforcemanagment.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class Activity {

    private Long taskId;
    private String description;
    private LocalDateTime dateTime;


}
