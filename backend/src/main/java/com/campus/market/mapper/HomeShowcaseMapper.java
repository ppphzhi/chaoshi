package com.campus.market.mapper;

import com.campus.market.model.HomeShowcaseSlot;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface HomeShowcaseMapper {
    @Select("select slot_no slotNo, product_id productId from home_showcase_slot order by slot_no asc")
    List<HomeShowcaseSlot> listAll();

    @Select("select slot_no slotNo, product_id productId from home_showcase_slot where slot_no=#{slotNo}")
    HomeShowcaseSlot findBySlot(@Param("slotNo") Integer slotNo);

    @Insert("insert into home_showcase_slot(slot_no, product_id, create_time, update_time) values(#{slotNo}, #{productId}, now(), now()) on duplicate key update product_id=values(product_id), update_time=now()")
    int upsert(@Param("slotNo") Integer slotNo, @Param("productId") Long productId);

    @Delete("delete from home_showcase_slot where slot_no=#{slotNo}")
    int deleteBySlot(@Param("slotNo") Integer slotNo);

    @Delete("delete from home_showcase_slot where product_id=#{productId}")
    int deleteByProductId(@Param("productId") Long productId);

    @Select("select count(1) from home_showcase_slot hs left join product p on hs.product_id=p.id where p.id is null or p.status='SOLD'")
    Long countNeedReplacement();
}
