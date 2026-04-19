package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.dto.CourseDTO;
import com.schedule.entity.Course;
import com.schedule.mapper.CourseMapper;
import com.schedule.service.CourseService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {

    @Override
    public List<Course> listByUserIdAndWeek(Long userId, Integer weekIndex) {
        return list(new LambdaQueryWrapper<Course>()
                .eq(Course::getUserId, userId)
                .eq(Course::getWeekIndex, weekIndex)
                .orderByAsc(Course::getDayOfWeek, Course::getStartSection));
    }

    @Override
    public void addCourse(Long userId, CourseDTO dto) {
        Course course = new Course();
        BeanUtils.copyProperties(dto, course);
        course.setUserId(userId);
        if (course.getColor() == null) {
            course.setColor("#409EFF");
        }
        if (course.getWeekIndex() == null) {
            course.setWeekIndex(0);
        }
        save(course);
    }

    @Override
    public void updateCourse(Long userId, Long id, CourseDTO dto) {
        Course course = getById(id);
        if (course == null || !course.getUserId().equals(userId)) {
            throw new RuntimeException("课程不存在或无权限");
        }
        BeanUtils.copyProperties(dto, course);
        course.setId(id);
        course.setUserId(userId);
        updateById(course);
    }

    @Override
    public void deleteCourse(Long userId, Long id) {
        Course course = getById(id);
        if (course == null || !course.getUserId().equals(userId)) {
            throw new RuntimeException("课程不存在或无权限");
        }
        removeById(id);
    }
}
