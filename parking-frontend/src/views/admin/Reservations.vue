<template>
  <div>
    <h2 style="margin-bottom:20px">预约管理</h2>
    <el-form inline style="margin-bottom:16px">
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width:120px" @change="fetch">
          <el-option label="待使用" :value="0"/>
          <el-option label="已完成" :value="1"/>
          <el-option label="已取消" :value="2"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="fetch">查询</el-button>
        <el-button icon="el-icon-refresh" @click="reset">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="list" border stripe style="width:100%">
      <el-table-column prop="id" label="ID" width="70" align="center"/>
      <el-table-column prop="userId" label="用户ID" width="80" align="center"/>
      <el-table-column prop="spaceId" label="车位ID" width="80" align="center"/>
      <el-table-column prop="startTime" label="开始时间" width="170">
        <template slot-scope="scope">{{ formatTime(scope.row.startTime) }}</template>
      </el-table-column>
      <el-table-column prop="endTime" label="结束时间" width="170">
        <template slot-scope="scope">{{ formatTime(scope.row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="预约时长" width="110" align="center">
        <template slot-scope="scope">{{ calcDuration(scope.row.startTime, scope.row.endTime) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170">
        <template slot-scope="scope">{{ formatTime(scope.row.createTime) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status===0" type="warning">待使用</el-tag>
          <el-tag v-else-if="scope.row.status===1" type="success">已完成</el-tag>
          <el-tag v-else type="info">已取消</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center">
        <template slot-scope="scope">
          <el-button v-if="scope.row.status===0" size="mini" type="danger" @click="cancel(scope.row.id)">取消预约</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="margin-top:16px;text-align:right;color:#909399;font-size:13px">
      共 {{ list.length }} 条记录
    </div>
  </div>
</template>
<script>
import { getAllReservations, cancelReservationAdmin } from '@/api/reservation'
export default {
  data() {
    return {
      query: { status: null },
      list: []
    }
  },
  mounted() {
    this.fetch()
  },
  methods: {
    fetch() {
      getAllReservations(this.query).then(res => {
        this.list = res.data || []
      })
    },
    reset() {
      this.query = { status: null }
      this.fetch()
    },
    cancel(id) {
      this.$confirm('确定取消该预约？取消后车位将恢复空闲状态。', '提示', { type: 'warning' }).then(() => {
        cancelReservationAdmin(id).then(() => {
          this.$message.success('已取消')
          this.fetch()
        })
      })
    },
    formatTime(t) {
      if (!t) return '-'
      return new Date(t).toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-')
    },
    calcDuration(start, end) {
      if (!start || !end) return '-'
      const ms = new Date(end) - new Date(start)
      const h = Math.floor(ms / 3600000)
      const m = Math.floor((ms % 3600000) / 60000)
      if (h > 0) return h + '小时' + (m > 0 ? m + '分' : '')
      return m + '分钟'
    }
  }
}
</script>
