<template>
  <div>
    <h2 style="margin-bottom:20px">订单管理</h2>
    <el-form inline style="margin-bottom:16px">
      <el-form-item label="支付状态">
        <el-select v-model="query.payStatus" placeholder="全部" clearable style="width:120px" @change="fetch">
          <el-option label="未支付" :value="0"/>
          <el-option label="已支付" :value="1"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="fetch">查询</el-button>
        <el-button icon="el-icon-refresh" @click="reset">重置</el-button>
      </el-form-item>
    </el-form>
    <el-table :data="list" border stripe style="width:100%">
      <el-table-column prop="id" label="订单ID" width="80" align="center"/>
      <el-table-column prop="userId" label="用户ID" width="80" align="center"/>
      <el-table-column prop="spaceId" label="车位ID" width="80" align="center"/>
      <el-table-column prop="entryTime" label="入场时间" width="170">
        <template slot-scope="scope">{{ formatTime(scope.row.entryTime) }}</template>
      </el-table-column>
      <el-table-column prop="exitTime" label="出场时间" width="170">
        <template slot-scope="scope">
          <span v-if="scope.row.exitTime">{{ formatTime(scope.row.exitTime) }}</span>
          <el-tag v-else type="warning" size="small">停车中</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="duration" label="时长" width="100" align="center">
        <template slot-scope="scope">
          <span v-if="scope.row.duration > 0">{{ formatDuration(scope.row.duration) }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="amount" label="金额(元)" width="100" align="center">
        <template slot-scope="scope">
          <span style="color:#F56C6C;font-weight:bold">¥{{ scope.row.amount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="payStatus" label="支付状态" width="100" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.payStatus===0" type="warning">未支付</el-tag>
          <el-tag v-else type="success">已支付</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" align="center">
        <template slot-scope="scope">
          <el-button v-if="!scope.row.exitTime" size="mini" type="primary" @click="openComplete(scope.row)">完成出场</el-button>
          <el-button v-if="scope.row.payStatus===0" size="mini" type="success" @click="markPaid(scope.row.id)">标记已支付</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="margin-top:16px;text-align:right;color:#909399;font-size:13px">
      共 {{ list.length }} 条记录 | 总金额: ¥{{ totalAmount }}
    </div>

    <el-dialog title="完成出场" :visible.sync="completeDialogVisible" width="400px">
      <el-form label-width="80px">
        <el-form-item label="订单ID">{{ completeForm.id }}</el-form-item>
        <el-form-item label="入场时间">{{ formatTime(completeForm.entryTime) }}</el-form-item>
        <el-form-item label="出场时间" required>
          <el-date-picker v-model="completeForm.exitTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" placeholder="选择出场时间" style="width:100%"/>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="completeDialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitComplete">确认出场</el-button>
      </span>
    </el-dialog>
  </div>
</template>
<script>
import { getAllOrders, updatePayStatus, completeOrder } from '@/api/order'
export default {
  data() {
    return {
      query: { payStatus: null },
      list: [],
      completeDialogVisible: false,
      completeForm: { id: null, entryTime: null, exitTime: '' },
      submitting: false
    }
  },
  computed: {
    totalAmount() {
      return this.list.reduce((sum, o) => sum + parseFloat(o.amount || 0), 0).toFixed(2)
    }
  },
  mounted() {
    this.fetch()
  },
  methods: {
    fetch() {
      getAllOrders(this.query).then(res => {
        this.list = res.data || []
      })
    },
    reset() {
      this.query = { payStatus: null }
      this.fetch()
    },
    markPaid(id) {
      this.$confirm('确定标记该订单为已支付？', '提示', { type: 'warning' }).then(() => {
        updatePayStatus(id, 1).then(() => {
          this.$message.success('已更新')
          this.fetch()
        })
      })
    },
    openComplete(row) {
      this.completeForm = { id: row.id, entryTime: row.entryTime, exitTime: '' }
      this.completeDialogVisible = true
    },
    submitComplete() {
      if (!this.completeForm.exitTime) {
        this.$message.warning('请选择出场时间')
        return
      }
      this.submitting = true
      completeOrder(this.completeForm.id, this.completeForm.exitTime).then(() => {
        this.$message.success('出场完成')
        this.completeDialogVisible = false
        this.fetch()
      }).catch(e => {
        this.$message.error(e.message || '操作失败')
      }).finally(() => { this.submitting = false })
    },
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
