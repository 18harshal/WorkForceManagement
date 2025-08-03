package com.workforce.workforcemanagment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class CommentDto {

    private String author;
    private String text;
    private LocalDateTime dateTime;
}
