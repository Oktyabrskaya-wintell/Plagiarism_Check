<template>
  <div class="assignment-list">
    <h2>作业列表</h2>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="我发布的作业" name="published">
        <el-button type="primary" @click="createAssignment">创建作业</el-button>
        <el-table :data="myAssignments" style="width: 100%">
          <el-table-column prop="title" label="标题" />
          <el-table-column prop="type" label="类型" />
          <el-table-column prop="deadline" label="截止日期" />
          <el-table-column prop="status" label="状态">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="提交数">
            <template #default="scope">
              {{ scope.row.submitCount || 0 }}
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="scope">
              <el-button @click="viewAssignment(scope.row)">查看</el-button>
              <el-button type="warning" @click="editAssignment(scope.row)">编辑</el-button>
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
      </el-tab-pane>

      <el-tab-pane label="我提交的作业" name="submitted">
        <el-button type="primary" @click="$router.push('/submission')">提交作业</el-button>
        <el-table :data="mySubmissions" style="width: 100%">
          <el-table-column prop="submitTime" label="提交时间" />
          <el-table-column prop="fileName" label="文件名" />
          <el-table-column prop="score" label="得分" />
          <el-table-column prop="status" label="状态">
            <template #default="scope">
              <el-tag :type="getSubmissionStatusType(scope.row.status)">
                {{ getSubmissionStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作">
            <template #default="scope">
              <el-button @click="viewSubmission(scope.row)">查看</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'

export default {
  setup() {
    const router = useRouter()
    const store = useStore()
    const activeTab = ref('published')

    const myAssignments = ref([])
    const mySubmissions = ref([])

    // 加载作业列表
    const loadAssignments = async () => {
      try {
        const response = await fetch('/api/assignment/user/' + store.state.user.id)
        myAssignments.value = await response.json()
      } catch (error) {
        console.error('加载作业列表失败:', error)
        ElMessage.error('加载作业列表失败')
      }
    }

    // 加载提交列表
    const loadSubmissions = async () => {
      try {
        const response = await fetch('/api/assignment-submission/user/' + store.state.user.id)
        mySubmissions.value = await response.json()
      } catch (error) {
        console.error('加载提交列表失败:', error)
        ElMessage.error('加载提交列表失败')
      }
    }

    // 创建作业
    const createAssignment = () => {
      router.push('/assignment/create')
    }

    // 查看作业
    const viewAssignment = (assignment) => {
      router.push(`/assignment/${assignment.id}`)
    }

    // 编辑作业
    const editAssignment = (assignment) => {
      router.push(`/assignment/${assignment.id}/edit`)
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

    // 获取提交状态类型
    const getSubmissionStatusType = (status) => {
      const types = {
        0: 'info',
        1: 'warning',
        2: 'success'
      }
      return types[status] || 'info'
    }

    // 获取提交状态文本
    const getSubmissionStatusText = (status) => {
      const texts = {
        0: '未批改',
        1: '已批改',
        2: '已评分'
      }
      return texts[status] || '未知'
    }

    // 查看提交
    const viewSubmission = (submission) => {
      router.push(`/submission/${submission.id}`)
    }

    onMounted(() => {
      loadAssignments()
      loadSubmissions()
    })

    return {
      activeTab,
      myAssignments,
      mySubmissions,
      createAssignment,
      viewAssignment,
      editAssignment,
      publishAssignment,
      closeAssignment,
      getStatusType,
      getStatusText,
      getSubmissionStatusType,
      getSubmissionStatusText,
      viewSubmission
    }
  }
}
</script>

<style scoped>
.assignment-list {
  padding: 20px;
}
</style>