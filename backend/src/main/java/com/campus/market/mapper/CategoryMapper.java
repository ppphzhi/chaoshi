package com.campus.market.mapper;

import com.campus.market.model.Category;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CategoryMapper {
    @Select("select * from category where enabled=1 order by sort asc,id asc")
    List<Category> listEnabled();

    @Select("select * from category order by sort asc,id asc")
    List<Category> listAll();

    @Insert("insert into category(name,sort,enabled) values(#{name},#{sort},#{enabled})")
    int insert(Category category);

    @Update("update category set name=#{name},sort=#{sort},enabled=#{enabled} where id=#{id}")
    int update(Category category);

    @Delete("delete from category where id=#{id}")
    int delete(@Param("id") Long id);
}
