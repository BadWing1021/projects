package com.csx.chinsesculture.service;

import com.csx.chinsesculture.entity.User;
import com.csx.chinsesculture.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserMapper userMapper;
    
    public User login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            if (user.getStatus() == 0) {
                throw new RuntimeException("账号已被禁用");
            }
            return user;
        }
        throw new RuntimeException("用户名或密码错误");
    }
    
    public User getUserById(Integer id) {
        return userMapper.selectById(id);
    }
}
