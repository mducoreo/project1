package com.example.learne.service;

import com.example.learne.dto.TaskRequest;
import com.example.learne.dto.TaskResponse;
import com.example.learne.entity.Task;
import com.example.learne.entity.TaskStatus;
import com.example.learne.entity.User;
import com.example.learne.repository.TaskRepository;
import com.example.learne.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository
    ) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // Tạo Task
    public TaskResponse createTask(
            TaskRequest request,
            String username
    ) {
        User user = userRepository
                .findByUsername(username)
                .orElseThrow();

        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());

        task.setStatus(TaskStatus.TODO);
        task.setCreatedAt(LocalDateTime.now());

        task.setUser(user);

        Task savedTask =
                taskRepository.save(task);

        return convertToResponse(savedTask);
    }


    // Lấy danh sách Task
    // Có lọc + phân trang
    public List<TaskResponse> getAllTasks(

            TaskStatus status,

            String keyword,

            LocalDate dueDate,

            LocalDate createdDate,

            int page,

            int size

    ) {

        // Lấy tất cả Task
        List<Task> tasks =
                taskRepository.findAll();


        // Lọc theo status
        if (status != null) {

            tasks = tasks
                    .stream()
                    .filter(task ->
                            task.getStatus() == status
                    )
                    .toList();
        }


        // Tìm kiếm theo keyword
        if (keyword != null
                && !keyword.isBlank()) {

            String searchKeyword =
                    keyword.toLowerCase();

            tasks = tasks
                    .stream()
                    .filter(task ->

                            task.getTitle()
                                    .toLowerCase()
                                    .contains(searchKeyword)

                                    ||

                                    task.getDescription()
                                            .toLowerCase()
                                            .contains(searchKeyword)

                    )
                    .toList();
        }


        // Lọc theo ngày hết hạn
        if (dueDate != null) {

            tasks = tasks
                    .stream()
                    .filter(task ->

                            task.getDueDate() != null
                                    && task.getDueDate()
                                    .equals(dueDate)

                    )
                    .toList();
        }


        // Lọc theo ngày tạo
        if (createdDate != null) {

            tasks = tasks
                    .stream()
                    .filter(task ->

                            task.getCreatedAt() != null
                                    && task.getCreatedAt()
                                    .toLocalDate()
                                    .equals(createdDate)

                    )
                    .toList();
        }


        // Kiểm tra page
        if (page < 0) {

            page = 0;
        }


        // Kiểm tra size
        if (size <= 0) {

            size = 5;
        }


        // Vị trí bắt đầu
        int start =
                page * size;


        // Nếu page vượt quá số Task
        if (start >= tasks.size()) {

            return List.of();
        }


        // Vị trí kết thúc
        int end =
                Math.min(
                        start + size,
                        tasks.size()
                );


        // Lấy Task của trang hiện tại
        List<Task> pagedTasks =
                tasks.subList(
                        start,
                        end
                );


        // Entity → DTO
        return pagedTasks
                .stream()
                .map(this::convertToResponse)
                .toList();
    }


    // Cập nhật Task
    public TaskResponse updateTask(

            Long id,

            TaskRequest request,

            String username

    ) {

        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow();


        Task task =
                taskRepository
                        .findById(id)
                        .orElseThrow();


        if (task.getUser() == null

                || !task.getUser()
                .getId()
                .equals(user.getId())) {

            throw new RuntimeException(
                    "Bạn không có quyền sửa Task này"
            );
        }


        task.setTitle(
                request.getTitle()
        );

        task.setDescription(
                request.getDescription()
        );

        task.setDueDate(
                request.getDueDate()
        );


        Task updatedTask =
                taskRepository.save(task);


        return convertToResponse(updatedTask);
    }


    // Xóa Task
    public void deleteTask(

            Long id,

            String username

    ) {

        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow();


        Task task =
                taskRepository
                        .findById(id)
                        .orElseThrow();


        if (task.getUser() == null

                || !task.getUser()
                .getId()
                .equals(user.getId())) {

            throw new RuntimeException(
                    "Bạn không có quyền xóa Task này"
            );
        }


        taskRepository.delete(task);
    }


    // Bắt đầu làm Task
    public TaskResponse startTask(

            Long id,

            String username

    ) {

        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow();


        Task task =
                taskRepository
                        .findById(id)
                        .orElseThrow();


        if (task.getUser() == null

                || !task.getUser()
                .getId()
                .equals(user.getId())) {

            throw new RuntimeException(
                    "Bạn không có quyền bắt đầu Task này"
            );
        }


        task.setStatus(
                TaskStatus.IN_PROGRESS
        );


        Task startedTask =
                taskRepository.save(task);


        return convertToResponse(startedTask);
    }


    // Đánh dấu Task đã hoàn thành
    public TaskResponse completeTask(

            Long id,

            String username

    ) {

        User user =
                userRepository
                        .findByUsername(username)
                        .orElseThrow();


        Task task =
                taskRepository
                        .findById(id)
                        .orElseThrow();


        if (task.getUser() == null

                || !task.getUser()
                .getId()
                .equals(user.getId())) {

            throw new RuntimeException(
                    "Bạn không có quyền hoàn thành Task này"
            );
        }


        task.setStatus(
                TaskStatus.COMPLETED
        );


        Task completedTask =
                taskRepository.save(task);


        return convertToResponse(completedTask);
    }


    // Chuyển Task Entity → TaskResponse DTO
    private TaskResponse convertToResponse(

            Task task

    ) {

        String username = null;


        if (task.getUser() != null) {

            username =
                    task.getUser()
                            .getUsername();
        }


        return new TaskResponse(

                task.getId(),

                task.getTitle(),

                task.getDescription(),

                task.getStatus(),

                task.getCreatedAt(),

                task.getDueDate(),

                username

        );
    }
}