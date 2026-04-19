package com.schedule.controller;

import com.schedule.common.Result;
import com.schedule.dto.CourseDTO;
import com.schedule.entity.Course;
import com.schedule.service.CourseService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;

    @GetMapping("/list")
    public Result<List<Course>> list(HttpServletRequest request, @RequestParam Integer weekIndex) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(courseService.listByUserIdAndWeek(userId, weekIndex));
    }

    @PostMapping
    public Result<Void> add(HttpServletRequest request, @Valid @RequestBody CourseDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        courseService.addCourse(userId, dto);
        return Result.success("添加成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody CourseDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        courseService.updateCourse(userId, id, dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        courseService.deleteCourse(userId, id);
        return Result.success("删除成功", null);
    }
}
