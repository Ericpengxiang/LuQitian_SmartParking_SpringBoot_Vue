const tokenKey = 'parking_token'
const userKey = 'parking_user'

const state = {
  token: localStorage.getItem(tokenKey) || '',
  user: JSON.parse(localStorage.getItem(userKey) || 'null')
}

const mutations = {
  SET_TOKEN(state, token) {
    state.token = token
    localStorage.setItem(tokenKey, token)
  },
  SET_USER(state, user) {
    state.user = user
    localStorage.setItem(userKey, JSON.stringify(user))
  },
  LOGOUT(state) {
    state.token = ''
    state.user = null
    localStorage.removeItem(tokenKey)
    localStorage.removeItem(userKey)
  }
}

const actions = {
  login({ commit }, { token, user }) {
    commit('SET_TOKEN', token)
    commit('SET_USER', user)
  },
  logout({ commit }) {
    commit('LOGOUT')
  }
}

const getters = {
  token: state => state.token,
  user: state => state.user,
  isAdmin: state => state.user && state.user.role === 'admin',
  isLoggedIn: state => !!state.token
}

export default {
  namespaced: true,
  state,
  mutations,
  actions,
  getters
}
