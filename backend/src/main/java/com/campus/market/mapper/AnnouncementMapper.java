package com.campus.market.mapper;

import com.campus.market.model.Announcement;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AnnouncementMapper {
    @Select("select * from announcement where enabled=1 order by pinned desc,create_time desc")
    List<Announcement> enabled();

    @Select("select * from announcement order by pinned desc,create_time desc")
    List<Announcement> all();

    @Insert("insert into announcement(title,content,pinned,enabled,create_time) values(#{title},#{content},#{pinned},#{enabled},now())")
    int insert(Announcement announcement);

    @Update("update announcement set title=#{title},content=#{content},pinned=#{pinned},enabled=#{enabled} where id=#{id}")
    int update(Announcement announcement);

    @Delete("delete from announcement where id=#{id}")
    int delete(@Param("id") Long id);
}
