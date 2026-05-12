package com.restaurant.modules.inventory.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.common.result.R;
import com.restaurant.modules.inventory.entity.Ingredient;
import com.restaurant.modules.inventory.entity.InventoryLog;
import com.restaurant.modules.inventory.mapper.IngredientMapper;
import com.restaurant.modules.inventory.mapper.InventoryLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 库存管理控制器
 */
@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final IngredientMapper ingredientMapper;
    private final InventoryLogMapper inventoryLogMapper;

    @GetMapping("/list")
    public R<Page<Ingredient>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name) {
        Page<Ingredient> page = new Page<>(current, size);
        ingredientMapper.selectPage(page, new LambdaQueryWrapper<Ingredient>()
                .like(name != null, Ingredient::getName, name)
                .eq(Ingredient::getDeleted, 0)
                .orderByAsc(Ingredient::getName));
        return R.ok(page);
    }

    @PostMapping
    public R<Void> add(@RequestBody Ingredient ingredient) {
        if (ingredient.getStockQty() == null) ingredient.setStockQty(BigDecimal.ZERO);
        ingredientMapper.insert(ingredient);
        return R.ok("添加成功");
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Ingredient ingredient) {
        ingredient.setId(id);
        ingredientMapper.updateById(ingredient);
        return R.ok("更新成功");
    }

    /**
     * 采购入库
     */
    @PostMapping("/purchase")
    public R<Void> purchase(@RequestBody Map<String, Object> params) {
        Long ingredientId = Long.parseLong(params.get("ingredientId").toString());
        BigDecimal qty = new BigDecimal(params.get("qty").toString());
        BigDecimal price = new BigDecimal(params.get("price").toString());
        String remark = params.getOrDefault("remark", "").toString();

        Ingredient ingredient = ingredientMapper.selectById(ingredientId);
        if (ingredient == null) throw BusinessException.notFound("原料");

        BigDecimal afterQty = ingredient.getStockQty().add(qty);
        ingredientMapper.update(null, new LambdaUpdateWrapper<Ingredient>()
                .eq(Ingredient::getId, ingredientId)
                .set(Ingredient::getStockQty, afterQty));

        InventoryLog log = new InventoryLog();
        log.setIngredientId(ingredientId);
        log.setChangeType(1);
        log.setChangeQty(qty);
        log.setAfterQty(afterQty);
        log.setUnitPrice(price);
        log.setRemark(remark);
        inventoryLogMapper.insert(log);

        return R.ok("入库成功");
    }

    /**
     * 领用出库
     */
    @PostMapping("/consume")
    public R<Void> consume(@RequestBody Map<String, Object> params) {
        Long ingredientId = Long.parseLong(params.get("ingredientId").toString());
        BigDecimal qty = new BigDecimal(params.get("qty").toString());
        String remark = params.getOrDefault("remark", "").toString();

        Ingredient ingredient = ingredientMapper.selectById(ingredientId);
        if (ingredient == null) throw BusinessException.notFound("原料");
        if (ingredient.getStockQty().compareTo(qty) < 0) {
            throw BusinessException.of("库存不足，当前库存: " + ingredient.getStockQty());
        }

        BigDecimal afterQty = ingredient.getStockQty().subtract(qty);
        ingredientMapper.update(null, new LambdaUpdateWrapper<Ingredient>()
                .eq(Ingredient::getId, ingredientId)
                .set(Ingredient::getStockQty, afterQty));

        InventoryLog log = new InventoryLog();
        log.setIngredientId(ingredientId);
        log.setChangeType(2);
        log.setChangeQty(qty.negate());
        log.setAfterQty(afterQty);
        log.setRemark(remark);
        inventoryLogMapper.insert(log);

        return R.ok("出库成功");
    }

    /**
     * 库存预警列表
     */
    @GetMapping("/warning")
    public R<List<Ingredient>> warning() {
        List<Ingredient> list = ingredientMapper.selectList(new LambdaQueryWrapper<Ingredient>()
                .apply("stock_qty <= safety_stock")
                .eq(Ingredient::getDeleted, 0));
        return R.ok(list);
    }
}
