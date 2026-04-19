<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">每日任务</h2>
      <div class="header-actions">
        <el-date-picker
          v-model="currentDate"
          type="date"
          placeholder="选择日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          @change="fetchTasks"
          class="date-picker"
        />
        <el-button type="primary" @click="openDialog()" class="btn-glow">
          <el-icon><Plus /></el-icon> 添加任务
        </el-button>
      </div>
    </div>

    <div class="task-stats">
      <div class="stat-card card">
        <div class="stat-icon" style="background: rgba(64, 158, 255, 0.15)">
          <el-icon :size="24" color="#409EFF"><List /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ tasks.length }}</div>
          <div class="stat-label">总任务</div>
        </div>
      </div>
      <div class="stat-card card">
        <div class="stat-icon" style="background: rgba(103, 194, 58, 0.15)">
          <el-icon :size="24" color="#67C23A"><CircleCheck /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ completedCount }}</div>
          <div class="stat-label">已完成</div>
        </div>
      </div>
      <div class="stat-card card">
        <div class="stat-icon" style="background: rgba(230, 162, 60, 0.15)">
          <el-icon :size="24" color="#E6A23C"><Clock /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ tasks.length - completedCount }}</div>
          <div class="stat-label">待完成</div>
        </div>
      </div>
    </div>

    <div class="task-list">
      <transition-group name="task-list" tag="div">
        <div
          v-for="task in tasks"
          :key="task.id"
          class="task-item card"
          :class="{ completed: task.status === 1 }"
        >
          <div class="task-left">
            <div
              class="checkbox"
              :class="{ checked: task.status === 1 }"
              @click="handleToggle(task)"
            >
              <el-icon v-if="task.status === 1"><Check /></el-icon>
            </div>
            <div class="task-content">
              <div class="task-title">{{ task.title }}</div>
              <div class="task-meta">
                <el-tag v-if="task.priority === 2" type="danger" size="small" effect="dark">紧急</el-tag>
                <el-tag v-else-if="task.priority === 1" type="warning" size="small" effect="dark">重要</el-tag>
                <el-tag v-else type="info" size="small" effect="dark">普通</el-tag>
                <span v-if="task.startTime" class="task-time">
                  <el-icon><Clock /></el-icon> {{ task.startTime }}
                  <template v-if="task.endTime"> - {{ task.endTime }}</template>
                </span>
              </div>
              <div v-if="task.description" class="task-desc">{{ task.description }}</div>
            </div>
          </div>
          <div class="task-actions">
            <el-button text @click="openDialog(task)" class="action-btn">
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button text @click="handleDelete(task.id)" class="action-btn danger">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </transition-group>

      <div v-if="tasks.length === 0" class="empty-state">
        <el-icon :size="48" color="#3a4a5a"><Document /></el-icon>
        <p>暂无任务，点击上方按钮添加</p>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑任务' : '添加任务'" width="500px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入任务标题" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入任务描述" />
        </el-form-item>
        <el-form-item label="优先级">
          <el-select v-model="form.priority" style="width: 100%">
            <el-option label="普通" :value="0" />
            <el-option label="重要" :value="1" />
            <el-option label="紧急" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="taskDate">
          <el-date-picker v-model="form.taskDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-time-picker v-model="form.startTime" format="HH:mm" value-format="HH:mm" placeholder="开始时间" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-time-picker v-model="form.endTime" format="HH:mm" value-format="HH:mm" placeholder="结束时间" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTaskList, addTask, updateTask, deleteTask, toggleTaskStatus } from '../api/task'
import dayjs from 'dayjs'

const currentDate = ref(dayjs().format('YYYY-MM-DD'))
const tasks = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()

const completedCount = computed(() => tasks.value.filter((t) => t.status === 1).length)

const form = reactive({
  title: '',
  description: '',
  priority: 0,
  taskDate: '',
  startTime: '',
  endTime: '',
})

const rules = {
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  taskDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
}

const fetchTasks = async () => {
  try {
    const res = await getTaskList(currentDate.value)
    tasks.value = res.data
  } catch (e) {}
}

onMounted(fetchTasks)

const openDialog = (task = null) => {
  if (task) {
    isEdit.value = true
    editId.value = task.id
    Object.assign(form, {
      title: task.title,
      description: task.description || '',
      priority: task.priority,
      taskDate: task.taskDate,
      startTime: task.startTime || '',
      endTime: task.endTime || '',
    })
  } else {
    isEdit.value = false
    editId.value = null
    Object.assign(form, {
      title: '',
      description: '',
      priority: 0,
      taskDate: currentDate.value,
      startTime: '',
      endTime: '',
    })
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateTask(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await addTask(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchTasks()
  } catch (e) {} finally {
    submitting.value = false
  }
}

const handleToggle = async (task) => {
  try {
    await toggleTaskStatus(task.id)
    fetchTasks()
  } catch (e) {}
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该任务吗？', '提示', { type: 'warning' })
    await deleteTask(id)
    ElMessage.success('删除成功')
    fetchTasks()
  } catch {}
}
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 12px;
}

.page-header .page-title {
  margin-bottom: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.date-picker {
  width: 180px;
}

.task-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.task-item:hover {
  transform: translateX(4px);
  border-color: var(--accent);
}

.task-item.completed {
  opacity: 0.6;
}

.task-item.completed .task-title {
  text-decoration: line-through;
  color: var(--text-secondary);
}

.task-left {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  flex: 1;
  min-width: 0;
}

.checkbox {
  width: 22px;
  height: 22px;
  border-radius: 6px;
  border: 2px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  flex-shrink: 0;
  margin-top: 2px;
}

.checkbox:hover {
  border-color: var(--accent);
}

.checkbox.checked {
  background: var(--success);
  border-color: var(--success);
  color: #fff;
}

.task-content {
  flex: 1;
  min-width: 0;
}

.task-title {
  font-size: 15px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 6px;
}

.task-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.task-time {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: var(--text-secondary);
}

.task-desc {
  font-size: 13px;
  color: var(--text-secondary);
  margin-top: 6px;
  line-height: 1.5;
}

.task-actions {
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.3s;
}

.task-item:hover .task-actions {
  opacity: 1;
}

.action-btn {
  color: var(--text-secondary);
  font-size: 16px;
}

.action-btn:hover {
  color: var(--accent);
}

.action-btn.danger:hover {
  color: var(--danger);
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-secondary);
}

.empty-state p {
  margin-top: 12px;
  font-size: 14px;
}

.task-list-enter-active,
.task-list-leave-active {
  transition: all 0.4s ease;
}

.task-list-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.task-list-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

:deep(.el-dialog) {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
}

:deep(.el-dialog__header) {
  border-bottom: 1px solid var(--border-color);
  padding: 16px 20px;
}

:deep(.el-dialog__title) {
  color: var(--text-primary);
}

:deep(.el-dialog__body) {
  padding: 20px;
}

:deep(.el-form-item__label) {
  color: var(--text-secondary);
}

:deep(.el-input__wrapper),
:deep(.el-textarea__inner) {
  background: var(--bg-primary);
  border: 1px solid var(--border-color);
  border-radius: 10px;
  box-shadow: none;
  color: var(--text-primary);
}

:deep(.el-input__wrapper:hover),
:deep(.el-input__wrapper.is-focus),
:deep(.el-textarea__inner:hover),
:deep(.el-textarea__inner:focus) {
  border-color: var(--accent);
}

@media (max-width: 768px) {
  .task-stats {
    grid-template-columns: 1fr;
  }
}
</style>
