<template>
  <div class="teacher-assignment-management">
    <h2>教师作业管理</h2>

    <el-button type="primary" @click="showCreateDialog">
      发布新作业
    </el-button>

    <div class="tabs">
      <el-button
        :type="activeTab === 'all' ? 'primary' : 'default'"
        @click="activeTab = 'all'"
      >
        全部作业
      </el-button>
      <el-button
        :type="activeTab === 'pending' ? 'primary' : 'default'"
        @click="activeTab = 'pending'"
      >
        未发布 ({{ pendingCount }})
      </el-button>
      <el-button
        :type="activeTab === 'published' ? 'primary' : 'default'"
        @click="activeTab = 'published'"
      >
        已发布 ({{ publishedCount }})
      </el-button>
      <el-button
        :type="activeTab === 'closed' ? 'primary' : 'default'"
        @click="activeTab = 'closed'"
      >
        已截止 ({{ closedCount }})
      </el-button>
    </div>

    <el-table :data="assignments" style="width: 100%">
      <el-table-column prop="title" label="标题" width="300" />
      <el-table-column prop="type" label="类型" width="100" />
      <el-table-column prop="deadline" label="截止日期" width="150" />
      <el-table-column prop="submitCount" label="提交数" width="100" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="250">
        <template #default="scope">
          <el-button @click="viewAssignment(scope.row)">查看</el-button>
          <el-button @click="editAssignment(scope.row)">编辑</el-button>
          <el-button @click="viewSubmissions(scope.row)">查看提交</el-button>
          <el-button
            v-if="scope.row.status === 0"
            type="success"
            @click="publishAssignment(scope.row)"
          >
            发布
          </el-button>
          <el-button
            v-if="scope.row.status === 1"
            type="danger"
            @click="closeAssignment(scope.row)"
          >
            截止
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 创建/编辑作业对话框 -->
    <el-dialog
      :title="assignmentForm.title"
      v-model="assignmentForm.visible"
      width="70%"
    >
      <el-form :model="assignmentForm.formData" label-width="120px">
        <el-form-item label="作业标题" required>
          <el-input v-model="assignmentForm.formData.title" />
        </el-form-item>
        <el-form-item label="作业类型" required>
          <el-radio-group v-model="assignmentForm.formData.type">
            <el-radio label="text">文本作业</el-radio>
            <el-radio label="code">代码作业</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="截止日期" required>
          <el-date-picker
            v-model="assignmentForm.formData.deadline"
            type="datetime"
            placeholder="选择截止日期和时间"
          />
        </el-form-item>
        <el-form-item label="作业要求">
          <el-input
            type="textarea"
            v-model="assignmentForm.formData.requirements"
            :rows="4"
            placeholder="请输入作业要求"
          />
        </el-form-item>
        <el-form-item label="作业内容" required>
          <el-input
            type="textarea"
            v-model="assignmentForm.formData.content"
            :rows="10"
            placeholder="请输入作业内容"
          />
        </el-form-item>
        <el-form-item label="满分" v-if="assignmentForm.formData.type === 'text'">
          <el-input-number v-model="assignmentForm.formData.maxScore" :min="0" :max="100" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="assignmentForm.visible = false">取消</el-button>
        <el-button type="primary" @click="saveAssignment">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'

export default {
  setup() {
    const store = useStore()
    const activeTab = ref('all')

    const assignments = ref([])
    const pendingCount = ref(0)
    const publishedCount = ref(0)
    const closedCount = ref(0)

    const assignmentForm = ref({
      visible: false,
      title: '发布新作业',
      formData: {
        title: '',
        type: 'text',
        deadline: '',
        requirements: '',
        content: '',
        maxScore: 100
      }
    })

    // 加载作业列表
    const loadAssignments = async () => {
      try {
        const response = await fetch('/api/assignment/all')
        const data = await response.json()
        assignments.value = data

        // 统计各状态数量
        pendingCount.value = data.filter(a => a.status === 0).length
        publishedCount.value = data.filter(a => a.status === 1).length
        closedCount.value = data.filter(a => a.status === 2 || a.status === 3).length
      } catch (error) {
        console.error('加载作业列表失败:', error)
        ElMessage.error('加载作业列表失败')
      }
    }

    // 显示创建对话框
    const showCreateDialog = () => {
      assignmentForm.value = {
        visible: true,
        title: '发布新作业',
        formData: {
          title: '',
          type: 'text',
          deadline: '',
          requirements: '',
          content: '',
          maxScore: 100
        }
      }
    }

    // 查看作业
    const viewAssignment = (assignment) => {
      ElMessage.info('查看作业功能待完善')
    }

    // 编辑作业
    const editAssignment = (assignment) => {
      assignmentForm.value = {
        visible: true,
        title: '编辑作业',
        formData: {
          ...assignment,
          deadline: assignment.deadline
        }
      }
    }

    // 查看提交
    const viewSubmissions = (assignment) => {
      ElMessage.info('查看提交功能待完善')
    }

    // 发布作业
    const publishAssignment = async (assignment) => {
      try {
        const response = await fetch(`/api/assignment/publish/${assignment.id}`, {
          method: 'POST',
          headers: {
            'Authorization': `Bearer ${store.state.token}`
          }
        })

        if (response.ok) {
          ElMessage.success('作业已发布')
          loadAssignments()
        } else {
          ElMessage.error('发布失败')
        }
      } catch (error) {
        console.error('发布作业失败:', error)
        ElMessage.error('发布失败')
      }
    }

    // 截止作业
    const closeAssignment = async (assignment) => {
      try {
        if (confirm('确定要截止该作业吗？')) {
          const response = await fetch(`/api/assignment/close/${assignment.id}`, {
            method: 'POST',
            headers: {
              'Authorization': `Bearer ${store.state.token}`
            }
          })

          if (response.ok) {
            ElMessage.success('作业已截止')
            loadAssignments()
          } else {
            ElMessage.error('截止失败')
          }
        }
      } catch (error) {
        console.error('截止作业失败:', error)
        ElMessage.error('截止失败')
      }
    }

    // 保存作业
    const saveAssignment = async () => {
      try {
        const response = await fetch('/api/assignment/create', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${store.state.token}`
          },
          body: JSON.stringify(assignmentForm.value.formData)
        })

        if (response.ok) {
          ElMessage.success('作业保存成功')
          assignmentForm.value.visible = false
          loadAssignments()
        } else {
          ElMessage.error('作业保存失败')
        }
      } catch (error) {
        console.error('作业保存失败:', error)
        ElMessage.error('作业保存失败')
      }
    }

    // 获取作业状态类型
    const getStatusType = (status) => {
      const types = {
        0: 'info',
        1: 'success',
        2: 'warning',
        3: 'danger'
      }
      return types[status] || 'info'
    }

    // 获取作业状态文本
    const getStatusText = (status) => {
      const texts = {
        0: '未发布',
        1: '已发布',
        2: '已截止',
        3: '已结束'
      }
      return texts[status] || '未知'
    }

    onMounted(() => {
      loadAssignments()
    })

    return {
      activeTab,
      assignments,
      pendingCount,
      publishedCount,
      closedCount,
      assignmentForm,
      showCreateDialog,
      viewAssignment,
      editAssignment,
      viewSubmissions,
      publishAssignment,
      closeAssignment,
      saveAssignment,
      getStatusType,
      getStatusText
    }
  }
}
</script>

<style scoped>
.teacher-assignment-management {
  padding: 20px;
}

.tabs {
  margin: 20px 0;
  display: flex;
  gap: 10px;
}
</style>