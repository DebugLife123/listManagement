package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.entity.Music;

import java.util.List;

public interface MusicService extends IService<Music> {
    List<Music> listByUserId(Long userId);
    Music addMusic(Long userId, String filename, String originalName, String url, Integer duration);
    void deleteMusic(Long userId, Long id);
}
