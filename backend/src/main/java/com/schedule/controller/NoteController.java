package com.schedule.controller;

import com.schedule.common.Result;
import com.schedule.dto.NoteDTO;
import com.schedule.entity.Note;
import com.schedule.service.NoteService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/note")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    @GetMapping("/list")
    public Result<List<Note>> list(HttpServletRequest request,
                                   @RequestParam(defaultValue = "全部") String category,
                                   @RequestParam(defaultValue = "") String keyword) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(noteService.listByUserId(userId, category, keyword));
    }

    @PostMapping
    public Result<Void> add(HttpServletRequest request, @Valid @RequestBody NoteDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        noteService.addNote(userId, dto);
        return Result.success("添加成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody NoteDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        noteService.updateNote(userId, id, dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        noteService.deleteNote(userId, id);
        return Result.success("删除成功", null);
    }
}
