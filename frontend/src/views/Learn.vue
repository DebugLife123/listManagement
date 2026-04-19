<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">学习拓展</h2>
      <el-button type="primary" @click="openDialog()" class="btn-glow">
        <el-icon><Plus /></el-icon> 添加网站
      </el-button>
    </div>

    <div v-for="cat in categories" :key="cat" class="category-section">
      <div class="category-header">
        <span class="category-icon">{{ getCategoryIcon(cat) }}</span>
        <span class="category-name">{{ cat }}</span>
        <span class="category-count">{{ getCategorizedSites(cat).length }}</span>
      </div>
      <div class="site-grid">
        <div
          v-for="site in getCategorizedSites(cat)"
          :key="site.id"
          class="site-card card"
          @click="openSite(site.url)"
        >
          <div class="site-icon-wrap" :style="{ background: getCategoryBg(cat) }">
            <span class="site-icon">{{ site.icon || '🔗' }}</span>
          </div>
          <div class="site-info">
            <div class="site-name">{{ site.name }}</div>
            <div class="site-desc">{{ site.description || '暂无描述' }}</div>
          </div>
          <div class="site-actions" @click.stop>
            <el-button text size="small" @click="openDialog(site)">
              <el-icon><Edit /></el-icon>
            </el-button>
            <el-button text size="small" type="danger" @click="handleDelete(site.id, site.name)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="sites.length === 0" class="empty-state">
      <el-icon :size="48" color="var(--text-secondary)"><Link /></el-icon>
      <p>还没有学习网站，点击右上角添加吧</p>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑网站' : '添加网站'" width="480px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" placeholder="如：GitHub" />
        </el-form-item>
        <el-form-item label="地址" prop="url">
          <el-input v-model="form.url" placeholder="https://..." />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" placeholder="网站简短描述" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="输入emoji图标，如 🐙" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" placeholder="选择分类" style="width: 100%" allow-create filterable>
            <el-option v-for="c in categoryOptions" :key="c" :label="c" :value="c" />
          </el-select>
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
import { getWebsiteList, addWebsite, updateWebsite, deleteWebsite } from '../api/website'

const categoryOptions = ['编程社区', '教程文档', '刷题平台', '效率工具', '其他']

const getCategoryIcon = (cat) => {
  const map = { '编程社区': '💻', '教程文档': '📖', '刷题平台': '🧩', '效率工具': '🛠️', '其他': '🔗' }
  return map[cat] || '🔗'
}

const getCategoryBg = (cat) => {
  const map = {
    '编程社区': 'rgba(64, 158, 255, 0.12)',
    '教程文档': 'rgba(103, 194, 58, 0.12)',
    '刷题平台': 'rgba(230, 162, 60, 0.12)',
    '效率工具': 'rgba(167, 139, 250, 0.12)',
    '其他': 'rgba(144, 147, 153, 0.12)',
  }
  return map[cat] || 'rgba(144, 147, 153, 0.12)'
}

const sites = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const submitting = ref(false)
const formRef = ref()

const categories = computed(() => {
  const cats = [...new Set(sites.value.map(s => s.category))]
  const ordered = categoryOptions.filter(c => cats.includes(c))
  cats.filter(c => !categoryOptions.includes(c)).forEach(c => ordered.push(c))
  return ordered
})

const getCategorizedSites = (cat) => {
  return sites.value.filter(s => s.category === cat)
}

const form = reactive({
  name: '',
  url: '',
  description: '',
  icon: '',
  category: '其他',
})

const rules = {
  name: [{ required: true, message: '请输入网站名称', trigger: 'blur' }],
  url: [{ required: true, message: '请输入网站地址', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
}

const fetchSites = async () => {
  try {
    const res = await getWebsiteList()
    sites.value = res.data
  } catch (e) {}
}

onMounted(fetchSites)

const openSite = (url) => {
  window.open(url, '_blank', 'noopener,noreferrer')
}

const openDialog = (site = null) => {
  if (site) {
    isEdit.value = true
    editId.value = site.id
    Object.assign(form, {
      name: site.name,
      url: site.url,
      description: site.description || '',
      icon: site.icon || '',
      category: site.category || '其他',
    })
  } else {
    isEdit.value = false
    editId.value = null
    Object.assign(form, {
      name: '',
      url: '',
      description: '',
      icon: '',
      category: '其他',
    })
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateWebsite(editId.value, form)
      ElMessage.success('更新成功')
    } else {
      await addWebsite(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchSites()
  } catch (e) {} finally {
    submitting.value = false
  }
}

const handleDelete = async (id, name) => {
  try {
    await ElMessageBox.confirm(`确定删除「${name}」吗？`, '提示', { type: 'warning' })
    await deleteWebsite(id)
    ElMessage.success('删除成功')
    fetchSites()
  } catch {}
}
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header .page-title {
  margin-bottom: 0;
}

.category-section {
  margin-bottom: 32px;
}

.category-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
}

.category-icon {
  font-size: 20px;
}

.category-name {
  font-size: 17px;
  font-weight: 600;
  color: var(--text-primary);
}

.category-count {
  font-size: 12px;
  color: var(--text-secondary);
  background: var(--category-count-bg);
  border: 1px solid var(--border-color);
  border-radius: 10px;
  padding: 1px 8px;
}

.site-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 14px;
}

.site-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}

.site-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  border-color: rgba(64, 158, 255, 0.3);
}

.site-icon-wrap {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.site-icon {
  font-size: 24px;
}

.site-info {
  flex: 1;
  min-width: 0;
}

.site-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.site-desc {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 3px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.site-actions {
  display: flex;
  gap: 2px;
  opacity: 0;
  transition: opacity 0.3s;
}

.site-card:hover .site-actions {
  opacity: 1;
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
