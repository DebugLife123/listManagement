package com.schedule.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.schedule.entity.Music;
import com.schedule.mapper.MusicMapper;
import com.schedule.service.MusicService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MusicServiceImpl extends ServiceImpl<MusicMapper, Music> implements MusicService {

    @Override
    public List<Music> listByUserId(Long userId) {
        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<Music>()
                .eq(Music::getUserId, userId)
                .orderByDesc(Music::getCreateTime);
        return list(wrapper);
    }

    @Override
    public Music addMusic(Long userId, String filename, String originalName, String url, Integer duration) {
        Music music = new Music();
        music.setUserId(userId);
        music.setFilename(filename);
        music.setOriginalName(originalName);
        music.setUrl(url);
        music.setDuration(duration != null ? duration : 0);
        save(music);
        return music;
    }

    @Override
    public void deleteMusic(Long userId, Long id) {
        Music music = getById(id);
        if (music == null || !music.getUserId().equals(userId)) {
            throw new RuntimeException("音乐不存在或无权限");
        }
        removeById(id);
    }
}
