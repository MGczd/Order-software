package com.fg.fgcoffee.service;

import com.fg.fgcoffee.entity.User;
import com.fg.fgcoffee.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    public int insert(User user) {
        userMapper.insert(user);
        return 1;
    }

    public User verifyLoginByAccount(String account, String password) {
        User dbUser = userMapper.selectByUsernameOrEmail(account);
        if (dbUser == null) {
            return null;
        }
        if (dbUser.getPassword() != null && dbUser.getPassword().equals(password)) {
            return dbUser;
        }
        return null;
    }

    public User getById(Integer id) {
        return userMapper.selectById(id);
    }

    public int updateProfile(Integer id, String nickname, String email, String phone, String image) {
        User user = userMapper.selectById(id);
        if (user == null) return 0;
        if (nickname != null) user.setUsername(nickname);
        if (email != null) user.setEmail(email);
        if (phone != null) user.setPhone(phone);
        if (image != null) user.setImage(image);
        userMapper.updateById(user);
        return 1;
    }
}
