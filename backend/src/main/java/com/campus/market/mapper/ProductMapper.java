package com.campus.market.mapper;

import com.campus.market.model.Product;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProductMapper {
    @Select("<script>" +
            "select p.*,u.nickname seller_name,c.name category_name from product p " +
            "left join user u on p.user_id=u.id left join category c on p.category_id=c.id where 1=1 " +
            "<if test='keyword!=null and keyword!=\"\"'>and (p.title like concat('%',#{keyword},'%') or p.description like concat('%',#{keyword},'%')) </if>" +
            "<if test='categoryId!=null'>and p.category_id=#{categoryId} </if>" +
            "<if test='status!=null and status!=\"\"'>and p.status=#{status} </if>" +
            "order by p.create_time desc limit #{offset},#{size}" +
            "</script>")
    List<Product> page(@Param("keyword") String keyword, @Param("categoryId") Long categoryId, @Param("status") String status, @Param("offset") Integer offset, @Param("size") Integer size);

    @Select("<script>" +
            "select count(1) from product p where 1=1 " +
            "<if test='keyword!=null and keyword!=\"\"'>and (p.title like concat('%',#{keyword},'%') or p.description like concat('%',#{keyword},'%')) </if>" +
            "<if test='categoryId!=null'>and p.category_id=#{categoryId} </if>" +
            "<if test='status!=null and status!=\"\"'>and p.status=#{status} </if>" +
            "</script>")
    long count(@Param("keyword") String keyword, @Param("categoryId") Long categoryId, @Param("status") String status);

    @Select("select p.*,u.nickname seller_name,c.name category_name from product p left join user u on p.user_id=u.id left join category c on p.category_id=c.id where p.id=#{id}")
    Product findById(@Param("id") Long id);

    @Select("select * from product where id=#{id} for update")
    Product lockById(@Param("id") Long id);

    @Select("select p.*,c.name category_name from product p left join category c on p.category_id=c.id where p.user_id=#{userId} order by p.create_time desc")
    List<Product> listMine(@Param("userId") Long userId);

    @Insert("insert into product(user_id,category_id,title,description,price,image_url,status,create_time,update_time) values(#{userId},#{categoryId},#{title},#{description},#{price},#{imageUrl},'ON_SALE',now(),now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    @Update("update product set category_id=#{categoryId},title=#{title},description=#{description},price=#{price},image_url=#{imageUrl},update_time=now() where id=#{id} and user_id=#{userId}")
    int updateByOwner(Product product);

    @Update("update product set status=#{status},update_time=now() where id=#{id} and user_id=#{userId} and status!='SOLD'")
    int updateStatusByOwner(@Param("id") Long id, @Param("userId") Long userId, @Param("status") String status);

    @Update("update product set status=#{status},update_time=now() where id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
