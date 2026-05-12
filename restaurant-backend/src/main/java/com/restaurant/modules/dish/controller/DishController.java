package com.restaurant.modules.dish.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.result.R;
import com.restaurant.modules.dish.entity.Category;
import com.restaurant.modules.dish.entity.Dish;
import com.restaurant.modules.dish.service.CategoryService;
import com.restaurant.modules.dish.service.DishService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 菜品管理控制器
 */
@RestController
@RequestMapping("/dish")
@RequiredArgsConstructor
public class DishController {

    private final DishService dishService;
    private final CategoryService categoryService;

    // ==================== 分类接口 ====================

    @GetMapping("/category/tree")
    public R<List<Category>> categoryTree() {
        return R.ok(categoryService.getTree());
    }

    @GetMapping("/category/list")
    public R<List<Category>> categoryList() {
        return R.ok(categoryService.list());
    }

    @PostMapping("/category")
    public R<Void> addCategory(@RequestBody Category category) {
        categoryService.save(category);
        return R.ok("添加成功");
    }

    @PutMapping("/category/{id}")
    public R<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryService.updateById(category);
        return R.ok("更新成功");
    }

    @DeleteMapping("/category/{id}")
    public R<Void> deleteCategory(@PathVariable Long id) {
        categoryService.removeById(id);
        return R.ok("删除成功");
    }

    // ==================== 菜品接口 ====================

    @GetMapping("/list")
    public R<Page<Dish>> listDish(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer status) {
        Page<Dish> page = new Page<>(current, size);
        return R.ok(dishService.page(page, categoryId, name, status));
    }

    @GetMapping("/{id}")
    public R<Dish> getDish(@PathVariable Long id) {
        return R.ok(dishService.getById(id));
    }

    @PostMapping
    public R<Void> addDish(@RequestBody Dish dish) {
        dishService.save(dish);
        return R.ok("添加成功");
    }

    @PutMapping("/{id}")
    public R<Void> updateDish(@PathVariable Long id, @RequestBody Dish dish) {
        dish.setId(id);
        dishService.updateById(dish);
        return R.ok("更新成功");
    }

    @DeleteMapping("/{id}")
    public R<Void> deleteDish(@PathVariable Long id) {
        dishService.removeById(id);
        return R.ok("删除成功");
    }

    @PutMapping("/status/{id}")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        dishService.updateStatus(id, status);
        return R.ok(status == 1 ? "已上架" : "已下架");
    }
}
