<template>
  <div>
    <h2 style="margin-bottom:20px">我的预约</h2>
    <el-empty v-if="list.length === 0" description="暂无预约记录" style="padding:60px 0">
      <el-button type="primary" @click="$router.push('/spaces')">去预约车位</el-button>
    </el-empty>
    <el-table v-else :data="list" border stripe style="width:100%">
      <el-table-column prop="id" label="预约ID" width="80" align="center"/>
      <el-table-column prop="spaceId" label="车位ID" width="80" align="center"/>
      <el-table-column prop="startTime" label="开始时间" width="180">
        <template slot-scope="scope">{{ formatTime(scope.row.startTime) }}</template>
      </el-table-column>
      <el-table-column prop="endTime" label="结束时间" width="180">
        <template slot-scope="scope">{{ formatTime(scope.row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="预约时长" width="110" align="center">
        <template slot-scope="scope">{{ calcDuration(scope.row.startTime, scope.row.endTime) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template slot-scope="scope">{{ formatTime(scope.row.createTime) }}</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status===0" type="warning">待使用</el-tag>
          <el-tag v-else-if="scope.row.status===1" type="success">已完成</el-tag>
          <el-tag v-else type="info">已取消</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="130" align="center">
        <template slot-scope="scope">
          <el-button v-if="scope.row.status===0" type="danger" size="mini" @click="cancel(scope.row.id)">取消预约</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>
<script>
import { getMyReservations, cancelReservation } from '@/api/reservation'
export default {
  data() {
    return { list: [] }
  },
  mounted() {
    this.fetch()
  },
  methods: {
    fetch() {
      getMyReservations().then(res => {
        this.list = res.data || []
      })
    },
    cancel(id) {
      this.$confirm('确定取消预约？取消后车位将释放。', '提示', { type: 'warning' }).then(() => {
        cancelReservation(id).then(() => {
          this.$message.success('预约已取消')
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
