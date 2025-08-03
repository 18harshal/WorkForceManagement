package com.workforce.workforcemanagment.mapper;

import com.workforce.workforcemanagment.dto.TaskDto;
import org.springframework.scheduling.config.Task;
import org.springframework.web.bind.annotation.Mapping;

@Mapper( componentModel = "spring")
public class TaskMapper {

@Mapping(source = "assignedStaff.id", target= "assignedStaffId")
    TaskDto taskDto(Task task);


}
