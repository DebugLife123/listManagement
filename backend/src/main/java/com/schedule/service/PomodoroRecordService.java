package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.PomodoroDTO;
import com.schedule.entity.PomodoroRecord;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface PomodoroRecordService extends IService<PomodoroRecord> {
    void addRecord(Long userId, PomodoroDTO dto);
    List<PomodoroRecord> listByDate(Long userId, LocalDate date);
    Map<String, Object> getStatistics(Long userId);
}
