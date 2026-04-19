package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.dto.PomodoroDTO;
import com.schedule.entity.PomodoroRecord;
import com.schedule.mapper.PomodoroRecordMapper;
import com.schedule.service.PomodoroRecordService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PomodoroRecordServiceImpl extends ServiceImpl<PomodoroRecordMapper, PomodoroRecord> implements PomodoroRecordService {

    @Override
    public void addRecord(Long userId, PomodoroDTO dto) {
        PomodoroRecord record = new PomodoroRecord();
        BeanUtils.copyProperties(dto, record);
        record.setUserId(userId);
        if (record.getCompleted() == null) {
            record.setCompleted(1);
        }
        if (record.getDuration() == null) {
            record.setDuration(25);
        }
        save(record);
    }

    @Override
    public List<PomodoroRecord> listByDate(Long userId, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);
        return list(new LambdaQueryWrapper<PomodoroRecord>()
                .eq(PomodoroRecord::getUserId, userId)
                .between(PomodoroRecord::getStartTime, start, end)
                .orderByDesc(PomodoroRecord::getStartTime));
    }

    @Override
    public Map<String, Object> getStatistics(Long userId) {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(LocalTime.MAX);

        List<PomodoroRecord> todayRecords = list(new LambdaQueryWrapper<PomodoroRecord>()
                .eq(PomodoroRecord::getUserId, userId)
                .eq(PomodoroRecord::getCompleted, 1)
                .between(PomodoroRecord::getStartTime, todayStart, todayEnd));

        int todayCount = todayRecords.size();
        int todayMinutes = todayRecords.stream().mapToInt(PomodoroRecord::getDuration).sum();

        LocalDateTime weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1).atStartOfDay();
        List<PomodoroRecord> weekRecords = list(new LambdaQueryWrapper<PomodoroRecord>()
                .eq(PomodoroRecord::getUserId, userId)
                .eq(PomodoroRecord::getCompleted, 1)
                .between(PomodoroRecord::getStartTime, weekStart, todayEnd));

        int weekCount = weekRecords.size();
        int weekMinutes = weekRecords.stream().mapToInt(PomodoroRecord::getDuration).sum();

        long totalCount = count(new LambdaQueryWrapper<PomodoroRecord>()
                .eq(PomodoroRecord::getUserId, userId)
                .eq(PomodoroRecord::getCompleted, 1));

        Map<String, Object> stats = new HashMap<>();
        stats.put("todayCount", todayCount);
        stats.put("todayMinutes", todayMinutes);
        stats.put("weekCount", weekCount);
        stats.put("weekMinutes", weekMinutes);
        stats.put("totalCount", totalCount);
        return stats;
    }
}
