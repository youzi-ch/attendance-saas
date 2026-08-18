<template>
  <div class="org">
    <!-- 部门架构 -->
    <AppCard class="org__dept" title="部门架构">
      <template #header>
        <div class="card-head">
          <span>部门架构</span>
          <AppButton v-if="isAdmin" type="primary" @click="openAddRootDept">
            <el-icon><Plus /></el-icon> 添加部门
          </AppButton>
        </div>
      </template>

      <div v-if="deptTree.length" class="dept-toolbar" v-show="isAdmin">
        <AppButton type="secondary" :disabled="!selectedDept" @click="openAddSubDept">添加子部门</AppButton>
        <AppButton type="secondary" :disabled="!selectedDept" @click="openEditDept">编辑</AppButton>
        <AppButton type="danger" :disabled="!selectedDept" @click="confirmDeleteDept">删除</AppButton>
      </div>

      <el-tree
        v-if="deptTree.length"
        ref="deptTreeRef"
        class="dept-tree"
        :data="deptTree"
        node-key="id"
        :props="{ label: 'name' }"
        default-expand-all
        highlight-current
        @current-change="onDeptCurrentChange"
      >
        <template #default="{ data }">
          <span class="dept-node">
            <span class="dept-node__name">{{ data.name }}</span>
            <span v-if="data.leaderName" class="dept-node__leader">{{ data.leaderName }}</span>
          </span>
        </template>
      </el-tree>
      <el-empty v-else description="暂无部门，点击「添加部门」创建根部门" />
    </AppCard>

    <!-- 员工列表 -->
    <AppCard class="org__emp" title="员工列表">
      <template #header>
        <div class="card-head">
          <span>员工列表</span>
          <AppButton v-if="isAdmin" type="primary" @click="openAddEmp">
            <el-icon><Plus /></el-icon> 添加员工
          </AppButton>
        </div>
      </template>

      <div class="emp-filter">
        <el-select v-model="filterDeptId" placeholder="全部部门" clearable @change="onSearch" style="width: 180px">
          <el-option v-for="d in flatDepts" :key="d.id" :label="d.name" :value="d.id" />
        </el-select>
        <el-input v-model="keyword" placeholder="搜索姓名 / 手机号" clearable style="width: 220px" @keyup.enter="onSearch" @clear="onSearch" />
        <AppButton type="secondary" @click="onSearch"><el-icon><Search /></el-icon> 查询</AppButton>
        <AppButton type="ghost" @click="loadEmployees"><el-icon><RefreshRight /></el-icon> 刷新</AppButton>
      </div>

      <el-table v-loading="loading" :data="employees" class="emp-table" row-key="id">
        <el-table-column prop="name" label="姓名" min-width="100" />
        <el-table-column label="部门" min-width="120">
          <template #default="{ row }">{{ row.deptName || '—' }}</template>
        </el-table-column>
        <el-table-column label="角色" min-width="90">
          <template #default="{ row }"><el-tag size="small" :type="roleTag(row.role)">{{ roleLabel(row.role) }}</el-tag></template>
        </el-table-column>
        <el-table-column label="直属主管" min-width="100">
          <template #default="{ row }">{{ row.leaderName || '—' }}</template>
        </el-table-column>
        <el-table-column label="状态" min-width="90">
          <template #default="{ row }">
            <StatusPill :status="row.status === 'ACTIVE' ? 'normal' : 'disabled'" :label="row.status === 'ACTIVE' ? '在职' : '离职'" />
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="150" v-if="isAdmin">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEditEmp(row)">编辑</el-button>
            <el-button link type="danger" @click="toggleStatus(row)">
              {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
        <template #empty><el-empty description="暂无员工" /></template>
      </el-table>

      <el-pagination
        class="emp-pager"
        layout="total, prev, pager, next"
        :total="total"
        :page-size="size"
        :current-page="page"
        @current-change="onPageChange"
      />
    </AppCard>

    <!-- 部门弹窗 -->
    <el-dialog v-model="deptDialog.visible" :title="deptDialog.editing ? '编辑部门' : '添加部门'" width="420px">
      <el-form label-width="80px">
        <el-form-item label="部门名称" required>
          <el-input v-model="deptDialog.form.name" placeholder="如 研发部" />
        </el-form-item>
        <el-form-item label="上级部门">
          <el-select v-model="deptDialog.form.parentId" placeholder="不选择则为根部门" clearable style="width: 100%">
            <el-option v-for="d in deptParentOptions" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="deptDialog.form.leaderId" placeholder="选择主管 / 管理员" clearable style="width: 100%">
            <el-option v-for="l in leaders" :key="l.id" :label="l.name + '（' + roleLabel(l.role) + '）'" :value="l.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <AppButton type="ghost" @click="deptDialog.visible = false">取消</AppButton>
        <AppButton type="primary" @click="submitDept">保存</AppButton>
      </template>
    </el-dialog>

    <!-- 员工弹窗 -->
    <el-dialog v-model="empDialog.visible" :title="empDialog.editing ? '编辑员工' : '添加员工'" width="460px">
      <el-form label-width="80px">
        <el-form-item label="姓名" required>
          <el-input v-model="empDialog.form.name" placeholder="员工姓名" />
        </el-form-item>
        <el-form-item label="手机号" required>
          <el-input v-model="empDialog.form.phone" placeholder="11 位手机号" :disabled="empDialog.editing" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="empDialog.form.deptId" placeholder="选择部门" clearable style="width: 100%">
            <el-option v-for="d in flatDepts" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="empDialog.form.role" style="width: 100%">
            <el-option v-for="r in roleOptions" :key="r.value" :label="r.label" :value="r.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="直属主管">
          <el-select v-model="empDialog.form.leaderId" placeholder="选择主管 / 管理员" clearable style="width: 100%">
            <el-option v-for="l in leaders" :key="l.id" :label="l.name + '（' + roleLabel(l.role) + '）'" :value="l.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="初始密码" v-if="!empDialog.editing">
          <el-input v-model="empDialog.form.password" placeholder="留空则默认手机号后 6 位" />
        </el-form-item>
      </el-form>
      <template #footer>
        <AppButton type="ghost" @click="empDialog.visible = false">取消</AppButton>
        <AppButton type="primary" @click="submitEmp">保存</AppButton>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, RefreshRight } from '@element-plus/icons-vue'
import AppCard from '@/components/AppCard.vue'
import AppButton from '@/components/AppButton.vue'
import StatusPill from '@/components/StatusPill.vue'
import { useUserStore } from '@/store/user'
import {
  getDeptTree, createDept, updateDept, deleteDept,
  getEmployees, getLeaders, createEmployee, updateEmployee
} from '@/api/organization'

const user = useUserStore()
const isAdmin = computed(() => user.role === 'ADMIN')

const loading = ref(false)
const deptTree = ref([])
const deptTreeRef = ref(null)
const selectedDept = ref(null)
const leaders = ref([])

const employees = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(10)
const filterDeptId = ref(null)
const keyword = ref('')

const roleOptions = [
  { value: 'STAFF', label: '员工' },
  { value: 'LEAD', label: '主管' },
  { value: 'ADMIN', label: '管理员' }
]
const roleLabel = (r) => roleOptions.find(o => o.value === r)?.label || r
const roleTag = (r) => (r === 'ADMIN' ? 'warning' : r === 'LEAD' ? 'success' : 'info')

const flatDepts = computed(() => {
  const out = []
  const walk = (list) => list.forEach(d => { out.push(d); if (d.children?.length) walk(d.children) })
  walk(deptTree.value)
  return out
})
// 部门弹窗的上级可选项：编辑时排除自身
const deptParentOptions = computed(() =>
  flatDepts.value.filter(d => !(deptDialog.editing && d.id === deptDialog.id))
)

const deptDialog = reactive({ visible: false, editing: false, id: null, form: { name: '', parentId: null, leaderId: null } })
const empDialog = reactive({ visible: false, editing: false, id: null, form: { name: '', phone: '', deptId: null, role: 'STAFF', leaderId: null, password: '' } })

onMounted(loadAll)

async function loadAll() {
  await Promise.all([loadTree(), loadLeaders()])
  await loadEmployees()
}
async function loadTree() {
  deptTree.value = await getDeptTree()
}
async function loadLeaders() {
  leaders.value = await getLeaders()
}
async function loadEmployees() {
  loading.value = true
  try {
    const res = await getEmployees({ deptId: filterDeptId.value, keyword: keyword.value, page: page.value, size: size.value })
    employees.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

function onDeptCurrentChange(data) {
  selectedDept.value = data
}
function onSearch() {
  page.value = 1
  loadEmployees()
}
function onPageChange(p) {
  page.value = p
  loadEmployees()
}

// ---- 部门 ----
function openAddRootDept() {
  Object.assign(deptDialog, { visible: true, editing: false, id: null, form: { name: '', parentId: null, leaderId: null } })
}
function openAddSubDept() {
  if (!selectedDept.value) return
  Object.assign(deptDialog, { visible: true, editing: false, id: null, form: { name: '', parentId: selectedDept.value.id, leaderId: null } })
}
function openEditDept() {
  if (!selectedDept.value) return
  Object.assign(deptDialog, {
    visible: true, editing: true, id: selectedDept.value.id,
    form: { name: selectedDept.value.name, parentId: selectedDept.value.parentId, leaderId: selectedDept.value.leaderId }
  })
}
async function submitDept() {
  if (!deptDialog.form.name?.trim()) return ElMessage.warning('请输入部门名称')
  const payload = {
    name: deptDialog.form.name.trim(),
    parentId: deptDialog.form.parentId || null,
    leaderId: deptDialog.form.leaderId || null
  }
  if (deptDialog.editing) await updateDept(deptDialog.id, payload)
  else await createDept(payload)
  ElMessage.success('已保存')
  deptDialog.visible = false
  await loadTree()
}
function confirmDeleteDept() {
  if (!selectedDept.value) return
  ElMessageBox.confirm(`确认删除部门「${selectedDept.value.name}」？需先移除其子部门与在职员工。`, '删除确认', {
    type: 'warning'
  }).then(async () => {
    await deleteDept(selectedDept.value.id)
    ElMessage.success('已删除')
    selectedDept.value = null
    if (filterDeptId.value === selectedDept.value?.id) filterDeptId.value = null
    await loadTree()
    await loadEmployees()
  }).catch(() => {})
}

// ---- 员工 ----
function openAddEmp() {
  Object.assign(empDialog, {
    visible: true, editing: false, id: null,
    form: { name: '', phone: '', deptId: filterDeptId.value, role: 'STAFF', leaderId: null, password: '' }
  })
}
function openEditEmp(row) {
  Object.assign(empDialog, {
    visible: true, editing: true, id: row.id,
    form: { name: row.name, phone: row.phone, deptId: row.deptId, role: row.role, leaderId: row.leaderId, password: '' }
  })
}
async function submitEmp() {
  const f = empDialog.form
  if (!f.name?.trim()) return ElMessage.warning('请输入姓名')
  if (!/^1[3-9]\d{9}$/.test(f.phone)) return ElMessage.warning('手机号格式不正确')
  const payload = {
    name: f.name.trim(),
    phone: f.phone,
    deptId: f.deptId || null,
    role: f.role,
    leaderId: f.leaderId || null
  }
  if (empDialog.editing) await updateEmployee(empDialog.id, payload)
  else {
    if (f.password?.trim()) payload.password = f.password.trim()
    await createEmployee(payload)
  }
  ElMessage.success('已保存')
  empDialog.visible = false
  await loadEmployees()
}
async function toggleStatus(row) {
  const next = row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
  await updateEmployee(row.id, { name: row.name, phone: row.phone, status: next })
  ElMessage.success(next === 'ACTIVE' ? '已启用' : '已禁用')
  await loadEmployees()
}
</script>

<style scoped>
.org { display: grid; grid-template-columns: 340px 1fr; gap: 16px; align-items: start; }
.card-head { display: flex; align-items: center; justify-content: space-between; width: 100%; }
.org__dept :deep(.app-card__body) { padding-top: 12px; }

.dept-toolbar { display: flex; gap: 8px; margin-bottom: 12px; }
.dept-tree { font-size: 14px; }
.dept-node { display: inline-flex; align-items: center; gap: 8px; }
.dept-node__leader { font-size: 12px; color: var(--text-3); background: var(--bg); padding: 1px 8px; border-radius: var(--radius-pill); }

.emp-filter { display: flex; gap: 10px; margin-bottom: 14px; flex-wrap: wrap; }
.emp-table { width: 100%; }
.emp-pager { margin-top: 14px; justify-content: flex-end; }

:deep(.el-button.is-link) { font-size: 13px; }
</style>
