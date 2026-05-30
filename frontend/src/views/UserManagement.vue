<template>
  <div class="user-management">
    <h2>用户管理</h2>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="学生管理" name="students">
        <el-button type="primary" @click="showAddStudentDialog">添加学生</el-button>
        <el-table :data="students" style="width: 100%">
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="realName" label="真实姓名" />
          <el-table-column prop="studentId" label="学号" />
          <el-table-column prop="department" label="学院" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="phone" label="电话" />
          <el-table-column label="操作">
            <template #default="scope">
              <el-button @click="showEditStudentDialog(scope.row)">编辑</el-button>
              <el-button type="danger" @click="deleteStudent(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="教师管理" name="teachers">
        <el-button type="primary" @click="showAddTeacherDialog">添加教师</el-button>
        <el-table :data="teachers" style="width: 100%">
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="realName" label="真实姓名" />
          <el-table-column prop="department" label="学院" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column prop="phone" label="电话" />
          <el-table-column label="操作">
            <template #default="scope">
              <el-button @click="showEditTeacherDialog(scope.row)">编辑</el-button>
              <el-button type="danger" @click="deleteTeacher(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 添加/编辑学生对话框 -->
    <el-dialog :title="studentDialog.title" v-model="studentDialog.visible">
      <el-form :model="studentForm" label-width="120px">
        <el-form-item label="用户名">
          <el-input v-model="studentForm.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input type="password" v-model="studentForm.password" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="studentForm.realName" />
        </el-form-item>
        <el-form-item label="学号">
          <el-input v-model="studentForm.studentId" />
        </el-form-item>
        <el-form-item label="学院">
          <el-input v-model="studentForm.department" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="studentForm.email" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="studentForm.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="studentDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="saveStudent">保存</el-button>
      </template>
    </el-dialog>

    <!-- 添加/编辑教师对话框 -->
    <el-dialog :title="teacherDialog.title" v-model="teacherDialog.visible">
      <el-form :model="teacherForm" label-width="120px">
        <el-form-item label="用户名">
          <el-input v-model="teacherForm.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input type="password" v-model="teacherForm.password" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="teacherForm.realName" />
        </el-form-item>
        <el-form-item label="学院">
          <el-input v-model="teacherForm.department" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="teacherForm.email" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="teacherForm.phone" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="teacherDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="saveTeacher">保存</el-button>
      </template>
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
    const activeTab = ref('students')

    // 学生数据
    const students = ref([])
    const teachers = ref([])

    // 对话框状态
    const studentDialog = ref({
      visible: false,
      title: '添加学生'
    })
    const teacherDialog = ref({
      visible: false,
      title: '添加教师'
    })

    // 表单数据
    const studentForm = ref({
      username: '',
      password: '',
      realName: '',
      studentId: '',
      department: '',
      email: '',
      phone: '',
      role: 0
    })
    const teacherForm = ref({
      username: '',
      password: '',
      realName: '',
      department: '',
      email: '',
      phone: '',
      role: 1
    })

    // 加载用户数据
    const loadUsers = async () => {
      try {
        const studentResponse = await fetch('/api/user/role/0')
        students.value = await studentResponse.json()

        const teacherResponse = await fetch('/api/user/role/1')
        teachers.value = await teacherResponse.json()
      } catch (error) {
        console.error('加载用户数据失败:', error)
        ElMessage.error('加载用户数据失败')
      }
    }

    // 显示添加学生对话框
    const showAddStudentDialog = () => {
      studentForm.value = {
        username: '',
        password: '',
        realName: '',
        studentId: '',
        department: '',
        email: '',
        phone: '',
        role: 0
      }
      studentDialog.value.title = '添加学生'
      studentDialog.value.visible = true
    }

    // 显示编辑学生对话框
    const showEditStudentDialog = (student) => {
      studentForm.value = { ...student }
      studentDialog.value.title = '编辑学生'
      studentDialog.value.visible = true
    }

    // 保存学生
    const saveStudent = async () => {
      try {
        const response = await fetch('/api/user', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(studentForm.value)
        })

        if (response.ok) {
          ElMessage.success('保存成功')
          studentDialog.value.visible = false
          loadUsers()
        } else {
          ElMessage.error('保存失败')
        }
      } catch (error) {
        console.error('保存学生失败:', error)
        ElMessage.error('保存失败')
      }
    }

    // 删除学生
    const deleteStudent = async (student) => {
      try {
        if (confirm('确定要删除该学生吗？')) {
          const response = await fetch(`/api/user/${student.id}`, {
            method: 'DELETE'
          })

          if (response.ok) {
            ElMessage.success('删除成功')
            loadUsers()
          } else {
            ElMessage.error('删除失败')
          }
        }
      } catch (error) {
        console.error('删除学生失败:', error)
        ElMessage.error('删除失败')
      }
    }

    // 显示添加教师对话框
    const showAddTeacherDialog = () => {
      teacherForm.value = {
        username: '',
        password: '',
        realName: '',
        department: '',
        email: '',
        phone: '',
        role: 1
      }
      teacherDialog.value.title = '添加教师'
      teacherDialog.value.visible = true
    }

    // 显示编辑教师对话框
    const showEditTeacherDialog = (teacher) => {
      teacherForm.value = { ...teacher }
      teacherDialog.value.title = '编辑教师'
      teacherDialog.value.visible = true
    }

    // 保存教师
    const saveTeacher = async () => {
      try {
        const response = await fetch('/api/user', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(teacherForm.value)
        })

        if (response.ok) {
          ElMessage.success('保存成功')
          teacherDialog.value.visible = false
          loadUsers()
        } else {
          ElMessage.error('保存失败')
        }
      } catch (error) {
        console.error('保存教师失败:', error)
        ElMessage.error('保存失败')
      }
    }

    // 删除教师
    const deleteTeacher = async (teacher) => {
      try {
        if (confirm('确定要删除该教师吗？')) {
          const response = await fetch(`/api/user/${teacher.id}`, {
            method: 'DELETE'
          })

          if (response.ok) {
            ElMessage.success('删除成功')
            loadUsers()
          } else {
            ElMessage.error('删除失败')
          }
        }
      } catch (error) {
        console.error('删除教师失败:', error)
        ElMessage.error('删除失败')
      }
    }

    onMounted(() => {
      loadUsers()
    })

    return {
      activeTab,
      students,
      teachers,
      studentDialog,
      teacherDialog,
      studentForm,
      teacherForm,
      showAddStudentDialog,
      showEditStudentDialog,
      saveStudent,
      deleteStudent,
      showAddTeacherDialog,
      showEditTeacherDialog,
      saveTeacher,
      deleteTeacher
    }
  }
}
</script>

<style scoped>
.user-management {
  padding: 20px;
}
</style>