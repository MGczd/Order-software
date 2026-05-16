package com.fg.fgcoffee.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fg.fgcoffee.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT * FROM user WHERE email = #{email}")
    User selectByEmail(String email);

    @Select("SELECT * FROM user WHERE username = #{account} OR email = #{account} LIMIT 1")
    User selectByUsernameOrEmail(String account);
}
