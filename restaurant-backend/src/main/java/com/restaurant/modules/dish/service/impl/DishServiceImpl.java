package com.restaurant.modules.dish.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.modules.dish.entity.Dish;
import com.restaurant.modules.dish.mapper.DishMapper;
import com.restaurant.modules.dish.service.DishService;
import org.springframework.stereotype.Service;

@Service
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {

    @Override
    public Page<Dish> page(Page<Dish> page, Long categoryId, String name, Integer status) {
        return baseMapper.selectPageWithCategory(page, categoryId, name, status);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        Dish dish = getById(id);
        if (dish == null) {
            throw BusinessException.notFound("菜品");
        }
        update(new LambdaUpdateWrapper<Dish>().eq(Dish::getId, id).set(Dish::getStatus, status));
    }
}
