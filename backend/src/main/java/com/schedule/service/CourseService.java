package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.CourseDTO;
import com.schedule.entity.Course;
import java.util.List;

public interface CourseService extends IService<Course> {
    List<Course> listByUserIdAndWeek(Long userId, Integer weekIndex);
    void addCourse(Long userId, CourseDTO dto);
    void updateCourse(Long userId, Long id, CourseDTO dto);
    void deleteCourse(Long userId, Long id);
}
