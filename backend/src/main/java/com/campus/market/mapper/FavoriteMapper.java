package com.campus.market.mapper;

import com.campus.market.model.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FavoriteMapper {
    @Insert("insert into favorite(user_id,product_id,create_time) values(#{userId},#{productId},now())")
    int insert(@Param("userId") Long userId, @Param("productId") Long productId);

    @Delete("delete from favorite where user_id=#{userId} and product_id=#{productId}")
    int delete(@Param("userId") Long userId, @Param("productId") Long productId);

    @Select("select p.*,u.nickname seller_name,c.name category_name from favorite f join product p on f.product_id=p.id left join user u on p.user_id=u.id left join category c on p.category_id=c.id where f.user_id=#{userId} order by f.create_time desc")
    List<Product> listByUser(@Param("userId") Long userId);
}
