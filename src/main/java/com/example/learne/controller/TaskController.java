package com.example.learne.controller;

import com.example.learne.dto.TaskRequest;
import com.example.learne.dto.TaskResponse;
import com.example.learne.entity.TaskStatus;
import com.example.learne.service.TaskService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }


    // =========================
    // TẠO TASK
    // =========================

    @PostMapping
    public TaskResponse createTask(

            @RequestBody TaskRequest request,

            Authentication authentication

    ) {

        String username =
                authentication.getName();


        return taskService.createTask(

                request,

                username

        );
    }


    // =========================
    // LẤY DANH SÁCH TASK
    // =========================
    //
    // Có thể:
    // - Lọc theo status
    // - Tìm kiếm keyword
    // - Lọc theo ngày hết hạn
    // - Lọc theo ngày tạo
    // - Phân trang
    //

    @GetMapping
    public List<TaskResponse> getAllTasks(

            @RequestParam(required = false)
            TaskStatus status,


            @RequestParam(required = false)
            String keyword,


            @RequestParam(required = false)
            LocalDate dueDate,


            @RequestParam(required = false)
            LocalDate createdDate,


            @RequestParam(defaultValue = "0")
            int page,


            @RequestParam(defaultValue = "5")
            int size

    ) {


        return taskService.getAllTasks(

                status,

                keyword,

                dueDate,

                createdDate,

                page,

                size

        );
    }


    // =========================
    // CẬP NHẬT TASK
    // =========================

    @PutMapping("/{id}")
    public TaskResponse updateTask(

            @PathVariable Long id,


            @RequestBody TaskRequest request,


            Authentication authentication

    ) {


        String username =
                authentication.getName();


        return taskService.updateTask(

                id,

                request,

                username

        );
    }


    // =========================
    // XÓA TASK
    // =========================

    @DeleteMapping("/{id}")
    public void deleteTask(

            @PathVariable Long id,


            Authentication authentication

    ) {


        taskService.deleteTask(

                id,

                authentication.getName()

        );
    }


    // =========================
    // BẮT ĐẦU LÀM TASK
    // =========================

    @PatchMapping("/{id}/start")
    public TaskResponse startTask(

            @PathVariable Long id,


            Authentication authentication

    ) {


        return taskService.startTask(

                id,

                authentication.getName()

        );
    }


    // =========================
    // HOÀN THÀNH TASK
    // =========================

    @PatchMapping("/{id}/complete")
    public TaskResponse completeTask(

            @PathVariable Long id,


            Authentication authentication

    ) {


        return taskService.completeTask(

                id,

                authentication.getName()

        );
    }
}