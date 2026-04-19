package com.schedule.controller;

import com.schedule.common.Result;
import com.schedule.dto.TaskDTO;
import com.schedule.entity.Task;
import com.schedule.service.TaskService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping("/list")
    public Result<List<Task>> list(HttpServletRequest request,
                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(taskService.listByDate(userId, date));
    }

    @PostMapping
    public Result<Void> add(HttpServletRequest request, @Valid @RequestBody TaskDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        taskService.addTask(userId, dto);
        return Result.success("添加成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody TaskDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        taskService.updateTask(userId, id, dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        taskService.deleteTask(userId, id);
        return Result.success("删除成功", null);
    }

    @PutMapping("/{id}/toggle")
    public Result<Void> toggleStatus(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        taskService.toggleStatus(userId, id);
        return Result.success("状态切换成功", null);
    }
}
