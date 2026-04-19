package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.dto.WebsiteBookmarkDTO;
import com.schedule.entity.WebsiteBookmark;
import com.schedule.mapper.WebsiteBookmarkMapper;
import com.schedule.service.WebsiteBookmarkService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class WebsiteBookmarkServiceImpl extends ServiceImpl<WebsiteBookmarkMapper, WebsiteBookmark> implements WebsiteBookmarkService {

    @Override
    public List<WebsiteBookmark> listByUserId(Long userId) {
        return list(new LambdaQueryWrapper<WebsiteBookmark>()
                .eq(WebsiteBookmark::getUserId, userId)
                .orderByAsc(WebsiteBookmark::getCategory, WebsiteBookmark::getSortOrder));
    }

    @Override
    public void addBookmark(Long userId, WebsiteBookmarkDTO dto) {
        WebsiteBookmark bookmark = new WebsiteBookmark();
        BeanUtils.copyProperties(dto, bookmark);
        bookmark.setUserId(userId);
        if (bookmark.getCategory() == null || bookmark.getCategory().isEmpty()) {
            bookmark.setCategory("其他");
        }
        if (bookmark.getSortOrder() == null) {
            bookmark.setSortOrder(0);
        }
        if (bookmark.getIsPreset() == null) {
            bookmark.setIsPreset(0);
        }
        save(bookmark);
    }

    @Override
    public void updateBookmark(Long userId, Long id, WebsiteBookmarkDTO dto) {
        WebsiteBookmark bookmark = getById(id);
        if (bookmark == null || !bookmark.getUserId().equals(userId)) {
            throw new RuntimeException("书签不存在或无权限");
        }
        BeanUtils.copyProperties(dto, bookmark);
        bookmark.setId(id);
        bookmark.setUserId(userId);
        updateById(bookmark);
    }

    @Override
    public void deleteBookmark(Long userId, Long id) {
        WebsiteBookmark bookmark = getById(id);
        if (bookmark == null || !bookmark.getUserId().equals(userId)) {
            throw new RuntimeException("书签不存在或无权限");
        }
        removeById(id);
    }

    @Override
    public void initPresetBookmarks(Long userId) {
        List<WebsiteBookmark> existing = lambdaQuery()
                .eq(WebsiteBookmark::getUserId, userId)
                .eq(WebsiteBookmark::getIsPreset, 1)
                .list();
        Set<String> existingUrls = existing.stream()
                .map(WebsiteBookmark::getUrl)
                .collect(Collectors.toSet());

        List<WebsiteBookmark> presets = new ArrayList<>();
        int order = existing.size();

        tryAddPreset(presets, userId, existingUrls, "GitHub", "https://github.com", "全球最大代码托管平台", "🐙", "编程社区", new int[]{order});
        tryAddPreset(presets, userId, existingUrls, "Stack Overflow", "https://stackoverflow.com", "全球最大编程问答社区", "📚", "编程社区", new int[]{order});
        tryAddPreset(presets, userId, existingUrls, "掘金", "https://juejin.cn", "中文技术社区与博客平台", "💎", "编程社区", new int[]{order});
        tryAddPreset(presets, userId, existingUrls, "CSDN", "https://www.csdn.net", "中文IT技术社区与知识库", "📝", "编程社区", new int[]{order});

        tryAddPreset(presets, userId, existingUrls, "W3School", "https://www.w3school.com.cn", "Web技术在线教程", "🌐", "教程文档", new int[]{order});
        tryAddPreset(presets, userId, existingUrls, "菜鸟教程", "https://www.runoob.com", "编程语言基础教程大全", "📖", "教程文档", new int[]{order});
        tryAddPreset(presets, userId, existingUrls, "MDN", "https://developer.mozilla.org", "Mozilla开发者文档", "🦊", "教程文档", new int[]{order});
        tryAddPreset(presets, userId, existingUrls, "Spring官方文档", "https://spring.io/projects", "Spring框架官方参考文档", "🍃", "教程文档", new int[]{order});

        tryAddPreset(presets, userId, existingUrls, "LeetCode", "https://leetcode.cn", "算法与数据结构刷题平台", "🧩", "刷题平台", new int[]{order});
        tryAddPreset(presets, userId, existingUrls, "牛客网", "https://www.nowcoder.com", "IT求职笔试面试刷题平台", "🐄", "刷题平台", new int[]{order});

        tryAddPreset(presets, userId, existingUrls, "Iconfont", "https://www.iconfont.cn", "阿里巴巴矢量图标库", "🎨", "效率工具", new int[]{order});

        if (!presets.isEmpty()) {
            saveBatch(presets);
        }
    }

    private void tryAddPreset(List<WebsiteBookmark> presets, Long userId, Set<String> existingUrls,
                              String name, String url, String desc, String icon, String category, int[] order) {
        if (!existingUrls.contains(url)) {
            presets.add(createPreset(userId, name, url, desc, icon, category, order[0]++));
        }
    }

    private WebsiteBookmark createPreset(Long userId, String name, String url, String desc, String icon, String category, int sortOrder) {
        WebsiteBookmark b = new WebsiteBookmark();
        b.setUserId(userId);
        b.setName(name);
        b.setUrl(url);
        b.setDescription(desc);
        b.setIcon(icon);
        b.setCategory(category);
        b.setSortOrder(sortOrder);
        b.setIsPreset(1);
        return b;
    }
}
