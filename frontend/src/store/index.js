import { createStore } from 'vuex'

export default createStore({
  state: {
    user: null,
    token: null,
    assignments: []
  },
  mutations: {
    setUser(state, user) {
      state.user = user
      localStorage.setItem('user', JSON.stringify(user))
    },
    clearUser(state) {
      state.user = null
      state.token = null
      localStorage.removeItem('user')
      localStorage.removeItem('token')
    },
    setToken(state, token) {
      state.token = token
      localStorage.setItem('token', token)
    },
    setAssignments(state, assignments) {
      state.assignments = assignments
    }
  },
  actions: {
    login({ commit }, credentials) {
      return fetch('/api/user/login', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(credentials)
      })
      .then(response => response.json())
      .then(data => {
        // 后端返回 ApiResult 结构：{ code: 200, message: "...", data: { ...user, token: "..." } }
        if (data && data.code === 200 && data.data) {
          commit('setUser', data.data)
          commit('setToken', data.data.token)
          return data.data
        }
        throw new Error(data.message || '登录失败')
      })
    },
    logout({ commit }) {
      commit('clearUser')
    },
    loadAssignments({ commit }) {
      // TODO: 从API加载作业列表
      const assignments = []
      commit('setAssignments', assignments)
    },
    changePassword({ state }, { userId, oldPassword, newPassword }) {
      return fetch('/api/user/password', {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${state.token}`
        },
        body: JSON.stringify({ userId, oldPassword, newPassword })
      })
      .then(response => response.json())
    }
  }
})