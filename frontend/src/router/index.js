import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import Login from '../views/Login.vue'
import Dashboard from '../views/Dashboard.vue'
import AssignmentList from '../views/AssignmentList.vue'
import AssignmentDetail from '../views/AssignmentDetail.vue'
import UserManagement from '../views/UserManagement.vue'
import AssignmentSubmission from '../views/AssignmentSubmission.vue'
import AssignmentGrading from '../views/AssignmentGrading.vue'
import ReportManagement from '../views/ReportManagement.vue'

const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: Dashboard,
    meta: { requiresAuth: true }
  },
  {
    path: '/assignments',
    name: 'AssignmentList',
    component: AssignmentList,
    meta: { requiresAuth: true }
  },
  {
    path: '/assignment/:id',
    name: 'AssignmentDetail',
    component: AssignmentDetail,
    meta: { requiresAuth: true }
  },
  {
    path: '/submission',
    name: 'AssignmentSubmission',
    component: AssignmentSubmission,
    meta: { requiresAuth: true }
  },
  {
    path: '/grading',
    name: 'AssignmentGrading',
    component: AssignmentGrading,
    meta: { requiresAuth: true, role: 1 } // 仅教师可访问
  },
  {
    path: '/reports',
    name: 'ReportManagement',
    component: ReportManagement,
    meta: { requiresAuth: true, role: 1 } // 仅教师可访问
  },
  {
    path: '/users',
    name: 'UserManagement',
    component: UserManagement,
    meta: { requiresAuth: true, role: 1 } // 仅教师可访问
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const user = JSON.parse(localStorage.getItem('user'))

  if (to.meta.requiresAuth) {
    if (!token || !user) {
      next('/login')
      return
    }

    // 检查角色权限
    if (to.meta.role && user.role !== to.meta.role) {
      ElMessage.error('没有访问权限')
      next('/dashboard')
      return
    }

    next()
  } else {
    next()
  }
})

export default router