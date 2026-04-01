<template>
  <div class="menu-page">
    <!-- 操作栏 -->
    <div class="action-bar">
      <el-button v-if="hasPermission('system:menu:add')" type="primary" @click="handleAdd()">
        <el-icon><Plus /></el-icon>新增菜单
      </el-button>
      <el-button @click="toggleExpand">
        <el-icon><Sort /></el-icon>{{ isExpand ? '折叠' : '展开' }}
      </el-button>
      <el-button v-if="hasPermission('system:menu:edit')" type="warning" @click="handleReset">
        <el-icon><RefreshRight /></el-icon>恢复默认
      </el-button>
    </div>
    
    <!-- 表格 -->
    <div class="table-card">
      <el-table
        ref="tableRef"
        :data="tableData"
        v-loading="loading"
        row-key="id"
        :default-expand-all="isExpand"
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="menuName" label="菜单名称" min-width="180" />
        <el-table-column prop="icon" label="图标" width="80">
          <template #default="{ row }">
            <el-icon v-if="isValidIcon(row.icon)"><component :is="row.icon" /></el-icon>
            <span v-else-if="row.icon" class="icon-text">{{ row.icon }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="perms" label="权限标识" min-width="150" />
        <el-table-column prop="path" label="路由路径" min-width="150" />
        <el-table-column prop="menuType" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="getMenuTypeTag(row.menuType)">
              {{ getMenuTypeLabel(row.menuType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="hasPermission('system:menu:add')" type="primary" link @click="handleAdd(row.id)">新增</el-button>
            <el-button v-if="hasPermission('system:menu:edit')" type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="hasPermission('system:menu:delete')" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="menuOptions"
            :props="{ label: 'menuName', value: 'id', children: 'children' }"
            check-strictly
            placeholder="选择上级菜单"
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio label="M">目录</el-radio>
            <el-radio label="C">菜单</el-radio>
            <el-radio label="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="路由路径" prop="path" v-if="form.menuType !== 'F'">
          <el-input v-model="form.path" placeholder="请输入路由路径" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component" v-if="form.menuType === 'C'">
          <el-input v-model="form.component" placeholder="请输入组件路径" />
        </el-form-item>
        <el-form-item label="权限标识" prop="perms">
          <el-input v-model="form.perms" placeholder="请输入权限标识" />
        </el-form-item>
        <el-form-item label="图标" prop="icon" v-if="form.menuType !== 'F'">
          <el-input v-model="form.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">正常</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import request from '@/api/request'
import { useUserStore } from '@/stores/user'
import { hasPermission } from '@/utils/permission'

interface Menu {
  id: number
  menuName: string
  parentId: number
  path: string
  component: string
  perms: string
  icon: string
  menuType: string
  sort: number
  visible: number
  status: number
  children?: Menu[]
}

const userStore = useUserStore()

const loading = ref(false)
const submitLoading = ref(false)
const tableData = ref<Menu[]>([])
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const tableRef = ref()
const isExpand = ref(true)

const form = reactive({
  id: undefined as number | undefined,
  menuName: '',
  parentId: 0,
  path: '',
  component: '',
  perms: '',
  icon: '',
  menuType: 'M',
  sort: 0,
  visible: 1,
  status: 1
})

const dialogTitle = computed(() => form.id ? '编辑菜单' : '新增菜单')

const menuOptions = computed(() => {
  return [{ id: 0, menuName: '根目录', children: tableData.value }]
})

const rules: FormRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

const getMenuTypeLabel = (type: string) => {
  const map: Record<string, string> = { M: '目录', C: '菜单', F: '按钮' }
  return map[type] || type
}

const getMenuTypeTag = (type: string) => {
  const map: Record<string, string> = { M: '', C: 'success', F: 'warning' }
  return map[type] || ''
}

// 验证图标名称是否为有效的 Element Plus 图标（首字母大写的驼峰命名）
const isValidIcon = (icon: string) => {
  if (!icon) return false
  // Element Plus 图标是首字母大写的驼峰命名，如 Setting, User, Menu 等
  return /^[A-Z][a-zA-Z]*$/.test(icon)
}

const fetchData = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/menu/tree')
    tableData.value = res
  } finally {
    loading.value = false
  }
}

const toggleExpand = () => {
  isExpand.value = !isExpand.value
  // 遍历所有行并切换展开状态
  const toggleRows = (rows: Menu[]) => {
    rows.forEach(row => {
      if (row.children && row.children.length > 0) {
        tableRef.value?.toggleRowExpansion(row, isExpand.value)
        toggleRows(row.children)
      }
    })
  }
  toggleRows(tableData.value)
}

const handleAdd = (parentId?: number) => {
  Object.assign(form, {
    id: undefined,
    menuName: '',
    parentId: parentId || 0,
    path: '',
    component: '',
    perms: '',
    icon: '',
    menuType: 'M',
    sort: 0,
    visible: 1,
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row: Menu) => {
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

const handleDelete = async (row: Menu) => {
  try {
    await ElMessageBox.confirm(`确定要删除菜单 "${row.menuName}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.delete(`/menu/${row.id}`)
    ElMessage.success('删除成功')
    // 先刷新表格数据
    tableData.value = []
    await fetchData()
    // 刷新用户信息以更新左侧菜单
    await userStore.getUserInfo()
  } catch {
    // 取消
  }
}

const handleReset = async () => {
  try {
    await ElMessageBox.confirm('确定要恢复默认菜单数据吗？这将重置所有菜单配置！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    loading.value = true
    await request.post('/menu/reset')
    ElMessage.success('菜单数据已恢复')
    tableData.value = []
    await fetchData()
    await userStore.getUserInfo()
  } catch {
    // 取消
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      if (form.id) {
        await request.put(`/menu/${form.id}`, form)
        ElMessage.success('更新成功')
      } else {
        await request.post('/menu', form)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      // 先清空再刷新，确保响应式更新
      tableData.value = []
      await fetchData()
      // 刷新用户信息以更新左侧菜单
      await userStore.getUserInfo()
    } finally {
      submitLoading.value = false
    }
  })
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.menu-page {
  display: flex;
  flex-direction: column;
  gap: $spacing-md;
}

.action-bar {
  display: flex;
  gap: $spacing-sm;
}

.table-card {
  background: $bg-card;
  border: 1px solid $border-color;
  border-radius: $radius-lg;
  padding: $spacing-md;
}

.icon-text {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
</style>
