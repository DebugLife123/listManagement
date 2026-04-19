package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.dto.TaskDTO;
import com.schedule.entity.Task;
import com.schedule.mapper.TaskMapper;
import com.schedule.service.TaskService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskServiceImpl extends ServiceImpl<TaskMapper, Task> implements TaskService {

    @Override
    public List<Task> listByDate(Long userId, LocalDate date) {
        return list(new LambdaQueryWrapper<Task>()
                .eq(Task::getUserId, userId)
                .eq(Task::getTaskDate, date)
                .orderByAsc(Task::getStartTime)
                .orderByDesc(Task::getPriority));
    }

    @Override
    public void addTask(Long userId, TaskDTO dto) {
        Task task = new Task();
        BeanUtils.copyProperties(dto, task);
        task.setUserId(userId);
        task.setStatus(0);
        if (task.getPriority() == null) {
            task.setPriority(0);
        }
        save(task);
    }

    @Override
    public void updateTask(Long userId, Long id, TaskDTO dto) {
        Task task = getById(id);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new RuntimeException("任务不存在或无权限");
        }
        BeanUtils.copyProperties(dto, task);
        task.setId(id);
        task.setUserId(userId);
        updateById(task);
    }

    @Override
    public void deleteTask(Long userId, Long id) {
        Task task = getById(id);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new RuntimeException("任务不存在或无权限");
        }
        removeById(id);
    }

    @Override
    public void toggleStatus(Long userId, Long id) {
        Task task = getById(id);
        if (task == null || !task.getUserId().equals(userId)) {
            throw new RuntimeException("任务不存在或无权限");
        }
        task.setStatus(task.getStatus() == 0 ? 1 : 0);
        updateById(task);
    }
}
