package com.campus.market.mapper;

import com.campus.market.model.Product;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface ProductMapper {
    @Select("<script>" +
            "select p.*,u.nickname seller_name,c.name category_name from product p " +
            "left join user u on p.user_id=u.id left join category c on p.category_id=c.id where 1=1 " +
            "<if test='keyword!=null and keyword!=\"\"'>and (p.title like concat('%',#{keyword},'%') or p.description like concat('%',#{keyword},'%')) </if>" +
            "<if test='categoryId!=null'>and p.category_id=#{categoryId} </if>" +
            "<if test='status!=null and status!=\"\"'>and p.status=#{status} </if>" +
            "<if test='auditStatus!=null and auditStatus!=\"\"'>and p.audit_status=#{auditStatus} </if>" +
            "<if test='quality!=null and quality!=\"\"'>and p.quality=#{quality} </if>" +
            "<if test='minPrice!=null'>and p.price &gt;= #{minPrice} </if>" +
            "<if test='maxPrice!=null'>and p.price &lt;= #{maxPrice} </if>" +
            "<choose>" +
            "<when test='sort==\"priceAsc\"'>order by p.price asc </when>" +
            "<when test='sort==\"priceDesc\"'>order by p.price desc </when>" +
            "<otherwise>order by p.create_time desc </otherwise>" +
            "</choose>" +
            "limit #{offset},#{size}" +
            "</script>")
    List<Product> page(@Param("keyword") String keyword, @Param("categoryId") Long categoryId, @Param("status") String status, @Param("auditStatus") String auditStatus, @Param("quality") String quality, @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice, @Param("sort") String sort, @Param("offset") Integer offset, @Param("size") Integer size);

    @Select("<script>" +
            "select count(1) from product p where 1=1 " +
            "<if test='keyword!=null and keyword!=\"\"'>and (p.title like concat('%',#{keyword},'%') or p.description like concat('%',#{keyword},'%')) </if>" +
            "<if test='categoryId!=null'>and p.category_id=#{categoryId} </if>" +
            "<if test='status!=null and status!=\"\"'>and p.status=#{status} </if>" +
            "<if test='auditStatus!=null and auditStatus!=\"\"'>and p.audit_status=#{auditStatus} </if>" +
            "<if test='quality!=null and quality!=\"\"'>and p.quality=#{quality} </if>" +
            "<if test='minPrice!=null'>and p.price &gt;= #{minPrice} </if>" +
            "<if test='maxPrice!=null'>and p.price &lt;= #{maxPrice} </if>" +
            "</script>")
    long count(@Param("keyword") String keyword, @Param("categoryId") Long categoryId, @Param("status") String status, @Param("auditStatus") String auditStatus, @Param("quality") String quality, @Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);

    @Select("select p.*,u.nickname seller_name,c.name category_name from product p left join user u on p.user_id=u.id left join category c on p.category_id=c.id where p.id=#{id}")
    Product findById(@Param("id") Long id);

    @Select("select * from product where id=#{id} for update")
    Product lockById(@Param("id") Long id);

    @Select("select p.*,c.name category_name from product p left join category c on p.category_id=c.id where p.user_id=#{userId} order by p.create_time desc")
    List<Product> listMine(@Param("userId") Long userId);

    @Insert("insert into product(user_id,category_id,title,description,quality,original_price,price,image_url,image_urls,trade_place,trade_method,status,audit_status,create_time,update_time) values(#{userId},#{categoryId},#{title},#{description},#{quality},#{originalPrice},#{price},#{imageUrl},#{imageUrls},#{tradePlace},#{tradeMethod},'PENDING','PENDING',now(),now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Product product);

    @Update("update product set category_id=#{categoryId},title=#{title},description=#{description},quality=#{quality},original_price=#{originalPrice},price=#{price},image_url=#{imageUrl},image_urls=#{imageUrls},trade_place=#{tradePlace},trade_method=#{tradeMethod},audit_status='PENDING',reject_reason=null,update_time=now() where id=#{id} and user_id=#{userId} and status!='SOLD'")
    int updateByOwner(Product product);

    @Update("update product set status=#{status},update_time=now() where id=#{id} and user_id=#{userId} and status!='SOLD'")
    int updateStatusByOwner(@Param("id") Long id, @Param("userId") Long userId, @Param("status") String status);

    @Update("update product set status=#{status},update_time=now() where id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    @Update("update product set audit_status=#{auditStatus}, status=#{status}, reject_reason=#{rejectReason}, update_time=now() where id=#{id}")
    int audit(@Param("id") Long id, @Param("auditStatus") String auditStatus, @Param("status") String status, @Param("rejectReason") String rejectReason);

    @Delete("delete from product where id=#{id} and user_id=#{userId} and status!='SOLD'")
    int deleteByOwner(@Param("id") Long id, @Param("userId") Long userId);
}
