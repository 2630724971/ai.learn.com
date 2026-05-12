package com.restaurant.modules.member.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.common.result.R;
import com.restaurant.modules.member.entity.Coupon;
import com.restaurant.modules.member.entity.Member;
import com.restaurant.modules.member.entity.PointsRecord;
import com.restaurant.modules.member.mapper.CouponMapper;
import com.restaurant.modules.member.mapper.MemberMapper;
import com.restaurant.modules.member.mapper.PointsRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 会员管理控制器
 */
@RestController
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberMapper memberMapper;
    private final PointsRecordMapper pointsRecordMapper;
    private final CouponMapper couponMapper;

    @GetMapping("/list")
    public R<Page<Member>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone) {
        Page<Member> page = new Page<>(current, size);
        memberMapper.selectPage(page, new LambdaQueryWrapper<Member>()
                .like(name != null, Member::getName, name)
                .like(phone != null, Member::getPhone, phone)
                .eq(Member::getDeleted, 0)
                .orderByDesc(Member::getCreateTime));
        return R.ok(page);
    }

    @PostMapping
    public R<Void> add(@RequestBody Member member) {
        member.setLevel(1);
        member.setPoints(0);
        member.setBalance(BigDecimal.ZERO);
        member.setTotalConsume(BigDecimal.ZERO);
        member.setStatus(1);
        memberMapper.insert(member);
        return R.ok("添加成功");
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody Member member) {
        member.setId(id);
        memberMapper.updateById(member);
        return R.ok("更新成功");
    }

    @PostMapping("/recharge")
    public R<Void> recharge(@RequestBody Map<String, Object> params) {
        Long memberId = Long.parseLong(params.get("memberId").toString());
        BigDecimal amount = new BigDecimal(params.get("amount").toString());
        Member member = memberMapper.selectById(memberId);
        if (member == null) throw BusinessException.notFound("会员");
        memberMapper.update(null, new LambdaUpdateWrapper<Member>()
                .eq(Member::getId, memberId)
                .set(Member::getBalance, member.getBalance().add(amount)));
        return R.ok("充值成功");
    }

    @GetMapping("/{id}/points")
    public R<List<PointsRecord>> pointsRecords(@PathVariable Long id) {
        List<PointsRecord> list = pointsRecordMapper.selectList(
                new LambdaQueryWrapper<PointsRecord>()
                        .eq(PointsRecord::getMemberId, id)
                        .orderByDesc(PointsRecord::getCreateTime));
        return R.ok(list);
    }

    // ==================== 优惠券接口 ====================

    @GetMapping("/coupon/list")
    public R<List<Coupon>> couponList() {
        return R.ok(couponMapper.selectList(
                new LambdaQueryWrapper<Coupon>().orderByDesc(Coupon::getCreateTime)));
    }

    @PostMapping("/coupon")
    public R<Void> addCoupon(@RequestBody Coupon coupon) {
        coupon.setUsedCount(0);
        couponMapper.insert(coupon);
        return R.ok("创建成功");
    }

    @PutMapping("/coupon/{id}")
    public R<Void> updateCoupon(@PathVariable Long id, @RequestBody Coupon coupon) {
        coupon.setId(id);
        couponMapper.updateById(coupon);
        return R.ok("更新成功");
    }
}
