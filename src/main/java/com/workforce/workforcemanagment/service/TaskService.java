package com.workforce.workforcemanagment.service;

import com.workforce.workforcemanagment.dto.AddCommentRequest;
import com.workforce.workforcemanagment.dto.CommentDto;
import com.workforce.workforcemanagment.dto.CreateTaskRequest;
import com.workforce.workforcemanagment.dto.TaskDto;
import com.workforce.workforcemanagment.mapper.TaskMapper;
import com.workforce.workforcemanagment.model.*;
import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.config.Task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class TaskService {

    private  final TaskMapper Mapper;

    public TaskService(TaskMapper mapper) {
        Mapper = mapper;
    }
    private final Map<Long, TaskModel> tasks = new HashMap<>();
    private final Map<Long, StaffModel> staffMembers = new HashMap<>();
    private final Map<Long, List<Activity>> activities = new HashMap<>();
    private final Map<Long, List<Comment>> comments = new HashMap<>();
    private final AtomicLong taskIdCounter = new AtomicLong(1);
    private final AtomicLong staffIdCounter = new AtomicLong(1);

@PostConstruct
    public void setUpDummyData(){

    StaffModel staffModel =  new StaffModel(staffIdCounter.getAndIncrement()," Harshal");
    StaffModel staffModel2 =  new StaffModel(staffIdCounter.getAndIncrement()," yogesh");

    staffMembers.put(staffModel.getId(),staffModel);
    staffMembers.put(staffModel.getId(),staffModel2);

    //ADD SOME TAKKS
    Task t1 = new Task(taskIdCounter.getAndIncrement(), "Call client A", Status.ACTIVE, LocalDate.now(),
            LocalDate.now().plusDays(3), s1, Priority.MEDIUM);
    Task t2 = new Task(taskIdCounter.getAndIncrement(), "Deliver package B", Status.ACTIVE, LocalDate.now().minusDays(1), LocalDate.now().plusDays(1), s2, Priority.HIGH);
    tasks.put(t1.getId(), t1);
    tasks.put(t2.getId(), t2);

    logActivity(t1.getId(), "Task created and assigned to " + s1.getName());
    logActivity(t2.getId(), "Task created and assigned to " + s2.getName());
}

    public TaskDto createTask(CreateTaskRequest request) {
        StaffModel staffModel = staffMembers.get(request.getAssignedStaffId());
        if (staff == null) throw new RuntimeException("Staff not found with id: " + request.getAssignedStaffId());

        Long id = taskIdCounter.getAndIncrement();
        Task task = new Task(
                id,
                request.getTitle(),
                Status.ACTIVE,
                request.getStartDate(),
                request.getDueDate(),
                staffModel,
                request.getPriority() == null ? Priority.MEDIUM : request.getPriority()
        );
        tasks.put(id, new TaskModel());
        logActivity(id, "Task created and assigned to " + staffModel.getName());
        return toDtoWithHistory(task);
    }

    public List<TaskDto> getTasksByStaffAndDateRange(Long staffId, LocalDate startDate, LocalDate endDate) {
        StaffModel staff = staffMembers.get(staffId);
        if (staff == null) throw new RuntimeException("Staff not found with id: " + staffId);

        return tasks.values().stream()
                .filter(task -> {
                    if (!task.getAssignedStaff().getId().equals(staffId)) return false;
                    if (task.getStatus() == Status.CANCELLED) return false;

                    boolean startedInRange = !task.getStartDate().isBefore(startDate)
                            && !task.getStartDate().isAfter(endDate);

                    boolean startedBeforeRangeOpen = task.getStartDate().isBefore(startDate)
                            && task.getStatus() == Status.ACTIVE;

                    return startedInRange || startedBeforeRangeOpen;
                })
                .map(this::toDtoWithHistory)
                .collect(Collectors.toList());
    }

    public TaskDto getTaskById(Long taskId) {
        TaskModel task = tasks.get(taskId);
        if (task == null) throw new RuntimeException("Task not found with id " + taskId);
        if (task.getStatus() == Status.CANCELLED) throw new RuntimeException("Task is cancelled");

        return toDtoWithHistory(task);
    }

    public TaskDto assignTaskByRef(Long taskId, Long newStaffId) {
        TaskModel taskModel = tasks.get(taskId);
        if (task == null) throw new RuntimeException("Task not found with id " + taskId);

        StaffModel newStaff = staffMembers.get(newStaffId);
        if (newStaff == null) throw new RuntimeException("Staff not found with id " + newStaffId);

        StaffModel oldStaff = taskModel.getAssignedStaff();

        // Fix Bug 1: Cancel old task (this task) for old staff by marking CANCELLED
        // But, since task is reassigned, we create a new task for the new staff and mark old task CANCELLED
        taskModel.setStatus(Status.CANCELLED);
        logActivity(taskModel.getId(), "Task cancelled due to reassignment from " + oldStaff.getName());

        // Create new task assigned to new staff
        TaskModel newTask = new Task(taskIdCounter.getAndIncrement(), task.getTitle(), Status.ACTIVE, task.getStartDate(), task.getDueDate(), newStaff, task.getPriority());
        tasks.put(newTask.getId(), newTask);
        logActivity(newTask.getId(), "Task created by reassignment to " + newStaff.getName());

        return toDtoWithHistory(newTask);
    }

    public TaskDto changeTaskPriority(Long taskId, Priority priority) {
        TaskModel taskModel = tasks.get(taskId);
        if (taskModel == null) throw new RuntimeException("Task not found with id " + taskId);

        Priority oldPriority = taskModel.getPriority();
        taskModel.setPriority(priority);
        logActivity(taskId, "Priority changed from " + oldPriority + " to " + priority);

        return toDtoWithHistory(task);
    }

    public List<TaskDto> getTasksByPriority(Priority priority) {
        return tasks.values().stream()
                .filter(taskModel -> taskModel.getPriority() == priority && taskModel.getStatus() != Status.CANCELLED)
                .map(this::toDtoWithHistory)
                .collect(Collectors.toList());
    }

   //Add comment to a task.

    public CommentDto addComment(Long taskId, AddCommentRequest request) {
        TaskModel task = tasks.get(taskId);
        if (task == null) throw new RuntimeException("Task not found with id " + taskId);

        Comment newComment = new Comment(taskId, request.getAuthor(), request.getText(), LocalDateTime.now());
        comments.computeIfAbsent(taskId, k -> new ArrayList<>()).add(newComment);
        logActivity(taskId, "Comment added by " + request.getAuthor());

        return new CommentDto(newComment.getAuthor(), newComment.getText(), newComment.getTimestamp());
    }

    // Helpers

    private TaskDto toDtoWithHistory(Task task) {
        List<Activity> activityList = activities.getOrDefault(task.getId(), new ArrayList<>());
        List<Comment> commentList = comments.getOrDefault(task.getId(), new ArrayList<>());
        return mapper.toTaskDto(task, activityList, commentList);
    }

    private void logActivity(Long taskId, String description) {
        Activity act = new Activity(taskId, description, LocalDateTime.now());
        activities.computeIfAbsent(taskId, k -> new ArrayList<>()).add(act);
    }

}
