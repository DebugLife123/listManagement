package com.schedule.controller;

import com.schedule.common.Result;
import com.schedule.entity.Music;
import com.schedule.service.MusicService;
import com.schedule.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/music")
@RequiredArgsConstructor
public class MusicController {

    private final MusicService musicService;
    private final JwtUtil jwtUtil;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${file.base-url:http://localhost:8088}")
    private String baseUrl;

    @GetMapping("/list")
    public Result<List<Music>> list(@RequestHeader("Authorization") String token) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        return Result.success(musicService.listByUserId(userId));
    }

    @PostMapping("/upload")
    public Result<Music> upload(@RequestHeader("Authorization") String token,
                                @RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error("文件不能为空");
        }

        String contentType = file.getContentType();
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return Result.error("文件名不能为空");
        }

        String ext = "";
        if (originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        }
        if (!ext.equals(".mp3") && !ext.equals(".wav")) {
            return Result.error("仅支持 MP3 和 WAV 格式");
        }

        long maxSize = 30 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            return Result.error("文件大小不能超过30MB");
        }

        try {
            Path uploadPath = Paths.get(uploadDir, "music");
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String filename = UUID.randomUUID().toString().replace("-", "") + ext;
            Path filePath = uploadPath.resolve(filename);
            file.transferTo(filePath.toFile());

            String url = baseUrl + "/uploads/music/" + filename;
            Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));

            String displayName = originalFilename.substring(0, originalFilename.lastIndexOf("."));
            Music music = musicService.addMusic(userId, filename, displayName, url, 0);

            return Result.success(music);
        } catch (IOException e) {
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestHeader("Authorization") String token,
                               @PathVariable Long id) {
        Long userId = jwtUtil.getUserIdFromToken(token.replace("Bearer ", ""));
        musicService.deleteMusic(userId, id);
        return Result.success();
    }
}
