package com.schedule.controller;

import com.schedule.common.Result;
import com.schedule.dto.PomodoroDTO;
import com.schedule.entity.PomodoroRecord;
import com.schedule.service.PomodoroRecordService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pomodoro")
@RequiredArgsConstructor
public class PomodoroController {

    private final PomodoroRecordService pomodoroRecordService;

    @PostMapping
    public Result<Void> addRecord(HttpServletRequest request, @RequestBody PomodoroDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        pomodoroRecordService.addRecord(userId, dto);
        return Result.success("记录成功", null);
    }

    @GetMapping("/list")
    public Result<List<PomodoroRecord>> listByDate(HttpServletRequest request,
                                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(pomodoroRecordService.listByDate(userId, date));
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(pomodoroRecordService.getStatistics(userId));
    }
}
