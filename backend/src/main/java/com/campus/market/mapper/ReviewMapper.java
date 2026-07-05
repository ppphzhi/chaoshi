package com.campus.market.mapper;

import com.campus.market.model.Review;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ReviewMapper {
    @Insert("insert into review(order_id,from_user_id,to_user_id,rating,content,image_urls,create_time) values(#{orderId},#{fromUserId},#{toUserId},#{rating},#{content},#{imageUrls},now())")
    int insert(Review review);

    @Select("select r.*,f.nickname from_user_name,t.nickname to_user_name from review r left join user f on r.from_user_id=f.id left join user t on r.to_user_id=t.id where r.from_user_id=#{userId} or r.to_user_id=#{userId} order by r.create_time desc")
    List<Review> mine(@Param("userId") Long userId);

    @Select("select r.*,f.nickname from_user_name,t.nickname to_user_name from review r left join user f on r.from_user_id=f.id left join user t on r.to_user_id=t.id where r.to_user_id=#{userId} order by r.create_time desc")
    List<Review> listByUser(@Param("userId") Long userId);

    @Update("update review set reply=#{reply} where id=#{id} and to_user_id=#{userId}")
    int reply(@Param("id") Long id, @Param("userId") Long userId, @Param("reply") String reply);
}
