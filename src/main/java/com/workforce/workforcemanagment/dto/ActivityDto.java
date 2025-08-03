package com.workforce.workforcemanagment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ActivityDto {

    private  String description;
    private LocalDateTime dateTime;

}
