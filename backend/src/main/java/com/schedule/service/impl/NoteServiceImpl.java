package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.dto.NoteDTO;
import com.schedule.entity.Note;
import com.schedule.mapper.NoteMapper;
import com.schedule.service.NoteService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class NoteServiceImpl extends ServiceImpl<NoteMapper, Note> implements NoteService {

    @Override
    public List<Note> listByUserId(Long userId, String category, String keyword) {
        LambdaQueryWrapper<Note> wrapper = new LambdaQueryWrapper<Note>()
                .eq(Note::getUserId, userId);
        if (StringUtils.hasText(category) && !"全部".equals(category)) {
            wrapper.eq(Note::getCategory, category);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Note::getTitle, keyword)
                    .or().like(Note::getTags, keyword));
        }
        wrapper.orderByDesc(Note::getUpdateTime);
        return list(wrapper);
    }

    @Override
    public void addNote(Long userId, NoteDTO dto) {
        Note note = new Note();
        BeanUtils.copyProperties(dto, note);
        note.setUserId(userId);
        if (note.getCategory() == null || note.getCategory().isEmpty()) {
            note.setCategory("未分类");
        }
        save(note);
    }

    @Override
    public void updateNote(Long userId, Long id, NoteDTO dto) {
        Note note = getById(id);
        if (note == null || !note.getUserId().equals(userId)) {
            throw new RuntimeException("笔记不存在或无权限");
        }
        BeanUtils.copyProperties(dto, note);
        note.setId(id);
        note.setUserId(userId);
        updateById(note);
    }

    @Override
    public void deleteNote(Long userId, Long id) {
        Note note = getById(id);
        if (note == null || !note.getUserId().equals(userId)) {
            throw new RuntimeException("笔记不存在或无权限");
        }
        removeById(id);
    }
}
