package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.WebsiteBookmarkDTO;
import com.schedule.entity.WebsiteBookmark;
import java.util.List;

public interface WebsiteBookmarkService extends IService<WebsiteBookmark> {
    List<WebsiteBookmark> listByUserId(Long userId);
    void addBookmark(Long userId, WebsiteBookmarkDTO dto);
    void updateBookmark(Long userId, Long id, WebsiteBookmarkDTO dto);
    void deleteBookmark(Long userId, Long id);
    void initPresetBookmarks(Long userId);
}
