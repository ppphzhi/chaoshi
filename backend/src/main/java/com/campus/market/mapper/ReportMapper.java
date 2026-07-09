package com.campus.market.mapper;

import com.campus.market.model.Report;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ReportMapper {
    @Insert("insert into report(user_id,target_id,target_type,type,content,image_urls,status,create_time) values(#{userId},#{targetId},#{targetType},#{type},#{content},#{imageUrls},'PENDING',now())")
    int insert(Report report);

    @Select("select r.*,u.nickname reporter_name from report r left join user u on r.user_id=u.id where r.user_id=#{userId} order by r.create_time desc")
    List<Report> mine(@Param("userId") Long userId);

    @Select("select r.*,u.nickname reporter_name from report r left join user u on r.user_id=u.id order by r.create_time desc")
    List<Report> all();

    @Select("select * from report where id=#{id}")
    Report findById(@Param("id") Long id);

    @Update("update report set status=#{status},result=#{result} where id=#{id}")
    int handle(@Param("id") Long id, @Param("status") String status, @Param("result") String result);
}
