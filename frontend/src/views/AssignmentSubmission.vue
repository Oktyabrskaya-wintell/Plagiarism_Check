<template>
  <div class="assignment-submission">
    <h2>作业提交</h2>

    <el-form :model="submissionForm" label-width="120px">
      <el-form-item label="作业内容">
        <el-input
          type="textarea"
          v-model="submissionForm.content"
          :rows="10"
          placeholder="请输入作业内容（文本或代码）"
        />
      </el-form-item>

      <el-form-item label="文件上传">
        <el-upload
          action="/api/assignment-submission/upload"
          :on-success="handleFileUploadSuccess"
          :on-error="handleFileUploadError"
        >
          <el-button type="primary">点击上传文件</el-button>
          <div slot="tip" class="el-upload__tip">
            只能上传txt, java, py等文件，且不超过10MB
          </div>
        </el-upload>
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="submitAssignment">提交作业</el-button>
      </el-form-item>
    </el-form>

    <div class="submission-history">
      <h3>历史提交记录</h3>
      <el-table :data="submissions" style="width: 100%">
        <el-table-column prop="submitTime" label="提交时间" />
        <el-table-column prop="fileName" label="文件名" />
        <el-table-column prop="fileType" label="文件类型" />
        <el-table-column prop="score" label="得分" />
        <el-table-column prop="status" label="状态">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'info' : scope.row.status === 1 ? 'warning' : 'success'">
              {{ scope.row.status === 0 ? '未批改' : scope.row.status === 1 ? '已批改' : '已评分' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="scope">
            <el-button @click="viewSubmission(scope.row)">查看</el-button>
            <el-button v-if="scope.row.status === 0" type="danger" @click="deleteSubmission(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'

export default {
  setup() {
    const store = useStore()
    const submissionForm = ref({
      content: '',
      assignmentId: null,
      fileName: '',
      fileType: ''
    })
    const submissions = ref([])

    // 加载提交历史
    const loadSubmissions = async () => {
      try {
        const response = await fetch(`/api/assignment-submission/user/${store.state.user.id}`)
        submissions.value = await response.json()
      } catch (error) {
        console.error('加载提交历史失败:', error)
        ElMessage.error('加载提交历史失败')
      }
    }

    // 提交作业
    const submitAssignment = async () => {
      try {
        const response = await fetch('/api/assignment-submission/submit', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${store.state.token}`
          },
          body: JSON.stringify({
            assignmentId: submissionForm.value.assignmentId,
            content: submissionForm.value.content,
            fileName: submissionForm.value.fileName,
            fileType: submissionForm.value.fileType
          })
        })

        if (response.ok) {
          ElMessage.success('作业提交成功')
          loadSubmissions()
          submissionForm.value.content = ''
        } else {
          ElMessage.error('作业提交失败')
        }
      } catch (error) {
        console.error('作业提交失败:', error)
        ElMessage.error('作业提交失败')
      }
    }

    // 查看提交详情
    const viewSubmission = (submission) => {
      // TODO: 实现查看提交详情
      console.log('查看提交:', submission)
    }

    // 删除提交
    const deleteSubmission = async (submission) => {
      try {
        if (confirm('确定要删除该提交吗？')) {
          const response = await fetch(`/api/assignment-submission/${submission.id}`, {
            method: 'DELETE',
            headers: {
              'Authorization': `Bearer ${store.state.token}`
            }
          })

          if (response.ok) {
            ElMessage.success('删除成功')
            loadSubmissions()
          } else {
            ElMessage.error('删除失败')
          }
        }
      } catch (error) {
        console.error('删除提交失败:', error)
        ElMessage.error('删除失败')
      }
    }

    // 文件上传成功处理
    const handleFileUploadSuccess = (response, file) => {
      submissionForm.value.fileName = file.name
      submissionForm.value.fileType = file.type
      ElMessage.success('文件上传成功')
    }

    // 文件上传失败处理
    const handleFileUploadError = (error, file) => {
      ElMessage.error('文件上传失败')
    }

    onMounted(() => {
      loadSubmissions()
    })

    return {
      submissionForm,
      submissions,
      submitAssignment,
      viewSubmission,
      deleteSubmission,
      handleFileUploadSuccess,
      handleFileUploadError
    }
  }
}
</script>

<style scoped>
.assignment-submission {
  padding: 20px;
}

.submission-history {
  margin-top: 30px;
}
</style>