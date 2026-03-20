<template>
  <div>
    <h2 style="margin-bottom:20px">停车记录</h2>
    <el-empty v-if="list.length === 0" description="暂无停车记录" style="padding:60px 0"/>
    <el-table v-else :data="list" border stripe style="width:100%">
      <el-table-column prop="id" label="订单ID" width="80" align="center"/>
      <el-table-column prop="spaceId" label="车位ID" width="80" align="center"/>
      <el-table-column prop="entryTime" label="入场时间" width="180">
        <template slot-scope="scope">{{ formatTime(scope.row.entryTime) }}</template>
      </el-table-column>
      <el-table-column prop="exitTime" label="出场时间" width="180">
        <template slot-scope="scope">
          <span v-if="scope.row.exitTime">{{ formatTime(scope.row.exitTime) }}</span>
          <el-tag v-else type="warning" size="small">停车中</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="duration" label="停车时长" width="110" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.duration > 0">{{ formatDuration(scope.row.duration) }}</span>
          <span v-else style="color:#C0C4CC">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="费用(元)" width="100" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.amount > 0" style="color:#F56C6C;font-weight:bold">¥{{ scope.row.amount }}</span>
          <span v-else style="color:#C0C4CC">待结算</span>
        </template>
      </el-table-column>
      <el-table-column prop="payStatus" label="支付状态" width="100" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.payStatus===0" type="warning">未支付</el-tag>
          <el-tag v-else type="success">已支付</el-tag>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="list.length > 0" style="margin-top:16px;text-align:right;color:#909399;font-size:13px">
      共 {{ list.length }} 条记录 | 累计消费: ¥{{ totalPaid }}
    </div>
  </div>
</template>
<script>
import { getMyOrders } from '@/api/order'
export default {
  data() {
    return { list: [] }
  },
  computed: {
    totalPaid() {
      return this.list.filter(o => o.payStatus === 1).reduce((sum, o) => sum + parseFloat(o.amount || 0), 0).toFixed(2)
    }
  },
  mounted() {
    getMyOrders().then(res => {
      this.list = res.data || []
    })
  },
  methods: {
    formatTime(t) {
      if (!t) return '-'
      return new Date(t).toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-')
    },
    formatDuration(min) {
      if (min < 60) return min + '分钟'
      const h = Math.floor(min / 60)
      const m = min % 60
      return h + '小时' + (m > 0 ? m + '分钟' : '')
    }
  }
}
</script>
