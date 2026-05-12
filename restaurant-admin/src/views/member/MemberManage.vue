<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">会员管理</h2>
      <p class="page-desc">管理会员信息、积分和优惠券</p>
    </div>

    <el-tabs v-model="activeTab" class="member-tabs">
      <!-- 会员列表 -->
      <el-tab-pane label="会员列表" name="list">
        <div class="card toolbar">
          <div class="flex gap-12">
            <el-input v-model="searchName" placeholder="姓名/手机号" :prefix-icon="Search"
              clearable style="width: 200px" @keyup.enter="loadMembers" />
            <el-button @click="loadMembers">搜索</el-button>
          </div>
          <el-button type="primary" :icon="Plus" @click="openMemberDialog()">添加会员</el-button>
        </div>

        <div class="card" style="margin-top: 12px">
          <el-table :data="members" v-loading="loading" stripe>
            <el-table-column label="会员信息" min-width="160">
              <template #default="{ row }">
                <div class="member-info">
                  <el-avatar :size="36" class="member-avatar" :style="{ background: getLevelColor(row.level) }">
                    {{ row.name?.charAt(0) }}
                  </el-avatar>
                  <div>
                    <div class="member-name">{{ row.name }}</div>
                    <div class="member-phone">{{ row.phone }}</div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="会员等级" width="110" align="center">
              <template #default="{ row }">
                <el-tag :color="getLevelColor(row.level)" style="border: none" effect="dark" size="small">
                  {{ getLevelName(row.level) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="points" label="积分" width="90" align="center" />
            <el-table-column label="余额" width="100">
              <template #default="{ row }">
                <span class="balance">¥{{ row.balance }}</span>
              </template>
            </el-table-column>
            <el-table-column label="累计消费" width="110">
              <template #default="{ row }">
                <span>¥{{ row.totalConsume }}</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="80" align="center">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '正常' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button text type="primary" size="small" @click="openMemberDialog(row)">编辑</el-button>
                <el-button text type="warning" size="small" @click="openRechargeDialog(row)">充值</el-button>
                <el-button text size="small" @click="viewPoints(row)">积分记录</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="pagination.current"
              v-model:page-size="pagination.size"
              :total="pagination.total"
              layout="total, prev, pager, next"
              @change="loadMembers"
            />
          </div>
        </div>
      </el-tab-pane>

      <!-- 优惠券管理 -->
      <el-tab-pane label="优惠券管理" name="coupon">
        <div class="card toolbar">
          <span>共 {{ coupons.length }} 张优惠券</span>
          <el-button type="primary" :icon="Plus" @click="openCouponDialog()">创建优惠券</el-button>
        </div>

        <div class="coupons-grid" style="margin-top: 12px">
          <div v-for="coupon in coupons" :key="coupon.id" class="coupon-card">
            <div class="coupon-left">
              <div class="coupon-value">
                <template v-if="coupon.type === 2">
                  <span class="cv-num">{{ coupon.value * 10 }}</span>
                  <span class="cv-unit">折</span>
                </template>
                <template v-else>
                  <span class="cv-prefix">¥</span>
                  <span class="cv-num">{{ coupon.value }}</span>
                </template>
              </div>
              <div class="coupon-condition">满{{ coupon.minAmount }}元可用</div>
            </div>
            <div class="coupon-right">
              <div class="coupon-name">{{ coupon.name }}</div>
              <div class="coupon-meta">
                <el-tag :type="coupon.status === 1 ? 'success' : 'info'" size="small">
                  {{ coupon.status === 1 ? '有效' : '已失效' }}
                </el-tag>
                <span>{{ coupon.usedCount }}/{{ coupon.totalCount }}</span>
              </div>
              <div class="coupon-date" v-if="coupon.endTime">
                有效期至 {{ formatDate(coupon.endTime) }}
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 会员编辑弹窗 -->
    <el-dialog v-model="memberDialogVisible" :title="editingMember?.id ? '编辑会员' : '添加会员'" width="440px">
      <el-form :model="memberForm" label-width="80px">
        <el-form-item label="姓名" required>
          <el-input v-model="memberForm.name" placeholder="会员姓名" />
        </el-form-item>
        <el-form-item label="手机号" required>
          <el-input v-model="memberForm.phone" placeholder="手机号" />
        </el-form-item>
        <el-form-item label="会员等级">
          <el-select v-model="memberForm.level" style="width: 100%">
            <el-option label="普通会员" :value="1" />
            <el-option label="银卡会员" :value="2" />
            <el-option label="金卡会员" :value="3" />
            <el-option label="钻石会员" :value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="memberDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveMember" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 充值弹窗 -->
    <el-dialog v-model="rechargeDialogVisible" title="会员充值" width="360px">
      <div class="recharge-member">
        <el-avatar :size="48" :style="{ background: getLevelColor(rechargingMember?.level) }">
          {{ rechargingMember?.name?.charAt(0) }}
        </el-avatar>
        <div>
          <div class="rm-name">{{ rechargingMember?.name }}</div>
          <div class="rm-balance">当前余额：¥{{ rechargingMember?.balance }}</div>
        </div>
      </div>
      <el-form label-width="80px" style="margin-top: 20px">
        <el-form-item label="充值金额">
          <el-input-number v-model="rechargeAmount" :min="1" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rechargeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmRecharge" :loading="saveLoading">确认充值</el-button>
      </template>
    </el-dialog>

    <!-- 积分记录弹窗 -->
    <el-dialog v-model="pointsDialogVisible" :title="`${currentMember?.name} 的积分记录`" width="500px">
      <el-table :data="pointsRecords" max-height="350">
        <el-table-column prop="createTime" label="时间" width="150">
          <template #default="{ row }">{{ formatDate(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="变动类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.changePoints > 0 ? 'success' : 'danger'" size="small">
              {{ ['','消费获取','兑换消耗','手动调整','充值赠送'][row.changeType] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="变动积分">
          <template #default="{ row }">
            <span :class="row.changePoints > 0 ? 'text-success' : 'text-danger'">
              {{ row.changePoints > 0 ? '+' : '' }}{{ row.changePoints }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="afterPoints" label="剩余积分" />
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </el-dialog>

    <!-- 优惠券弹窗 -->
    <el-dialog v-model="couponDialogVisible" title="创建优惠券" width="480px">
      <el-form :model="couponForm" label-width="90px">
        <el-form-item label="券名称" required>
          <el-input v-model="couponForm.name" placeholder="优惠券名称" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-radio-group v-model="couponForm.type">
            <el-radio :label="1">满减券</el-radio>
            <el-radio :label="2">折扣券</el-radio>
            <el-radio :label="3">无门槛券</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="面值/折扣">
          <el-input-number v-model="couponForm.value" :min="0" :precision="2" />
          <span style="margin-left: 8px; color: #909399">
            {{ couponForm.type === 2 ? '（如0.9代表九折）' : '元' }}
          </span>
        </el-form-item>
        <el-form-item label="使用门槛">
          <el-input-number v-model="couponForm.minAmount" :min="0" :precision="2" />
          <span style="margin-left: 8px; color: #909399">元</span>
        </el-form-item>
        <el-form-item label="发放数量">
          <el-input-number v-model="couponForm.totalCount" :min="1" :max="9999" />
        </el-form-item>
        <el-form-item label="有效期">
          <el-date-picker v-model="couponForm.dateRange" type="datetimerange"
            start-placeholder="开始时间" end-placeholder="结束时间" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="couponDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCoupon" :loading="saveLoading">创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { memberApi } from '@/api/member'
import dayjs from 'dayjs'

const loading = ref(false)
const saveLoading = ref(false)
const activeTab = ref('list')
const members = ref([])
const coupons = ref([])
const searchName = ref('')
const pagination = reactive({ current: 1, size: 10, total: 0 })

const memberDialogVisible = ref(false)
const editingMember = ref(null)
const memberForm = reactive({ name: '', phone: '', level: 1 })

const rechargeDialogVisible = ref(false)
const rechargingMember = ref(null)
const rechargeAmount = ref(100)

const pointsDialogVisible = ref(false)
const currentMember = ref(null)
const pointsRecords = ref([])

const couponDialogVisible = ref(false)
const couponForm = reactive({ name: '', type: 1, value: 0, minAmount: 0, totalCount: 100, dateRange: null })

const getLevelName = (l) => ['','普通会员','银卡会员','金卡会员','钻石会员'][l] || ''
const getLevelColor = (l) => ['','#909399','#C0C4CC','#E6A23C','#F56C6C'][l] || '#909399'
const formatDate = (t) => t ? dayjs(t).format('YYYY-MM-DD HH:mm') : '-'

const loadMembers = async () => {
  loading.value = true
  try {
    const res = await memberApi.list({
      current: pagination.current,
      size: pagination.size,
      name: searchName.value || undefined
    })
    members.value = res.records || []
    pagination.total = res.total || 0
  } finally {
    loading.value = false
  }
}

const loadCoupons = async () => {
  coupons.value = await memberApi.couponList() || []
}

const openMemberDialog = (member = null) => {
  editingMember.value = member
  Object.assign(memberForm, member ? { name: member.name, phone: member.phone, level: member.level } : { name: '', phone: '', level: 1 })
  memberDialogVisible.value = true
}

const saveMember = async () => {
  saveLoading.value = true
  try {
    if (editingMember.value?.id) {
      await memberApi.update(editingMember.value.id, memberForm)
    } else {
      await memberApi.add(memberForm)
    }
    ElMessage.success('保存成功')
    memberDialogVisible.value = false
    await loadMembers()
  } finally {
    saveLoading.value = false
  }
}

const openRechargeDialog = (member) => {
  rechargingMember.value = member
  rechargeAmount.value = 100
  rechargeDialogVisible.value = true
}

const confirmRecharge = async () => {
  saveLoading.value = true
  try {
    await memberApi.recharge({ memberId: rechargingMember.value.id, amount: rechargeAmount.value })
    ElMessage.success('充值成功')
    rechargeDialogVisible.value = false
    await loadMembers()
  } finally {
    saveLoading.value = false
  }
}

const viewPoints = async (member) => {
  currentMember.value = member
  pointsRecords.value = await memberApi.pointsRecords(member.id) || []
  pointsDialogVisible.value = true
}

const openCouponDialog = () => {
  Object.assign(couponForm, { name: '', type: 1, value: 0, minAmount: 0, totalCount: 100, dateRange: null })
  couponDialogVisible.value = true
}

const saveCoupon = async () => {
  saveLoading.value = true
  try {
    const data = {
      ...couponForm,
      startTime: couponForm.dateRange?.[0],
      endTime: couponForm.dateRange?.[1],
      status: 1
    }
    await memberApi.addCoupon(data)
    ElMessage.success('创建成功')
    couponDialogVisible.value = false
    await loadCoupons()
  } finally {
    saveLoading.value = false
  }
}

onMounted(() => {
  loadMembers()
  loadCoupons()
})
</script>

<style scoped lang="scss">
.member-tabs {
  :deep(.el-tabs__nav-wrap) { padding: 0 4px; }
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
}

.member-info { display: flex; align-items: center; gap: 10px; }
.member-avatar { font-weight: 700; font-size: 14px; color: white; }
.member-name { font-size: 14px; font-weight: 500; }
.member-phone { font-size: 12px; color: #909399; }
.balance { color: #FF6B35; font-weight: 600; }

.coupons-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 14px;
}

.coupon-card {
  display: flex;
  background: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  border: 1px solid #EBEEF5;
  transition: all 0.2s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(0,0,0,0.12);
  }
}

.coupon-left {
  width: 100px;
  background: linear-gradient(135deg, #FF6B35, #E55A25);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px 8px;
  color: white;
  flex-shrink: 0;
}

.coupon-value {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.cv-prefix { font-size: 14px; }
.cv-num { font-size: 28px; font-weight: 800; }
.cv-unit { font-size: 14px; }
.coupon-condition { font-size: 11px; color: rgba(255,255,255,0.8); margin-top: 4px; text-align: center; }

.coupon-right {
  flex: 1;
  padding: 14px 16px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 6px;
}

.coupon-name { font-weight: 600; color: #303133; }
.coupon-meta { display: flex; align-items: center; gap: 8px; }
.coupon-date { font-size: 12px; color: #909399; }

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.recharge-member {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  background: #F5F6F8;
  border-radius: 8px;
}

.rm-name { font-weight: 600; margin-bottom: 4px; }
.rm-balance { font-size: 13px; color: #909399; }
</style>
