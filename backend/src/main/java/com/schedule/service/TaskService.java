package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.TaskDTO;
import com.schedule.entity.Task;
import java.time.LocalDate;
import java.util.List;

public interface TaskService extends IService<Task> {
    List<Task> listByDate(Long userId, LocalDate date);
    void addTask(Long userId, TaskDTO dto);
    void updateTask(Long userId, Long id, TaskDTO dto);
    void deleteTask(Long userId, Long id);
    void toggleStatus(Long userId, Long id);
}
