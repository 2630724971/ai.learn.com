package com.restaurant.modules.dish.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.restaurant.modules.dish.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {

    List<Category> getTree();
}
