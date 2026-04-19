<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">学习笔记</h2>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索笔记..."
          prefix-icon="Search"
          clearable
          class="search-input"
          @input="handleSearch"
        />
        <el-select v-model="filterCategory" placeholder="全部分类" clearable class="category-filter" @change="fetchNotes">
          <el-option label="全部" value="全部" />
          <el-option v-for="c in allCategories" :key="c" :label="c" :value="c" />
        </el-select>
        <el-button type="primary" @click="openDialog()" class="btn-glow">
          <el-icon><Plus /></el-icon> 新建笔记
        </el-button>
      </div>
    </div>

    <div class="note-stats">
      <div class="stat-card card">
        <div class="stat-icon" style="background: rgba(64, 158, 255, 0.15)">
          <el-icon :size="24" color="#409EFF"><Document /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ notes.length }}</div>
          <div class="stat-label">全部笔记</div>
        </div>
      </div>
      <div class="stat-card card">
        <div class="stat-icon" style="background: rgba(103, 194, 58, 0.15)">
          <el-icon :size="24" color="#67C23A"><FolderOpened /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ allCategories.length }}</div>
          <div class="stat-label">分类数</div>
        </div>
      </div>
      <div class="stat-card card">
        <div class="stat-icon" style="background: rgba(230, 162, 60, 0.15)">
          <el-icon :size="24" color="#E6A23C"><Clock /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ recentCount }}</div>
          <div class="stat-label">近7天新增</div>
        </div>
      </div>
    </div>

    <div class="note-grid" v-if="notes.length > 0">
      <transition-group name="note-card">
        <div
          v-for="note in notes"
          :key="note.id"
          class="note-card card"
          @click="openPreview(note)"
        >
          <div class="note-thumb" v-if="getFirstImage(note.content)">
            <img :src="getFirstImage(note.content)" alt="" />
          </div>
          <div class="note-card-body">
            <div class="note-card-header">
              <span class="note-category-tag" :style="{ background: getCategoryColor(note.category) }">
                {{ note.category || '未分类' }}
              </span>
              <div class="note-card-actions" @click.stop>
                <el-button text size="small" @click="openDialog(note)">
                  <el-icon><Edit /></el-icon>
                </el-button>
                <el-button text size="small" type="danger" @click="handleDelete(note.id, note.title)">
                  <el-icon><Delete /></el-icon>
                </el-button>
              </div>
            </div>
            <h3 class="note-title">{{ note.title }}</h3>
            <p class="note-excerpt">{{ getExcerpt(note.content) }}</p>
            <div class="note-footer">
              <div class="note-tags" v-if="note.tags">
                <span v-for="tag in parseTags(note.tags)" :key="tag" class="note-tag">#{{ tag }}</span>
              </div>
              <span class="note-time">{{ formatTime(note.updateTime || note.createTime) }}</span>
            </div>
          </div>
        </div>
      </transition-group>
    </div>

    <div v-else class="empty-state">
      <el-icon :size="56" color="var(--text-secondary)"><Notebook /></el-icon>
      <p>还没有笔记，点击右上角新建吧</p>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑笔记' : '新建笔记'"
      width="920px"
      :close-on-click-modal="false"
      class="note-dialog"
      top="5vh"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="70px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="输入笔记标题" maxlength="200" />
        </el-form-item>
        <div class="form-row">
          <el-form-item label="分类" prop="category" class="form-row-item">
            <el-select v-model="form.category" placeholder="选择分类" style="width: 100%" allow-create filterable>
              <el-option v-for="c in presetCategories" :key="c" :label="c" :value="c" />
            </el-select>
          </el-form-item>
          <el-form-item label="标签" class="form-row-item">
            <el-select
              v-model="formTagList"
              multiple
              filterable
              allow-create
              default-first-option
              placeholder="输入标签后回车"
              style="width: 100%"
            >
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="内容" prop="content">
          <div class="md-editor-wrap">
            <MdEditor
              v-model="form.content"
              :theme="editorTheme"
              :onUploadImg="handleUploadImg"
              placeholder="开始记录你的学习笔记，支持 Markdown 语法..."
              :toolbarsExclude="['github', 'htmlPreview', 'catalog']"
              :style="{ height: '420px' }"
            />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="previewVisible"
      :title="previewNote?.title"
      width="780px"
      class="note-dialog preview-dialog"
      top="5vh"
    >
      <div class="preview-meta">
        <span class="note-category-tag" :style="{ background: getCategoryColor(previewNote?.category) }">
          {{ previewNote?.category || '未分类' }}
        </span>
        <span class="preview-time">{{ formatTime(previewNote?.updateTime || previewNote?.createTime) }}</span>
      </div>
      <div class="preview-tags" v-if="previewNote?.tags">
        <span v-for="tag in parseTags(previewNote.tags)" :key="tag" class="note-tag">#{{ tag }}</span>
      </div>
      <div class="preview-content-wrap">
        <MdPreview :modelValue="previewNote?.content || ''" :theme="editorTheme" />
      </div>
      <template #footer>
        <el-button @click="openDialog(previewNote); previewVisible = false">
          <el-icon><Edit /></el-icon> 编辑
        </el-button>
        <el-button @click="previewVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNoteList, addNote, updateNote, deleteNote } from '../api/note'
import { MdEditor, MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import request from '../utils/request'
import dayjs from 'dayjs'
import { useThemeStore } from '../store/theme'

const themeStore = useThemeStore()

const editorTheme = computed(() => themeStore.theme)

const presetCategories = ['前端', '后端', '数据库', '算法', '网络', '操作系统', '项目', '其他']

const getCategoryColor = (cat) => {
  const map = {
    '前端': 'rgba(64, 158, 255, 0.15)',
    '后端': 'rgba(103, 194, 58, 0.15)',
    '数据库': 'rgba(230, 162, 60, 0.15)',
    '算法': 'rgba(245, 108, 108, 0.15)',
    '网络': 'rgba(167, 139, 250, 0.15)',
    '操作系统': 'rgba(255, 160, 105, 0.15)',
    '项目': 'rgba(0, 210, 219, 0.15)',
    '其他': 'rgba(144, 147, 153, 0.15)',
    '未分类': 'rgba(144, 147, 153, 0.15)',
  }
  return map[cat] || 'rgba(64, 158, 255, 0.15)'
}

const notes = ref([])
const searchKeyword = ref('')
const filterCategory = ref('全部')
const dialogVisible = ref(false)
const previewVisible = ref(false)
const previewNote = ref(null)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()
const formTagList = ref([])

const allCategories = computed(() => {
  const cats = [...new Set(notes.value.map(n => n.category).filter(Boolean))]
  return cats
})

const recentCount = computed(() => {
  const weekAgo = dayjs().subtract(7, 'day')
  return notes.value.filter(n => dayjs(n.createTime).isAfter(weekAgo)).length
})

const form = reactive({
  title: '',
  content: '',
  category: '未分类',
  tags: '',
})

const rules = {
  title: [{ required: true, message: '请输入笔记标题', trigger: 'blur' }],
}

let searchTimer = null
const handleSearch = () => {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(fetchNotes, 300)
}

const fetchNotes = async () => {
  try {
    const res = await getNoteList({
      category: filterCategory.value,
      keyword: searchKeyword.value,
    })
    notes.value = res.data
  } catch (e) {}
}

onMounted(fetchNotes)

const getFirstImage = (content) => {
  if (!content) return null
  const match = content.match(/!\[.*?\]\((.*?)\)/)
  return match ? match[1] : null
}

const getExcerpt = (content) => {
  if (!content) return '暂无内容'
  const text = content
    .replace(/!\[.*?\]\(.*?\)/g, '')
    .replace(/\[([^\]]*)\]\([^\)]*\)/g, '$1')
    .replace(/[#*`>\-\[\]()!|]/g, '')
    .replace(/\n+/g, ' ')
    .trim()
  return text.length > 100 ? text.slice(0, 100) + '...' : text
}

const parseTags = (tags) => {
  if (!tags) return []
  return tags.split(',').map(t => t.trim()).filter(Boolean)
}

const formatTime = (time) => {
  if (!time) return ''
  const d = dayjs(time)
  const now = dayjs()
  if (d.isSame(now, 'day')) return '今天 ' + d.format('HH:mm')
  if (d.isSame(now.subtract(1, 'day'), 'day')) return '昨天 ' + d.format('HH:mm')
  return d.format('MM-DD HH:mm')
}

const handleUploadImg = async (files, callback) => {
  const results = []
  for (const file of files) {
    try {
      const formData = new FormData()
      formData.append('file', file)
      const res = await request.post('/upload/image', formData)
      results.push({ url: res.data, alt: file.name })
    } catch (e) {
      ElMessage.error('图片上传失败，请重试')
    }
  }
  callback(results)
}

const openPreview = (note) => {
  previewNote.value = note
  previewVisible.value = true
}

const openDialog = (note = null) => {
  if (note) {
    isEdit.value = true
    editId.value = note.id
    Object.assign(form, {
      title: note.title,
      content: note.content || '',
      category: note.category || '未分类',
      tags: note.tags || '',
    })
    formTagList.value = parseTags(note.tags)
  } else {
    isEdit.value = false
    editId.value = null
    Object.assign(form, {
      title: '',
      content: '',
      category: '未分类',
      tags: '',
    })
    formTagList.value = []
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    const data = {
      ...form,
      tags: formTagList.value.join(','),
    }
    if (isEdit.value) {
      await updateNote(editId.value, data)
      ElMessage.success('更新成功')
    } else {
      await addNote(data)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchNotes()
  } catch (e) {} finally {
    submitting.value = false
  }
}

const handleDelete = async (id, title) => {
  try {
    await ElMessageBox.confirm(`确定删除「${title}」吗？`, '提示', { type: 'warning' })
    await deleteNote(id)
    ElMessage.success('删除成功')
    fetchNotes()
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

.search-input {
  width: 200px;
}

.category-filter {
  width: 130px;
}

.note-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 28px;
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

.note-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.note-card {
  padding: 0;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.note-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.18);
  border-color: rgba(64, 158, 255, 0.3);
}

.note-thumb {
  width: 100%;
  height: 160px;
  overflow: hidden;
  position: relative;
}

.note-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.note-card:hover .note-thumb img {
  transform: scale(1.05);
}

.note-card-body {
  padding: 16px 20px 20px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex: 1;
}

.note-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.note-category-tag {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 20px;
  color: var(--text-primary);
  font-weight: 500;
  letter-spacing: 0.5px;
}

.note-card-actions {
  display: flex;
  gap: 2px;
  opacity: 0;
  transition: opacity 0.3s;
}

.note-card:hover .note-card-actions {
  opacity: 1;
}

.note-title {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin: 0;
}

.note-excerpt {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin: 0;
  flex: 1;
}

.note-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 8px;
  margin-top: auto;
}

.note-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  overflow: hidden;
}

.note-tag {
  font-size: 11px;
  color: var(--note-tag-color);
  background: var(--note-tag-bg);
  padding: 1px 8px;
  border-radius: 10px;
  white-space: nowrap;
}

.note-time {
  font-size: 12px;
  color: var(--text-secondary);
  white-space: nowrap;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  color: var(--text-secondary);
  gap: 16px;
}

.empty-state p {
  font-size: 15px;
}

.note-card-enter-active {
  transition: all 0.4s ease;
}
.note-card-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.form-row {
  display: flex;
  gap: 16px;
}

.form-row-item {
  flex: 1;
}

.md-editor-wrap {
  width: 100%;
  border-radius: 10px;
  overflow: hidden;
  border: 1px solid var(--border-color);
}

.md-editor-wrap :deep(.md-editor) {
  --md-bk-color: var(--md-editor-bk);
  border: none;
  border-radius: 10px;
}

.md-editor-wrap :deep(.md-editor-toolbar-wrapper) {
  background: rgba(255, 255, 255, 0.03);
  border-bottom: 1px solid var(--border-color);
}

.md-editor-wrap :deep(.md-editor-content) {
  background: var(--bg-primary);
}

.md-editor-wrap :deep(.md-editor-input) {
  color: var(--text-primary);
}

.md-editor-wrap :deep(.md-editor-preview-wrapper) {
  background: var(--bg-primary);
}

.md-editor-wrap :deep(.md-editor-preview) {
  color: var(--text-primary);
}

.md-editor-wrap :deep(.md-editor-preview h1),
.md-editor-wrap :deep(.md-editor-preview h2),
.md-editor-wrap :deep(.md-editor-preview h3) {
  color: var(--text-primary);
}

.md-editor-wrap :deep(.md-editor-preview code) {
  background: var(--md-code-bg);
  color: var(--md-code-color);
}

.md-editor-wrap :deep(.md-editor-preview pre code) {
  background: var(--md-pre-code-bg);
  color: var(--text-primary);
}

.md-editor-wrap :deep(.md-editor-preview img) {
  border-radius: 8px;
  max-width: 100%;
}

.md-editor-wrap :deep(.md-editor-preview blockquote) {
  border-left-color: var(--accent);
  background: var(--md-blockquote-bg);
}

.preview-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.preview-time {
  font-size: 13px;
  color: var(--text-secondary);
}

.preview-tags {
  display: flex;
  gap: 6px;
  flex-wrap: wrap;
  margin-bottom: 16px;
}

.preview-content-wrap {
  max-height: 60vh;
  overflow-y: auto;
  border-radius: 10px;
  border: 1px solid var(--border-color);
  padding: 16px;
}

.preview-content-wrap :deep(.md-editor-preview) {
  --md-bk-color: transparent;
  padding: 0;
  color: var(--text-primary);
}

.preview-content-wrap :deep(.md-editor-preview h1),
.preview-content-wrap :deep(.md-editor-preview h2),
.preview-content-wrap :deep(.md-editor-preview h3) {
  color: var(--text-primary);
}

.preview-content-wrap :deep(.md-editor-preview code) {
  background: var(--md-code-bg);
  color: var(--md-code-color);
}

.preview-content-wrap :deep(.md-editor-preview pre code) {
  background: var(--md-pre-code-bg);
  color: var(--text-primary);
}

.preview-content-wrap :deep(.md-editor-preview img) {
  border-radius: 8px;
  max-width: 100%;
}

.preview-content-wrap :deep(.md-editor-preview blockquote) {
  border-left-color: var(--accent);
  background: var(--md-blockquote-bg);
}

.preview-content-wrap :deep(.md-editor-preview a) {
  color: var(--accent);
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
  font-weight: 600;
}

:deep(.el-dialog__body) {
  padding: 20px;
  max-height: 75vh;
  overflow-y: auto;
}

:deep(.el-form-item__label) {
  color: var(--text-secondary);
}

:deep(.el-input__wrapper),
:deep(.el-textarea__inner),
:deep(.el-select .el-input__wrapper) {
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

:deep(.el-input__inner) {
  color: var(--text-primary);
}

:deep(.el-select .el-tag) {
  background: rgba(64, 158, 255, 0.12);
  border-color: rgba(64, 158, 255, 0.2);
  color: rgba(64, 158, 255, 0.9);
}

@media (max-width: 768px) {
  .note-stats {
    grid-template-columns: 1fr;
  }
  .header-actions {
    flex-wrap: wrap;
  }
  .search-input {
    width: 100%;
  }
  .form-row {
    flex-direction: column;
    gap: 0;
  }
}
</style>
