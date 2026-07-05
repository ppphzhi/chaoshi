package com.campus.market.mapper;

import com.campus.market.model.User;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {
    @Select("select * from user where username=#{username}")
    User findByUsername(@Param("username") String username);

    @Select("select * from user where id=#{id}")
    User findById(@Param("id") Long id);

    @Select("<script>" +
            "select * from user where 1=1 " +
            "<if test='keyword!=null and keyword!=\"\"'>and (username like concat('%',#{keyword},'%') or nickname like concat('%',#{keyword},'%') or real_name like concat('%',#{keyword},'%') or campus_no like concat('%',#{keyword},'%')) </if>" +
            "<if test='verifyStatus!=null and verifyStatus!=\"\"'>and verify_status=#{verifyStatus} </if>" +
            "order by create_time desc" +
            "</script>")
    List<User> list(@Param("keyword") String keyword, @Param("verifyStatus") String verifyStatus);

    @Insert("insert into user(username,password,nickname,phone,real_name,campus_no,avatar,bio,verify_status,role,enabled,create_time) values(#{username},#{password},#{nickname},#{phone},#{realName},#{campusNo},#{avatar},#{bio},'PENDING',#{role},1,now())")
    int insert(User user);

    @Update("update user set nickname=#{nickname},phone=#{phone},avatar=#{avatar},bio=#{bio} where id=#{id}")
    int updateProfile(User user);

    @Update("update user set real_name=#{realName},campus_no=#{campusNo},phone=#{phone},verify_status='PENDING' where id=#{id}")
    int submitVerify(User user);

    @Update("update user set verify_status=#{verifyStatus} where id=#{id}")
    int updateVerify(@Param("id") Long id, @Param("verifyStatus") String verifyStatus);

    @Update("update user set enabled=#{enabled} where id=#{id}")
    int updateEnabled(@Param("id") Long id, @Param("enabled") Boolean enabled);

    @Update("update user set role=#{role} where id=#{id}")
    int updateRole(@Param("id") Long id, @Param("role") String role);
}
