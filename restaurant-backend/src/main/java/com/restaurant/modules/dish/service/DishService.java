package com.restaurant.modules.dish.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.restaurant.modules.dish.entity.Dish;

public interface DishService extends IService<Dish> {

    Page<Dish> page(Page<Dish> page, Long categoryId, String name, Integer status);

    void updateStatus(Long id, Integer status);
}
