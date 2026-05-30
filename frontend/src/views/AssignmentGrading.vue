<template>
  <div class="assignment-grading">
    <h2>作业批改</h2>

    <el-form :model="gradingForm" label-width="120px">
      <el-form-item label="作业得分">
        <el-input-number v-model="gradingForm.score" :min="0" :max="100" />
      </el-form-item>

      <el-form-item label="批改意见">
        <el-input
          type="textarea"
          v-model="gradingForm.feedback"
          :rows="6"
          placeholder="请输入批改意见"
        />
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="submitGrading">提交批改</el-button>
      </el-form-item>
    </el-form>

    <div class="submission-list">
      <h3>待批改作业</h3>
      <el-table :data="submissions" style="width: 100%">
        <el-table-column prop="submitTime" label="提交时间" />
        <el-table-column prop="fileName" label="文件名" />
        <el-table-column prop="fileType" label="文件类型" />
        <el-table-column prop="content" label="作业内容" :show-overflow-tooltip="true" />
        <el-table-column label="操作">
          <template #default="scope">
            <el-button @click="selectSubmission(scope.row)">选择批改</el-button>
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
    const gradingForm = ref({
      score: 0,
      feedback: '',
      submissionId: null
    })
    const submissions = ref([])

    // 加载待批改作业
    const loadSubmissions = async () => {
      try {
        const response = await fetch('/api/assignment-submission/assignment/1') // 假设作业ID为1
        submissions.value = await response.json()
      } catch (error) {
        console.error('加载待批改作业失败:', error)
        ElMessage.error('加载待批改作业失败')
      }
    }

    // 选择要批改的作业
    const selectSubmission = (submission) => {
      gradingForm.value.submissionId = submission.id
      gradingForm.value.score = submission.score || 0
      gradingForm.value.feedback = submission.feedback || ''
    }

    // 提交批改
    const submitGrading = async () => {
      try {
        const response = await fetch('/api/assignment-submission/grade', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${store.state.token}`
          },
          body: JSON.stringify({
            id: gradingForm.value.submissionId,
            score: gradingForm.value.score,
            feedback: gradingForm.value.feedback
          })
        })

        if (response.ok) {
          ElMessage.success('批改提交成功')
          loadSubmissions()
          gradingForm.value.score = 0
          gradingForm.value.feedback = ''
        } else {
          ElMessage.error('批改提交失败')
        }
      } catch (error) {
        console.error('批改提交失败:', error)
        ElMessage.error('批改提交失败')
      }
    }

    onMounted(() => {
      loadSubmissions()
    })

    return {
      gradingForm,
      submissions,
      selectSubmission,
      submitGrading
    }
  }
}
</script>

<style scoped>
.assignment-grading {
  padding: 20px;
}

.submission-list {
  margin-top: 30px;
}
</style>