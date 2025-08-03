package com.workforce.workforcemanagment.controller;

import com.workforce.workforcemanagment.dto.ChangePriorityRequest;
import com.workforce.workforcemanagment.dto.CreateTaskRequest;
import com.workforce.workforcemanagment.dto.TaskDto;
import com.workforce.workforcemanagment.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/Task")
@RequiredArgsConstructor
public class TaskController {

    private  final TaskService taskService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskDto CreateTask(@ResponseBody CreateTaskRequest request){
         return  taskService. createTask(request);

    }

    // Get tasks by staff and date range (smart daily task view)
    @GetMapping("/staff/{staffId}")
    public List<TaskDto> getTasksForStaffAndDateRange(
            @PathVariable Long staffId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return taskService.getTasksByStaffAndDateRange(staffId, startDate, endDate);
    }

    // Get task details including activity history and comments
    @GetMapping("/{id}")
    public TaskDto getTask(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    // Reassign task to a different staff (Fix Bug 1: old task cancelled, new task created)
    @PostMapping("/{id}/assign/{staffId}")
    public TaskDto assignTaskByRef(@PathVariable Long id, @PathVariable Long staffId) {
        return taskService.assignTaskByRef(id, staffId);
    }

    // Change task priority
    @PatchMapping("/{id}/priority")
    public TaskDto changeTaskPriority(@PathVariable Long id, @RequestBody ChangePriorityRequest request) {
        return taskService.changeTaskPriority(id, request.getPriority());
    }

    // Get tasks by priority
    @GetMapping("/priority/{priority}")
    public List<TaskDto> getTasksByPriority(@PathVariable Priority priority) {
        return taskService.getTasksByPriority(priority);
    }

    // Add comment to a task
    @PostMapping("/{id}/comments")
    public CommentDto addComment(@PathVariable Long id, @RequestBody AddCommentRequest request) {
        return taskService.addComment(id, request);
    }

}
