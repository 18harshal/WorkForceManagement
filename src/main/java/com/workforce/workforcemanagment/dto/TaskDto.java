package com.workforce.workforcemanagment.dto;

import com.workforce.workforcemanagment.model.Priority;
import com.workforce.workforcemanagment.model.Status;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskDto {

    private Long id;
    private String title;
    private Status status;
    private LocalDate  startDate;
    private LocalDate dueDate;
    private  Long AssignedStaffId;
    private String AssignedStaffName;
    private Priority priority;
    private List<ActivityDto> activityHistory;
    private List<CommentDto> comments;

    public String getAssignedStaffName() {
        return AssignedStaffName;
    }

    public void setAssignedStaffName(String assignedStaffName) {
        AssignedStaffName = assignedStaffName;
    }

    public Long getAssignedStaffId() {
        return AssignedStaffId;
    }

    public void setAssignedStaffId(Long assignedStaffId) {
        AssignedStaffId = assignedStaffId;
    }


}
