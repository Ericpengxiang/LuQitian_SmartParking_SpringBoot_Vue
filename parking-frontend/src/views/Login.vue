<template>
  <div class="login-box">
    <el-card style="width:400px">
      <h2 style="text-align:center;margin-bottom:20px">智慧停车 - 登录</h2>
      <el-form :model="form" :rules="rules" ref="form">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="el-icon-user"/>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" prefix-icon="el-icon-lock" @keyup.enter.native="login"/>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" style="width:100%" :loading="loading" @click="login">登录</el-button>
        </el-form-item>
      </el-form>
      <div style="text-align:center">
        <router-link to="/register">没有账号？去注册</router-link>
      </div>
    </el-card>
  </div>
</template>

<script>
import { login } from '@/api/auth'

export default {
  data() {
    return {
      form: { username: '', password: '' },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      loading: false
    }
  },
  methods: {
    login() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        this.loading = true
        login(this.form).then(res => {
          this.$store.dispatch('user/login', { token: res.data.token, user: res.data.user })
          if (res.data.user.role === 'admin') {
            this.$router.push('/admin')
          } else {
            this.$router.push('/')
          }
        }).finally(() => { this.loading = false })
      })
    }
  }
}
</script>

<style scoped>
.login-box { min-height: 100vh; display: flex; align-items: center; justify-content: center; background: linear-gradient(135deg,#667eea 0%,#764ba2 100%); }
</style>
