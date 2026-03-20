<template>
  <el-container style="min-height:100vh">
    <el-header style="background:linear-gradient(135deg,#2c3e50,#3498db);color:#fff;display:flex;align-items:center;justify-content:space-between;padding:0 24px;height:60px;box-shadow:0 2px 8px rgba(0,0,0,0.2)">
      <div style="display:flex;align-items:center">
        <i class="el-icon-s-home" style="font-size:24px;margin-right:10px"></i>
        <span style="font-size:20px;font-weight:bold;letter-spacing:1px">智慧停车管理系统</span>
        <el-tag type="warning" size="mini" style="margin-left:10px">管理员</el-tag>
      </div>
      <div style="display:flex;align-items:center">
        <i class="el-icon-user-solid" style="margin-right:6px"></i>
        <span style="margin-right:16px;font-size:14px">{{ user && user.username }}</span>
        <el-button type="text" style="color:#fff;font-size:14px" @click="logout">
          <i class="el-icon-switch-button"></i> 退出
        </el-button>
      </div>
    </el-header>
    <el-container>
      <el-aside width="200px" style="background:#fff;box-shadow:2px 0 8px rgba(0,0,0,0.08);min-height:calc(100vh - 60px)">
        <el-menu :default-active="$route.path" router style="border:none;padding-top:10px">
          <el-menu-item index="/admin/dashboard">
            <i class="el-icon-data-analysis"></i>
            <span slot="title">数据统计</span>
          </el-menu-item>
          <el-menu-item index="/admin/spaces">
            <i class="el-icon-location"></i>
            <span slot="title">车位管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <i class="el-icon-user"></i>
            <span slot="title">用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/orders">
            <i class="el-icon-document"></i>
            <span slot="title">订单管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/reservations">
            <i class="el-icon-date"></i>
            <span slot="title">预约管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main style="background:#f5f7fa;padding:24px">
        <router-view/>
      </el-main>
    </el-container>
  </el-container>
</template>
<script>
import { mapGetters } from 'vuex'
export default {
  computed: {
    ...mapGetters('user', ['user'])
  },
  methods: {
    logout() {
      this.$confirm('确定退出登录？', '提示', { type: 'warning' }).then(() => {
        this.$store.dispatch('user/logout')
        this.$router.push('/login')
      })
    }
  }
}
</script>
<style scoped>
.el-menu-item.is-active {
  background-color: #ecf5ff !important;
  color: #409EFF !important;
  border-right: 3px solid #409EFF;
}
</style>
