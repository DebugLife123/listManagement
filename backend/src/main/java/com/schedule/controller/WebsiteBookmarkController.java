package com.schedule.controller;

import com.schedule.common.Result;
import com.schedule.dto.WebsiteBookmarkDTO;
import com.schedule.entity.WebsiteBookmark;
import com.schedule.service.WebsiteBookmarkService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/website")
@RequiredArgsConstructor
public class WebsiteBookmarkController {

    private final WebsiteBookmarkService websiteBookmarkService;

    @GetMapping("/list")
    public Result<List<WebsiteBookmark>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        websiteBookmarkService.initPresetBookmarks(userId);
        return Result.success(websiteBookmarkService.listByUserId(userId));
    }

    @PostMapping
    public Result<Void> add(HttpServletRequest request, @Valid @RequestBody WebsiteBookmarkDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        websiteBookmarkService.addBookmark(userId, dto);
        return Result.success("添加成功", null);
    }

    @PutMapping("/{id}")
    public Result<Void> update(HttpServletRequest request, @PathVariable Long id, @Valid @RequestBody WebsiteBookmarkDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        websiteBookmarkService.updateBookmark(userId, id, dto);
        return Result.success("更新成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        websiteBookmarkService.deleteBookmark(userId, id);
        return Result.success("删除成功", null);
    }
}
