package com.campus.market.mapper;

import com.campus.market.model.StatItem;
import com.campus.market.model.TradeOrder;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OrderMapper {
    @Insert("insert into trade_order(order_no,product_id,buyer_id,seller_id,price,status,cancel_reason,create_time) values(#{orderNo},#{productId},#{buyerId},#{sellerId},#{price},#{status},#{cancelReason},now())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TradeOrder order);

    @Select("select * from trade_order where id=#{id} for update")
    TradeOrder lockById(@Param("id") Long id);

    @Select("select o.*,p.title product_title,b.nickname buyer_name,s.nickname seller_name from trade_order o left join product p on o.product_id=p.id left join user b on o.buyer_id=b.id left join user s on o.seller_id=s.id where o.id=#{id}")
    TradeOrder findById(@Param("id") Long id);

    @Select("select o.*,p.title product_title,b.nickname buyer_name,s.nickname seller_name from trade_order o left join product p on o.product_id=p.id left join user b on o.buyer_id=b.id left join user s on o.seller_id=s.id where o.buyer_id=#{userId} or o.seller_id=#{userId} order by o.create_time desc")
    List<TradeOrder> listMine(@Param("userId") Long userId);

    @Select("select o.*,p.title product_title,b.nickname buyer_name,s.nickname seller_name from trade_order o left join product p on o.product_id=p.id left join user b on o.buyer_id=b.id left join user s on o.seller_id=s.id order by o.create_time desc")
    List<TradeOrder> listAll();

    @Update("update trade_order set status=#{status},cancel_reason=#{cancelReason} where id=#{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status, @Param("cancelReason") String cancelReason);

    @Select("select date_format(create_time,'%Y-%m') name,count(1) count,sum(price) amount from trade_order where status='DONE' group by date_format(create_time,'%Y-%m') order by name")
    List<StatItem> monthly();

    @Select("select p.title name,count(1) count,sum(o.price) amount from trade_order o join product p on o.product_id=p.id where o.status='DONE' group by p.id,p.title order by count desc limit 10")
    List<StatItem> hotProducts();
}
