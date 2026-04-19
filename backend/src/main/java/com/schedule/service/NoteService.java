package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.NoteDTO;
import com.schedule.entity.Note;
import java.util.List;

public interface NoteService extends IService<Note> {
    List<Note> listByUserId(Long userId, String category, String keyword);
    void addNote(Long userId, NoteDTO dto);
    void updateNote(Long userId, Long id, NoteDTO dto);
    void deleteNote(Long userId, Long id);
}
