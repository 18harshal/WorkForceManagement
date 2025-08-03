package com.workforce.workforcemanagment.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class Comment {

    private  Long taskId;
    private  String Author;
    private  String text;
    private LocalDateTime dateTime;

    public LocalDateTime getTimestamp() {
        return getTimestamp();
    }
}
