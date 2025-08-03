package com.workforce.workforcemanagment.model;


import ch.qos.logback.core.status.Status;
import jakarta.annotation.Priority;
import jdk.jshell.Snippet;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskModel {

    private  long id;
    private String title;
    private Status status;
    private LocalDate startDate;
    private LocalDate dueDate;
    private StaffModel assignedStaff;
    private Priority priority;
}
