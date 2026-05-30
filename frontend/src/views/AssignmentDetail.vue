<template>
  <div class="assignment-detail">
    <el-page-header @back="goBack" content="作业详情" />
    <h2>{{ assignment?.title }}</h2>

    <div class="assignment-info">
      <el-card>
        <h3>作业信息</h3>
        <div class="info-row">
          <span class="label">类型:</span>
          <span class="value">{{ assignment?.type === 'text' ? '文本作业' : '代码作业' }}</span>
        </div>
        <div class="info-row">
          <span class="label">截止日期:</span>
          <span class="value">{{ assignment?.deadline }}</span>
        </div>
        <div class="info-row">
          <span class="label">提交数:</span>
          <span class="value">{{ assignment?.submitCount || 0 }}</span>
        </div>
        <div class="info-row">
          <span class="label">状态:</span>
          <el-tag :type="getStatusType(assignment?.status)">
            {{ getStatusText(assignment?.status) }}
          </el-tag>
        </div>
        <div class="info-row" v-if="assignment?.requirements">
          <span class="label">作业要求:</span>
          <span class="value">{{ assignment?.requirements }}</span>
        </div>
      </el-card>
    </div>

    <div class="actions" v-if="assignment?.status === 1">
      <el-button type="primary" size="large" @click="submitAssignment">
        提交作业
      </el-button>
      <el-button type="warning" size="large" @click="checkPlagiarism">
        查重
      </el-button>
    </div>

    <div class="submissions" v-if="assignment?.submitCount > 0">
      <h3>作业提交列表</h3>
      <el-table :data="submissions" style="width: 100%">
        <el-table-column prop="submitTime" label="提交时间" />
        <el-table-column prop="fileName" label="文件名" />
        <el-table-column prop="fileType" label="文件类型" />
        <el-table-column prop="score" label="得分" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="getSubmissionStatusType(scope.row.status)">
              {{ getSubmissionStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" v-if="user?.role === 1">
          <template #default="scope">
            <el-button @click="viewSubmission(scope.row)">查看</el-button>
            <el-button type="success" @click="viewFeedback(scope.row)">反馈</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 作业详情对话框 -->
    <el-dialog title="作业详情" v-model="detailDialog.visible" width="70%">
      <div class="assignment-detail-content">
        <h3>作业内容</h3>
        <pre class="content-text">{{ assignment?.content }}</pre>
      </div>
    </el-dialog>

    <!-- 作业提交对话框 -->
    <el-dialog title="提交作业" v-model="submitDialog.visible" width="70%">
      <el-form :model="submitForm" label-width="120px">
        <el-form-item label="作业内容">
          <el-input
            type="textarea"
            v-model="submitForm.content"
            :rows="15"
            placeholder="请输入作业内容（文本或代码）"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="confirmSubmit">确认提交</el-button>
          <el-button @click="submitDialog.visible = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>

    <!-- 查重对话框 -->
    <el-dialog title="查重结果" v-model="checkDialog.visible" width="80%">
      <div class="plagiarism-result" v-if="checkDialog.result">
        <div class="result-header">
          <span>相似度: {{ checkDialog.result.similarity }}</span>
          <el-tag :type="checkDialog.result.similarity > 0.7 ? 'danger' : 'success'">
            {{ checkDialog.result.result }}
          </el-tag>
        </div>
        <div class="result-details">
          <h4>详细信息</h4>
          <pre>{{ checkDialog.result.details }}</pre>
        </div>
      </div>
      <div class="no-result" v-else>
        暂无查重结果
      </div>
      <template #footer>
        <el-button @click="checkDialog.visible = false">关闭</el-button>
        <el-button type="primary" @click="downloadReport" v-if="checkDialog.result">
          下载报告
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'

export default {
  setup() {
    const route = useRoute()
    const router = useRouter()
    const store = useStore()

    const assignment = ref(null)
    const submissions = ref([])
    const user = computed(() => store.state.user)

    const detailDialog = ref({
      visible: false
    })
    const submitDialog = ref({
      visible: false
    })
    const checkDialog = ref({
      visible: false,
      result: null
    })

    const submitForm = ref({
      content: '',
      assignmentId: null
    })

    // 加载作业详情
    const loadAssignment = async () => {
      try {
        const response = await fetch(`/api/assignment/${route.params.id}`)
        assignment.value = await response.json()
      } catch (error) {
        console.error('加载作业详情失败:', error)
        ElMessage.error('加载作业详情失败')
      }
    }

    // 加载提交列表
    const loadSubmissions = async () => {
      try {
        const response = await fetch(`/api/assignment-submission/assignment/${route.params.id}`)
        submissions.value = await response.json()
      } catch (error) {
        console.error('加载提交列表失败:', error)
        ElMessage.error('加载提交列表失败')
      }
    }

    // 查看作业详情
    const viewDetail = () => {
      detailDialog.value.visible = true
    }

    // 提交作业
    const submitAssignment = () => {
      submitForm.value.content = ''
      submitForm.value.assignmentId = route.params.id
      submitDialog.value.visible = true
    }

    // 确认提交
    const confirmSubmit = async () => {
      try {
        const response = await fetch('/api/assignment-submission/submit', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${store.state.token}`
          },
          body: JSON.stringify({
            assignmentId: submitForm.value.assignmentId,
            content: submitForm.value.content,
            fileName: '作业提交.txt',
            fileType: 'text/plain'
          })
        })

        if (response.ok) {
          ElMessage.success('作业提交成功')
          submitDialog.value.visible = false
          loadSubmissions()
          // 更新作业提交数
          if (assignment.value) {
            assignment.value.submitCount = (assignment.value.submitCount || 0) + 1
          }
        } else {
          ElMessage.error('作业提交失败')
        }
      } catch (error) {
        console.error('作业提交失败:', error)
        ElMessage.error('作业提交失败')
      }
    }

    // 查重
    const checkPlagiarism = async () => {
      try {
        checkDialog.value.result = null
        checkDialog.value.visible = true

        const response = await fetch(`/api/plagiarism/assignment/${route.params.id}`)
        const results = await response.json()

        if (results.length > 0) {
          checkDialog.value.result = results[0]
          ElMessage.success('查重完成')
        } else {
          ElMessage.info('暂无查重记录')
        }
      } catch (error) {
        console.error('查重失败:', error)
        ElMessage.error('查重失败')
      }
    }

    // 下载报告
    const downloadReport = async () => {
      try {
        const response = await fetch(`/api/plagiarism-report/excel/1`) // 假设报告ID为1
        if (response.ok) {
          const blob = await response.blob()
          const url = window.URL.createObjectURL(blob)
          const a = document.createElement('a')
          a.href = url
          a.download = '查重报告.xlsx'
          document.body.appendChild(a)
          a.click()
          window.URL.revokeObjectURL(url)
          document.body.removeChild(a)
          ElMessage.success('报告下载成功')
        } else {
          ElMessage.error('报告下载失败')
        }
      } catch (error) {
        console.error('报告下载失败:', error)
        ElMessage.error('报告下载失败')
      }
    }

    // 查看提交
    const viewSubmission = (submission) => {
      // TODO: 实现查看提交详情
      console.log('查看提交:', submission)
    }

    // 查看反馈
    const viewFeedback = (submission) => {
      // TODO: 实现查看反馈详情
      console.log('查看反馈:', submission)
    }

    // 返回上一页
    const goBack = () => {
      router.back()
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

    onMounted(() => {
      loadAssignment()
      loadSubmissions()
    })

    return {
      assignment,
      submissions,
      user,
      detailDialog,
      submitDialog,
      checkDialog,
      submitForm,
      viewDetail,
      submitAssignment,
      confirmSubmit,
      checkPlagiarism,
      downloadReport,
      viewSubmission,
      viewFeedback,
      goBack,
      getStatusType,
      getStatusText,
      getSubmissionStatusType,
      getSubmissionStatusText
    }
  }
}
</script>

<style scoped>
.assignment-detail {
  padding: 20px;
}

.assignment-info {
  margin-bottom: 20px;
}

.actions {
  margin: 20px 0;
  display: flex;
  gap: 15px;
}

.submissions {
  margin-top: 20px;
}

.info-row {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
}

.label {
  font-weight: bold;
  width: 100px;
}

.value {
  flex: 1;
  padding-left: 10px;
}

.assignment-detail-content {
  max-height: 500px;
  overflow-y: auto;
}

.content-text {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.plagiarism-result {
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.result-header {
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.result-details h4 {
  margin-top: 0;
  margin-bottom: 10px;
}

.no-result {
  text-align: center;
  padding: 40px;
  color: #909399;
}
</style>