<template>
  <div class="travel-plan">
    <div class="page-card">
      <div class="page-header">
        <h2 class="page-title">行程规划</h2>
        <el-button type="primary" @click="openEdit(null)">
          <el-icon><Plus /></el-icon> 新建行程
        </el-button>
      </div>

      <el-row :gutter="16">
        <el-col :sm="12" :md="8" v-for="plan in plans" :key="plan.id">
          <div class="plan-card">
            <div class="plan-header">
              <h3>{{ plan.name }}</h3>
              <el-tag size="small" :type="plan.status === 'SAVED' ? 'success' : 'info'">
                {{ plan.status === 'SAVED' ? '已保存' : '草稿' }}
              </el-tag>
            </div>
            <p class="plan-count">{{ plan.items?.length || 0 }} 个行程点</p>
            <div class="plan-items" v-if="plan.items?.length">
              <div class="plan-item" v-for="(item, idx) in plan.items.slice(0, 3)" :key="item.id">
                <span class="item-idx">{{ idx + 1 }}</span>
                <span>{{ item.targetName }}</span>
              </div>
              <p v-if="plan.items.length > 3" class="more">还有 {{ plan.items.length - 3 }} 个...</p>
            </div>
            <div class="plan-actions">
              <el-button text type="primary" size="small" @click="openEdit(plan)">编辑</el-button>
              <el-button text type="danger" size="small" @click="removePlan(plan.id)">删除</el-button>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="!plans.length" description="暂无行程，快去创建一个吧！" />
    </div>

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="editPlan.id ? '编辑行程' : '新建行程'" width="600px">
      <el-form :model="editPlan" label-width="80px">
        <el-form-item label="行程名称">
          <el-input v-model="editPlan.name" placeholder="如：石家庄3日游" />
        </el-form-item>
        <el-form-item label="行程点">
          <div v-for="(item, idx) in editPlan.items" :key="idx" class="edit-item">
            <el-input v-model="item.targetName" placeholder="景点/住宿名称" style="flex:1" />
            <el-date-picker v-model="item.visitDate" type="date" placeholder="日期" value-format="YYYY-MM-DD" style="width:150px" />
            <el-input-number v-model="item.duration" :min="30" :step="30" placeholder="分钟" style="width:120px" />
            <el-button text type="danger" @click="editPlan.items.splice(idx, 1)"><el-icon><Delete /></el-icon></el-button>
          </div>
          <el-button text type="primary" @click="addItem"><el-icon><Plus /></el-icon> 添加行程点</el-button>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="savePlanData">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPlanList, savePlan, deletePlan } from '@/api/plan'

const plans = ref([])
const dialogVisible = ref(false)
const editPlan = reactive({ id: null, name: '', status: 'SAVED', items: [] })

onMounted(() => loadData())

async function loadData() {
  const res = await getPlanList()
  plans.value = res.data || []
}

function openEdit(plan) {
  if (plan) {
    Object.assign(editPlan, { id: plan.id, name: plan.name, status: plan.status, items: [...(plan.items || [])] })
  } else {
    Object.assign(editPlan, { id: null, name: '', status: 'SAVED', items: [] })
  }
  dialogVisible.value = true
}

function addItem() {
  editPlan.items.push({ targetType: 'SCENIC', targetId: 0, targetName: '', visitDate: '', duration: 120, sortOrder: editPlan.items.length })
}

async function savePlanData() {
  if (!editPlan.name.trim()) return ElMessage.warning('请输入行程名称')
  await savePlan(editPlan)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  loadData()
}

async function removePlan(id) {
  await ElMessageBox.confirm('确认删除此行程？', '提示')
  await deletePlan(id)
  ElMessage.success('已删除')
  loadData()
}
</script>

<style scoped>
.plan-card {
  background: #fff; border-radius: 10px; padding: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.06); margin-bottom: 16px;
}
.plan-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.plan-header h3 { font-size: 16px; }
.plan-count { font-size: 13px; color: #909399; margin-bottom: 8px; }
.plan-items { margin-bottom: 8px; }
.plan-item { display: flex; align-items: center; gap: 8px; padding: 4px 0; }
.item-idx {
  width: 20px; height: 20px; background: #1a5276; color: #fff;
  border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 11px;
}
.more { color: #909399; font-size: 12px; margin-top: 4px; }
.plan-actions { display: flex; gap: 8px; justify-content: flex-end; }
.edit-item { display: flex; gap: 8px; align-items: center; margin-bottom: 8px; }
</style>
