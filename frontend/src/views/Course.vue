<template>
  <div class="page-container">
    <div class="page-header">
      <div class="header-left">
        <h2 class="page-title">课程表</h2>
        <div class="week-nav">
          <el-button
            :icon="ArrowLeft"
            circle
            size="small"
            :disabled="currentWeekIndex <= 0"
            @click="prevWeek"
          />
          <span class="week-label" :class="{ 'is-current': isCurrentWeek }">
            第{{ currentWeekIndex + 1 }}周（{{ isCurrentWeek ? '本周' : '非本周' }}）
          </span>
          <el-button
            :icon="ArrowRight"
            circle
            size="small"
            :disabled="currentWeekIndex >= totalWeeks - 1"
            @click="nextWeek"
          />
        </div>
      </div>
      <el-button type="primary" @click="openDialog()" class="btn-glow">
        <el-icon><Plus /></el-icon> 添加课程
      </el-button>
    </div>

    <div class="card timetable-card">
      <div class="timetable">
        <div class="timetable-header">
          <div class="time-col-header">节次</div>
          <div v-for="day in days" :key="day.value" class="day-header" :class="{ today: isToday(day.value) }">
            <span class="day-name">{{ day.label }}</span>
            <span class="day-date">{{ getDayDate(day.value) }}</span>
          </div>
        </div>
        <div class="timetable-body">
          <div class="time-col">
            <div v-for="s in 12" :key="s" class="time-slot">
              <span>{{ s }}</span>
            </div>
          </div>
          <div v-for="day in days" :key="day.value" class="day-col">
            <div
              v-for="s in 12"
              :key="s"
              class="slot-cell"
              :class="{ 'drop-target': dropTarget.day === day.value && dropTarget.section === s }"
              @dragover.prevent="onDragOver($event, day.value, s)"
              @dragenter.prevent="onDragEnter(day.value, s)"
              @dragleave="onDragLeave(day.value, s)"
              @drop="onDrop($event, day.value, s)"
            >
              <template v-for="course in getCoursesForSlot(day.value, s)" :key="course.id">
                <div
                  class="course-block"
                  :class="{ dragging: dragCourseId === course.id }"
                  :style="getCourseStyle(course)"
                  draggable="true"
                  @dragstart="onDragStart($event, course)"
                  @dragend="onDragEnd"
                  @click="openDialog(course)"
                >
                  <div class="course-name">{{ course.courseName }}</div>
                  <div class="course-info">{{ course.location }}</div>
                  <div class="course-info">{{ course.startSection }}-{{ course.endSection }}节</div>
                  <el-button
                    class="delete-btn"
                    size="small"
                    circle
                    type="danger"
                    @click.stop="handleDelete(course.id)"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </div>
              </template>
            </div>
          </div>
        </div>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑课程' : '添加课程'" width="500px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="课程名" prop="courseName">
          <el-input v-model="form.courseName" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="教师">
          <el-input v-model="form.teacher" placeholder="请输入教师姓名" />
        </el-form-item>
        <el-form-item label="地点">
          <el-input v-model="form.location" placeholder="请输入上课地点" />
        </el-form-item>
        <el-form-item label="星期" prop="dayOfWeek">
          <el-select v-model="form.dayOfWeek" placeholder="请选择" style="width: 100%">
            <el-option v-for="d in days" :key="d.value" :label="d.label" :value="d.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始节" prop="startSection">
          <el-input-number v-model="form.startSection" :min="1" :max="12" />
        </el-form-item>
        <el-form-item label="结束节" prop="endSection">
          <el-input-number v-model="form.endSection" :min="1" :max="12" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="form.color" :predefine="predefineColors" />
        </el-form-item>
        <el-form-item label="学期">
          <el-input v-model="form.semester" placeholder="如：2025-2026-1" />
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
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { getCourseList, addCourse, updateCourse, deleteCourse } from '../api/course'
import dayjs from 'dayjs'

const days = [
  { label: '周一', value: 1 },
  { label: '周二', value: 2 },
  { label: '周三', value: 3 },
  { label: '周四', value: 4 },
  { label: '周五', value: 5 },
  { label: '周六', value: 6 },
  { label: '周日', value: 7 },
]

const predefineColors = [
  '#409EFF', '#67C23A', '#E6A23C', '#F56C6C',
  '#909399', '#a78bfa', '#f472b6', '#06b6d4',
  '#8b5cf6', '#ec4899', '#14b8a6', '#f97316',
]

const getSemesterStart = () => {
  const now = dayjs()
  let year = now.year()
  let mar1 = dayjs(`${year}-03-01`)
  if (now.isBefore(mar1)) {
    year -= 1
    mar1 = dayjs(`${year}-03-01`)
  }
  const dow = mar1.day()
  const mondayOffset = dow === 0 ? -6 : 1 - dow
  return mar1.add(mondayOffset, 'day')
}

const getSemesterEnd = () => {
  const now = dayjs()
  let year = now.year()
  let jun30 = dayjs(`${year}-06-30`)
  if (now.isAfter(jun30)) {
    year += 1
    jun30 = dayjs(`${year}-06-30`)
  }
  const dow = jun30.day()
  const sundayOffset = dow === 0 ? 0 : 7 - dow
  return jun30.add(sundayOffset, 'day')
}

const semesterStart = getSemesterStart()
const semesterEnd = getSemesterEnd()
const totalWeeks = Math.ceil(semesterEnd.diff(semesterStart, 'day') / 7)

const getCurrentWeekIndex = () => {
  const now = dayjs()
  if (now.isBefore(semesterStart) || now.isAfter(semesterEnd)) return 0
  return Math.floor(now.diff(semesterStart, 'day') / 7)
}

const currentWeekIndex = ref(getCurrentWeekIndex())

const isCurrentWeek = computed(() => {
  return currentWeekIndex.value === getCurrentWeekIndex()
})

const getWeekMonday = () => {
  return semesterStart.add(currentWeekIndex.value * 7, 'day')
}

const prevWeek = () => {
  if (currentWeekIndex.value > 0) currentWeekIndex.value--
}

const nextWeek = () => {
  if (currentWeekIndex.value < totalWeeks - 1) currentWeekIndex.value++
}

const courses = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()
const dragCourseId = ref(null)
const dragCourseData = ref(null)
const dropTarget = reactive({ day: null, section: null })

const form = reactive({
  courseName: '',
  teacher: '',
  location: '',
  dayOfWeek: 1,
  startSection: 1,
  endSection: 2,
  color: '#409EFF',
  semester: '',
  weekIndex: 0,
})

const rules = {
  courseName: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  dayOfWeek: [{ required: true, message: '请选择星期', trigger: 'change' }],
  startSection: [{ required: true, message: '请输入开始节次', trigger: 'change' }],
  endSection: [{ required: true, message: '请输入结束节次', trigger: 'change' }],
}

const fetchCourses = async () => {
  try {
    const res = await getCourseList(currentWeekIndex.value)
    courses.value = res.data
  } catch (e) {}
}

onMounted(fetchCourses)

watch(currentWeekIndex, fetchCourses)

const getCoursesForSlot = (dayOfWeek, section) => {
  return courses.value.filter(
    (c) => c.dayOfWeek === dayOfWeek && c.startSection === section
  )
}

const getCourseStyle = (course) => {
  const span = course.endSection - course.startSection + 1
  return {
    backgroundColor: course.color || '#409EFF',
    height: `${span * 60 - 4}px`,
    opacity: 0.9,
  }
}

const isToday = (dayOfWeek) => {
  if (!isCurrentWeek.value) return false
  const jsDay = dayjs().day()
  return (jsDay === 0 ? 7 : jsDay) === dayOfWeek
}

const getDayDate = (dayOfWeek) => {
  const monday = getWeekMonday()
  return monday.add(dayOfWeek - 1, 'day').format('MM/DD')
}

const openDialog = (course = null) => {
  if (course) {
    isEdit.value = true
    editId.value = course.id
    Object.assign(form, {
      courseName: course.courseName,
      teacher: course.teacher || '',
      location: course.location || '',
      dayOfWeek: course.dayOfWeek,
      startSection: course.startSection,
      endSection: course.endSection,
      color: course.color || '#409EFF',
      semester: course.semester || '',
      weekIndex: course.weekIndex ?? currentWeekIndex.value,
    })
  } else {
    isEdit.value = false
    editId.value = null
    Object.assign(form, {
      courseName: '',
      teacher: '',
      location: '',
      dayOfWeek: 1,
      startSection: 1,
      endSection: 2,
      color: '#409EFF',
      semester: '',
      weekIndex: currentWeekIndex.value,
    })
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  if (form.endSection < form.startSection) {
    ElMessage.error('结束节次不能小于开始节次')
    return
  }
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateCourse(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await addCourse(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchCourses()
  } catch (e) {} finally {
    submitting.value = false
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该课程吗？', '提示', { type: 'warning' })
    await deleteCourse(id)
    ElMessage.success('删除成功')
    fetchCourses()
  } catch {}
}

const onDragStart = (event, course) => {
  dragCourseId.value = course.id
  dragCourseData.value = { ...course }
  event.dataTransfer.effectAllowed = 'move'
  event.dataTransfer.setData('text/plain', String(course.id))
  event.target.style.opacity = '0.5'
}

const onDragEnd = (event) => {
  event.target.style.opacity = ''
  dragCourseId.value = null
  dragCourseData.value = null
  dropTarget.day = null
  dropTarget.section = null
}

const onDragOver = (event, dayOfWeek, section) => {
  event.dataTransfer.dropEffect = 'move'
}

const onDragEnter = (dayOfWeek, section) => {
  if (!dragCourseData.value) return
  dropTarget.day = dayOfWeek
  dropTarget.section = section
}

const onDragLeave = (dayOfWeek, section) => {
  if (dropTarget.day === dayOfWeek && dropTarget.section === section) {
    dropTarget.day = null
    dropTarget.section = null
  }
}

const onDrop = async (event, dayOfWeek, section) => {
  event.preventDefault()
  dropTarget.day = null
  dropTarget.section = null

  if (!dragCourseData.value) return

  const course = dragCourseData.value
  const span = course.endSection - course.startSection
  const newStart = section
  const newEnd = newStart + span

  if (newEnd > 12) {
    ElMessage.warning('课程超出节次范围，无法放置')
    return
  }

  if (course.dayOfWeek === dayOfWeek && course.startSection === newStart) {
    return
  }

  try {
    await updateCourse(course.id, {
      courseName: course.courseName,
      teacher: course.teacher,
      location: course.location,
      dayOfWeek: dayOfWeek,
      startSection: newStart,
      endSection: newEnd,
      color: course.color,
      semester: course.semester,
      weekIndex: course.weekIndex,
    })
    ElMessage.success('课程已移动')
    fetchCourses()
  } catch (e) {}
}
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.page-header .page-title {
  margin-bottom: 0;
}

.week-nav {
  display: flex;
  align-items: center;
  gap: 12px;
}

.week-label {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-secondary);
  white-space: nowrap;
  padding: 4px 14px;
  border-radius: 20px;
  background: var(--category-count-bg);
  border: 1px solid var(--border-color);
  transition: all 0.3s;
}

.week-label.is-current {
  color: var(--accent);
  background: rgba(64, 158, 255, 0.1);
  border-color: rgba(64, 158, 255, 0.3);
}

.timetable-card {
  padding: 16px;
  overflow-x: auto;
}

.timetable {
  min-width: 800px;
}

.timetable-header {
  display: flex;
  border-bottom: 2px solid var(--border-color);
  padding-bottom: 12px;
  margin-bottom: 4px;
}

.time-col-header {
  width: 60px;
  flex-shrink: 0;
  text-align: center;
  color: var(--text-secondary);
  font-size: 14px;
  font-weight: 600;
}

.day-header {
  flex: 1;
  text-align: center;
  padding: 8px 4px;
  border-radius: 10px;
  transition: var(--transition);
}

.day-header.today {
  background: rgba(64, 158, 255, 0.1);
}

.day-name {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.day-header.today .day-name {
  color: var(--accent);
}

.day-date {
  display: block;
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 2px;
}

.timetable-body {
  display: flex;
}

.time-col {
  width: 60px;
  flex-shrink: 0;
}

.time-slot {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
  font-size: 13px;
  border-right: 1px solid var(--border-color);
}

.day-col {
  flex: 1;
  position: relative;
}

.slot-cell {
  height: 60px;
  border-bottom: 1px solid var(--timetable-line);
  border-right: 1px solid var(--timetable-line-light);
  position: relative;
}

.course-block {
  position: absolute;
  left: 3px;
  right: 3px;
  border-radius: 10px;
  padding: 8px 10px;
  color: #fff;
  cursor: grab;
  z-index: 10;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.course-block:active {
  cursor: grabbing;
}

.course-block.dragging {
  opacity: 0.4;
  transform: scale(0.95);
}

.course-block:hover {
  transform: scale(1.02);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
  z-index: 20;
}

.slot-cell.drop-target {
  background: rgba(64, 158, 255, 0.12);
  border: 1px dashed rgba(64, 158, 255, 0.5);
  border-radius: 6px;
  transition: background 0.2s, border 0.2s;
}

.course-name {
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 2px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.course-info {
  font-size: 11px;
  opacity: 0.85;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.delete-btn {
  position: absolute;
  top: 4px;
  right: 4px;
  opacity: 0;
  transition: opacity 0.3s;
  width: 22px;
  height: 22px;
}

.course-block:hover .delete-btn {
  opacity: 1;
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
:deep(.el-select .el-input__wrapper) {
  background: var(--bg-primary);
  border: 1px solid var(--border-color);
  border-radius: 10px;
  box-shadow: none;
}

:deep(.el-input__wrapper:hover),
:deep(.el-input__wrapper.is-focus) {
  border-color: var(--accent);
}

:deep(.el-input__inner) {
  color: var(--text-primary);
}
</style>
