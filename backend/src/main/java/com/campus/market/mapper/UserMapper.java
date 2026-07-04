package com.campus.market.mapper;

import com.campus.market.model.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {
    @Select("select * from user where username=#{username}")
    User findByUsername(@Param("username") String username);

    @Select("select * from user where id=#{id}")
    User findById(@Param("id") Long id);

    @Insert("insert into user(username,password,nickname,phone,role,enabled,create_time) values(#{username},#{password},#{nickname},#{phone},#{role},1,now())")
    int insert(User user);
}
