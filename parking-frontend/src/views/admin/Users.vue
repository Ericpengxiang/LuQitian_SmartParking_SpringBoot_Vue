<template>
  <div>
    <h2 style="margin-bottom:20px">用户管理</h2>
    <el-form inline style="margin-bottom:16px">
      <el-form-item label="用户名">
        <el-input v-model="query.username" placeholder="搜索用户名" clearable style="width:160px" @keyup.enter.native="fetch"/>
      </el-form-item>
      <el-form-item label="角色">
        <el-select v-model="query.role" placeholder="全部" clearable style="width:120px" @change="fetch">
          <el-option label="管理员" value="admin"/>
          <el-option label="普通用户" value="user"/>
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width:100px" @change="fetch">
          <el-option label="正常" :value="1"/>
          <el-option label="已禁用" :value="0"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="fetch">查询</el-button>
        <el-button icon="el-icon-refresh" @click="reset">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="list" border stripe style="width:100%">
      <el-table-column prop="id" label="ID" width="70" align="center"/>
      <el-table-column prop="username" label="用户名" width="130">
        <template slot-scope="scope">
          <div style="display:flex;align-items:center">
            <el-avatar size="small" :style="'background:' + getAvatarColor(scope.row.username)" style="margin-right:8px;flex-shrink:0">
              {{ scope.row.username.charAt(0).toUpperCase() }}
            </el-avatar>
            <span>{{ scope.row.username }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="role" label="角色" width="100" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.role==='admin'" type="danger" size="small">管理员</el-tag>
          <el-tag v-else type="primary" size="small">普通用户</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="140"/>
      <el-table-column prop="status" label="状态" width="90" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status===1" type="success">正常</el-tag>
          <el-tag v-else type="danger">已禁用</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center">
        <template slot-scope="scope">
          <el-button v-if="scope.row.role!=='admin'" size="mini"
            :type="scope.row.status===1 ? 'warning' : 'success'"
            @click="toggleStatus(scope.row)">
            {{ scope.row.status===1 ? '禁用' : '启用' }}
          </el-button>
          <el-tag v-else type="info" size="mini">超级管理员</el-tag>
        </template>
      </el-table-column>
    </el-table>
    <div style="margin-top:12px;text-align:right;color:#909399;font-size:13px">共 {{ list.length }} 个用户</div>
  </div>
</template>
<script>
import { getUsers, updateUserStatus } from '@/api/user'
export default {
  data() {
    return {
      query: { username: '', role: '', status: null },
      list: []
    }
  },
  mounted() {
    this.fetch()
  },
  methods: {
    fetch() {
      getUsers(this.query).then(res => {
        this.list = res.data || []
      })
    },
    reset() {
      this.query = { username: '', role: '', status: null }
      this.fetch()
    },
    toggleStatus(row) {
      const status = row.status === 1 ? 0 : 1
      const action = status === 1 ? '启用' : '禁用'
      this.$confirm(`确定${action}用户 "${row.username}"？`, '提示', { type: 'warning' }).then(() => {
        updateUserStatus(row.id, status).then(() => {
          this.$message.success(`已${action}`)
          this.fetch()
        })
      })
    },
    getAvatarColor(username) {
      const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#9B59B6', '#1ABC9C']
      const idx = username.charCodeAt(0) % colors.length
      return colors[idx]
    }
  }
}
</script>
