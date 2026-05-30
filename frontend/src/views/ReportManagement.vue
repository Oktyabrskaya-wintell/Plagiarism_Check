<template>
  <div class="report-management">
    <h2>查重报告管理</h2>

    <div class="tabs">
      <el-button
        :type="activeTab === 'text' ? 'primary' : 'default'"
        @click="activeTab = 'text'"
      >
        文本查重报告
      </el-button>
      <el-button
        :type="activeTab === 'code' ? 'primary' : 'default'"
        @click="activeTab = 'code'"
      >
        代码查重报告
      </el-button>
    </div>

    <div class="report-list">
      <el-table :data="reports" style="width: 100%">
        <el-table-column prop="similarity" label="相似度" />
        <el-table-column prop="result" label="查重结果" />
        <el-table-column prop="generateTime" label="生成时间" />
        <el-table-column label="操作">
          <template #default="scope">
            <el-button @click="viewReport(scope.row)">查看</el-button>
            <el-button type="success" @click="downloadPdf(scope.row)">下载PDF</el-button>
            <el-button type="warning" @click="downloadExcel(scope.row)">下载Excel</el-button>
            <el-button type="danger" @click="deleteReport(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 报告详情对话框 -->
    <el-dialog title="查重报告详情" v-model="detailDialog.visible" width="800px">
      <div class="report-detail">
        <div class="detail-row">
          <span class="label">作业ID:</span>
          <span class="value">{{ detailDialog.data?.assignmentId }}</span>
        </div>
        <div class="detail-row">
          <span class="label">相似度:</span>
          <span class="value">{{ detailDialog.data?.similarity }}</span>
        </div>
        <div class="detail-row">
          <span class="label">查重结果:</span>
          <span class="value" :class="detailDialog.data?.result === '疑似抄袭' ? 'highlight' : ''">
            {{ detailDialog.data?.result }}
          </span>
        </div>
        <div class="detail-row">
          <span class="label">生成时间:</span>
          <span class="value">{{ detailDialog.data?.generateTime }}</span>
        </div>
        <div class="matched-texts">
          <h4>匹配文本片段:</h4>
          <div v-if="detailDialog.data?.matchedTexts && detailDialog.data.matchedTexts.length > 0">
            <div v-for="(text, index) in detailDialog.data.matchedTexts" :key="index" class="text-fragment">
              {{ text }}
            </div>
          </div>
          <div v-else class="no-match">
            暂无匹配文本
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'

export default {
  setup() {
    const store = useStore()
    const activeTab = ref('text')
    const reports = ref([])

    const detailDialog = ref({
      visible: false,
      data: null
    })

    // 加载查重报告
    const loadReports = async () => {
      try {
        const response = await fetch('/api/plagiarism-report/user/' + store.state.user.id)
        reports.value = await response.json()
      } catch (error) {
        console.error('加载查重报告失败:', error)
        ElMessage.error('加载查重报告失败')
      }
    }

    // 查看报告详情
    const viewReport = (report) => {
      detailDialog.value.data = report
      detailDialog.value.visible = true
    }

    // 下载PDF
    const downloadPdf = async (report) => {
      try {
        const response = await fetch(`/api/plagiarism-report/pdf/${report.id}`)
        if (response.ok) {
          const blob = await response.blob()
          const url = window.URL.createObjectURL(blob)
          const a = document.createElement('a')
          a.href = url
          a.download = `查重报告_${report.id}.pdf`
          document.body.appendChild(a)
          a.click()
          window.URL.revokeObjectURL(url)
          document.body.removeChild(a)
          ElMessage.success('PDF下载成功')
        } else {
          ElMessage.error('PDF下载失败')
        }
      } catch (error) {
        console.error('PDF下载失败:', error)
        ElMessage.error('PDF下载失败')
      }
    }

    // 下载Excel
    const downloadExcel = async (report) => {
      try {
        const response = await fetch(`/api/plagiarism-report/excel/${report.id}`)
        if (response.ok) {
          const blob = await response.blob()
          const url = window.URL.createObjectURL(blob)
          const a = document.createElement('a')
          a.href = url
          a.download = `查重报告_${report.id}.xlsx`
          document.body.appendChild(a)
          a.click()
          window.URL.revokeObjectURL(url)
          document.body.removeChild(a)
          ElMessage.success('Excel下载成功')
        } else {
          ElMessage.error('Excel下载失败')
        }
      } catch (error) {
        console.error('Excel下载失败:', error)
        ElMessage.error('Excel下载失败')
      }
    }

    // 删除报告
    const deleteReport = async (report) => {
      try {
        if (confirm('确定要删除该报告吗？')) {
          const response = await fetch(`/api/plagiarism-report/${report.id}`, {
            method: 'DELETE',
            headers: {
              'Authorization': `Bearer ${store.state.token}`
            }
          })

          if (response.ok) {
            ElMessage.success('删除成功')
            loadReports()
          } else {
            ElMessage.error('删除失败')
          }
        }
      } catch (error) {
        console.error('删除报告失败:', error)
        ElMessage.error('删除失败')
      }
    }

    onMounted(() => {
      loadReports()
    })

    return {
      activeTab,
      reports,
      detailDialog,
      viewReport,
      downloadPdf,
      downloadExcel,
      deleteReport
    }
  }
}
</script>

<style scoped>
.report-management {
  padding: 20px;
}

.tabs {
  margin-bottom: 20px;
}

.report-list {
  margin-top: 20px;
}

.report-detail {
  padding: 20px 0;
}

.detail-row {
  margin-bottom: 10px;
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

.highlight {
  color: #f56c6c;
  font-weight: bold;
}

.matched-texts {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.matched-texts h4 {
  margin-top: 0;
  margin-bottom: 10px;
}

.text-fragment {
  padding: 8px;
  margin-bottom: 8px;
  background-color: white;
  border-radius: 4px;
  border-left: 3px solid #409eff;
}

.no-match {
  color: #909399;
  font-style: italic;
}
</style>