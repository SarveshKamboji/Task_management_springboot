//importing packages
package com.example.TaskManagementSys.controller;

import com.example.TaskManagementSys.dto.request.TaskPatchRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskRequestDTO;
import com.example.TaskManagementSys.dto.request.TaskUpdateRequestDTO;
import com.example.TaskManagementSys.dto.response.TaskResponseDTO;
import com.example.TaskManagementSys.model.TaskStatus;
import com.example.TaskManagementSys.service.TaskService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // 1. Create Task - POST
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(
            @Valid @RequestBody TaskRequestDTO request) {

        TaskResponseDTO created = taskService.createTask(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // 2. Get All Tasks - GET
    @GetMapping(params = {"!status", "!userId"})
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks() {

        return ResponseEntity.ok(taskService.getTasks(null, null));
    }

    // 3. Get Tasks By Status - GET
    @GetMapping(params = "status")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByStatus(
            @RequestParam TaskStatus status) {

        return ResponseEntity.ok(taskService.getTasks(status, null));
    }

    // 4. Get Tasks By User ID - GET
    @GetMapping(params = "userId")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByUser(
            @RequestParam Long userId) {

        return ResponseEntity.ok(taskService.getTasks(null, userId));
    }

    // 5. Get Tasks By User ID and Status - GET
    @GetMapping(params = {"userId", "status"})
    public ResponseEntity<List<TaskResponseDTO>> getTasksByUserAndStatus(
            @RequestParam Long userId,
            @RequestParam TaskStatus status) {

        return ResponseEntity.ok(taskService.getTasks(status, userId));
    }

    // 6. Get Task By ID - GET
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(
            @PathVariable Long id) {

        return ResponseEntity.ok(taskService.getTaskById(id));
    }

    // 7. Update Task - PUT
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskUpdateRequestDTO request) {

        return ResponseEntity.ok(taskService.updateTask(id, request));
    }

    // 8. Partially Update Task - PATCH
    @PatchMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> patchTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskPatchRequestDTO request) {

        return ResponseEntity.ok(taskService.patchTask(id, request));
    }

    // 9. Delete Task - DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id) {

        taskService.deleteTask(id);

        return ResponseEntity.noContent().build();
    }
}
