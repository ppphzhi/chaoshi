package com.campus.market.mapper;

import com.campus.market.model.ImageRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ImageRecordMapper {
    @Insert("insert into image_record(object_name,upload_user_id,goods_id,evaluate_id,scene,create_time) values(#{objectName},#{uploadUserId},#{goodsId},#{evaluateId},#{scene},now())")
    int insert(ImageRecord imageRecord);
}
