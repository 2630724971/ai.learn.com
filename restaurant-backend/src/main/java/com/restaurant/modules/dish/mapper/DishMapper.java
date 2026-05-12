package com.restaurant.modules.dish.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.modules.dish.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DishMapper extends BaseMapper<Dish> {

    IPage<Dish> selectPageWithCategory(Page<Dish> page,
                                        @Param("categoryId") Long categoryId,
                                        @Param("name") String name,
                                        @Param("status") Integer status);
}
