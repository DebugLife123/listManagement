<template>
  <div class="page-container">
    <h2 class="page-title">个人信息</h2>
    <div class="profile-grid">
      <div class="card profile-card">
        <div class="avatar-section">
          <div class="avatar-large">
            {{ userStore.user?.nickname?.charAt(0) || 'U' }}
          </div>
          <div class="user-meta">
            <h3>{{ userStore.user?.nickname || userStore.user?.username }}</h3>
            <p>@{{ userStore.user?.username }}</p>
          </div>
        </div>
      </div>
      <div class="card form-card">
        <el-form ref="formRef" :model="form" label-width="80px" label-position="top">
          <el-form-item label="昵称">
            <el-input v-model="form.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSave" :loading="saving" class="btn-glow">
              保存修改
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { updateUserInfo } from '../api/user'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const formRef = ref()
const saving = ref(false)

const form = reactive({
  nickname: '',
  email: '',
  phone: '',
})

onMounted(() => {
  if (userStore.user) {
    form.nickname = userStore.user.nickname || ''
    form.email = userStore.user.email || ''
    form.phone = userStore.user.phone || ''
  }
})

const handleSave = async () => {
  saving.value = true
  try {
    await updateUserInfo(form)
    await userStore.fetchUserInfo()
    ElMessage.success('保存成功')
  } catch (e) {
    // handled
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 24px;
  max-width: 900px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 20px 0;
}

.avatar-large {
  width: 80px;
  height: 80px;
  border-radius: 20px;
  background: linear-gradient(135deg, #409EFF, #a78bfa);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 32px;
  font-weight: 700;
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.3);
}

.user-meta {
  text-align: center;
}

.user-meta h3 {
  font-size: 20px;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.user-meta p {
  color: var(--text-secondary);
  font-size: 14px;
}

:deep(.el-form-item__label) {
  color: var(--text-secondary);
}

:deep(.el-input__wrapper) {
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

@media (max-width: 768px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
}
</style>
