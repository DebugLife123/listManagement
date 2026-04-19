package com.schedule.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.schedule.dto.LoginDTO;
import com.schedule.dto.RegisterDTO;
import com.schedule.dto.UserUpdateDTO;
import com.schedule.entity.User;
import java.util.Map;

public interface UserService extends IService<User> {
    Map<String, Object> login(LoginDTO dto);
    void register(RegisterDTO dto);
    User getUserInfo(Long userId);
    void updateUserInfo(Long userId, UserUpdateDTO dto);
}
