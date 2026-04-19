package com.schedule.controller;

import com.schedule.common.Result;
import com.schedule.mapper.CourseMapper;
import com.schedule.mapper.NoteMapper;
import com.schedule.mapper.PomodoroRecordMapper;
import com.schedule.entity.Course;
import com.schedule.entity.Note;
import com.schedule.entity.PomodoroRecord;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final PomodoroRecordMapper pomodoroRecordMapper;
    private final NoteMapper noteMapper;
    private final CourseMapper courseMapper;

    private int getCurrentWeekIndex() {
        LocalDate now = LocalDate.now();
        int year = now.getYear();
        LocalDate mar1 = LocalDate.of(year, 3, 1);
        if (now.isBefore(mar1)) {
            year -= 1;
            mar1 = LocalDate.of(year, 3, 1);
        }
        int dow = mar1.getDayOfWeek().getValue();
        int mondayOffset = dow == 7 ? -6 : 1 - dow;
        LocalDate semesterStart = mar1.plusDays(mondayOffset);
        long daysDiff = java.time.temporal.ChronoUnit.DAYS.between(semesterStart, now);
        return (int) (daysDiff / 7);
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Map<String, Object> stats = new LinkedHashMap<>();

        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDateTime weekStartDateTime = weekStart.atStartOfDay();
        LocalDateTime weekEndDateTime = today.atTime(LocalTime.MAX);

        LambdaQueryWrapper<PomodoroRecord> weekPomodoroWrapper = new LambdaQueryWrapper<PomodoroRecord>()
                .eq(PomodoroRecord::getUserId, userId)
                .ge(PomodoroRecord::getCreateTime, weekStartDateTime)
                .le(PomodoroRecord::getCreateTime, weekEndDateTime);
        List<PomodoroRecord> weekPomodoros = pomodoroRecordMapper.selectList(weekPomodoroWrapper);
        int weekFocusMinutes = weekPomodoros.stream()
                .mapToInt(r -> r.getDuration() != null ? r.getDuration() : 0)
                .sum();
        stats.put("weekFocusMinutes", weekFocusMinutes);
        stats.put("weekFocusHours", Math.round(weekFocusMinutes / 60.0 * 10) / 10.0);

        long totalNotes = noteMapper.selectCount(new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, userId));
        stats.put("totalNotes", totalNotes);

        long weekNewNotes = noteMapper.selectCount(new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, userId)
                .ge(Note::getCreateTime, weekStartDateTime)
                .le(Note::getCreateTime, weekEndDateTime));
        stats.put("weekNewNotes", weekNewNotes);

        long totalCourses = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getUserId, userId));
        stats.put("totalCourses", totalCourses);

        int currentWeekIndex = getCurrentWeekIndex();
        long weekCourses = courseMapper.selectCount(new LambdaQueryWrapper<Course>()
                .eq(Course::getUserId, userId)
                .eq(Course::getWeekIndex, currentWeekIndex));
        stats.put("weekCourses", weekCourses);

        double courseRate = totalCourses > 0 ? Math.round(weekCourses * 100.0 / totalCourses * 10) / 10.0 : 0;
        stats.put("courseRate", courseRate);

        List<Map<String, Object>> dailyFocus = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(LocalTime.MAX);

            LambdaQueryWrapper<PomodoroRecord> dayWrapper = new LambdaQueryWrapper<PomodoroRecord>()
                    .eq(PomodoroRecord::getUserId, userId)
                    .ge(PomodoroRecord::getCreateTime, dayStart)
                    .le(PomodoroRecord::getCreateTime, dayEnd);
            List<PomodoroRecord> dayRecords = pomodoroRecordMapper.selectList(dayWrapper);
            int dayMinutes = dayRecords.stream()
                    .mapToInt(r -> r.getDuration() != null ? r.getDuration() : 0)
                    .sum();

            Map<String, Object> dayData = new LinkedHashMap<>();
            dayData.put("date", date.toString());
            dayData.put("label", date.getMonthValue() + "/" + date.getDayOfMonth());
            dayData.put("minutes", dayMinutes);
            dayData.put("hours", Math.round(dayMinutes / 60.0 * 10) / 10.0);
            dailyFocus.add(dayData);
        }
        stats.put("dailyFocus", dailyFocus);

        return Result.success(stats);
    }
}
