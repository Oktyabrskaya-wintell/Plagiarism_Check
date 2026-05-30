<template>
  <div class="dashboard">
    <h1>欢迎，{{ user?.realName }}！</h1>

    <div class="user-info">
      <el-card>
        <h3>用户信息</h3>
        <p>角色: {{ user?.role === 1 ? '教师' : '学生' }}</p>
        <p>学号/工号: {{ user?.studentId || 'N/A' }}</p>
        <p>学院: {{ user?.department || 'N/A' }}</p>
      </el-card>
    </div>

    <div class="stats">
      <el-card>
        <h3>我的作业</h3>
        <p>待完成: 5个</p>
        <p>已完成: 12个</p>
      </el-card>
      <el-card>
        <h3>查重统计</h3>
        <p>总查重次数: 28次</p>
        <p>疑似抄袭: 3次</p>
      </el-card>
    </div>

    <div class="quick-actions">
      <el-card>
        <h3>快速操作</h3>
        <div class="action-buttons">
          <el-button type="primary" @click="$router.push('/assignments')">作业管理</el-button>
          <el-button type="primary" @click="$router.push('/submission')">提交作业</el-button>
          <el-button type="success" v-if="user?.role === 1" @click="$router.push('/grading')">作业批改</el-button>
          <el-button type="success" v-if="user?.role === 1" @click="$router.push('/reports')">查重报告</el-button>
          <el-button type="success" v-if="user?.role === 1" @click="$router.push('/users')">用户管理</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { computed } from 'vue'
import { useStore } from 'vuex'

export default {
  setup() {
    const store = useStore()
    const user = computed(() => store.state.user)

    return {
      user
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.user-info, .stats, .quick-actions {
  margin-bottom: 20px;
}

.dashboard .el-card {
  margin-bottom: 20px;
}

.action-buttons {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.action-buttons .el-button {
  margin-right: 0;
}
</style>