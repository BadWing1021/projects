package com.csx.chinsesculture.mapper;

import com.csx.chinsesculture.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    
    User selectByUsername(@Param("username") String username);
    
    User selectById(@Param("id") Integer id);
}
