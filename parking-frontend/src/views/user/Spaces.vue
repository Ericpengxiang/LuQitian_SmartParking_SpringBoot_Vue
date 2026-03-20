<template>
  <div>
    <h2 style="margin-bottom:20px">车位列表</h2>
    <el-form inline style="margin-bottom:16px">
      <el-form-item label="状态">
        <el-select v-model="query.status" placeholder="全部" clearable style="width:120px" @change="fetch">
          <el-option label="空闲" :value="0"/>
          <el-option label="占用" :value="1"/>
          <el-option label="预约中" :value="2"/>
        </el-select>
      </el-form-item>
      <el-form-item label="楼层">
        <el-select v-model="query.floor" placeholder="全部楼层" clearable style="width:120px" @change="fetch">
          <el-option v-for="f in floors" :key="f" :label="f + '层'" :value="f"/>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" @click="fetch">查询</el-button>
        <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="16" style="margin-bottom:16px">
      <el-col :span="8">
        <el-card class="summary-card" shadow="never" style="background:#f0f9eb;border-color:#b3e19d">
          <div style="display:flex;align-items:center">
            <i class="el-icon-circle-check" style="color:#67C23A;font-size:24px;margin-right:10px"></i>
            <div>
              <div style="font-size:12px;color:#67C23A">空闲车位</div>
              <div style="font-size:22px;font-weight:bold;color:#67C23A">{{ freeCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="summary-card" shadow="never" style="background:#fef0f0;border-color:#fbc4c4">
          <div style="display:flex;align-items:center">
            <i class="el-icon-remove-outline" style="color:#F56C6C;font-size:24px;margin-right:10px"></i>
            <div>
              <div style="font-size:12px;color:#F56C6C">占用车位</div>
              <div style="font-size:22px;font-weight:bold;color:#F56C6C">{{ occupiedCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="summary-card" shadow="never" style="background:#fdf6ec;border-color:#f5dab1">
          <div style="display:flex;align-items:center">
            <i class="el-icon-time" style="color:#E6A23C;font-size:24px;margin-right:10px"></i>
            <div>
              <div style="font-size:12px;color:#E6A23C">预约中</div>
              <div style="font-size:22px;font-weight:bold;color:#E6A23C">{{ reservedCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-table :data="list" border stripe style="width:100%">
      <el-table-column prop="spaceNo" label="车位编号" width="120" align="center">
        <template slot-scope="scope">
          <span style="font-weight:bold;font-size:15px">{{ scope.row.spaceNo }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="floor" label="楼层" width="80" align="center">
        <template slot-scope="scope">{{ scope.row.floor }}层</template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100" align="center">
        <template slot-scope="scope">
          <el-tag v-if="scope.row.status===0" type="success">空闲</el-tag>
          <el-tag v-else-if="scope.row.status===1" type="danger">占用</el-tag>
          <el-tag v-else type="warning">预约中</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="停车费率" width="120" align="center">
        <template>¥5.00/小时</template>
      </el-table-column>
      <el-table-column label="操作" width="150" align="center">
        <template slot-scope="scope">
          <el-button v-if="scope.row.status===0" type="primary" size="small" icon="el-icon-date" @click="openReserve(scope.row)">预约</el-button>
          <span v-else style="color:#C0C4CC;font-size:13px">暂不可预约</span>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog title="预约车位" :visible.sync="dialogVisible" width="520px" :close-on-click-modal="false">
      <div style="background:#f5f7fa;padding:12px 16px;border-radius:6px;margin-bottom:16px">
        <span style="font-size:14px;color:#606266">车位编号：</span>
        <span style="font-size:16px;font-weight:bold;color:#409EFF">{{ reserveForm.spaceNo }}</span>
        <span style="margin-left:20px;font-size:14px;color:#606266">楼层：{{ reserveForm.floor }}层</span>
        <span style="margin-left:20px;font-size:14px;color:#E6A23C">费率：¥5.00/小时</span>
      </div>
      <el-form :model="reserveForm" :rules="reserveRules" ref="reserveForm" label-width="100px">
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="reserveForm.startTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" placeholder="选择开始时间" style="width:100%" :picker-options="startPickerOptions"/>
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="reserveForm.endTime" type="datetime" value-format="yyyy-MM-dd HH:mm:ss" placeholder="选择结束时间" style="width:100%" :picker-options="endPickerOptions"/>
        </el-form-item>
        <el-form-item label="预计费用" v-if="estimatedCost">
          <span style="color:#F56C6C;font-size:16px;font-weight:bold">¥{{ estimatedCost }}</span>
          <span style="color:#909399;font-size:12px;margin-left:8px">(预估，实际以出场时间为准)</span>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReserve">确认预约</el-button>
      </span>
    </el-dialog>
  </div>
</template>
<script>
import { getSpaces } from '@/api/space'
import { createReservation } from '@/api/reservation'
export default {
  data() {
    return {
      query: { status: null, floor: null },
      list: [],
      floors: [1, 2, 3, 4],
      dialogVisible: false,
      reserveForm: { spaceId: null, spaceNo: '', floor: 1, startTime: '', endTime: '' },
      reserveRules: {
        startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
        endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
      },
      submitting: false
    }
  },
  computed: {
    freeCount() { return this.list.filter(s => s.status === 0).length },
    occupiedCount() { return this.list.filter(s => s.status === 1).length },
    reservedCount() { return this.list.filter(s => s.status === 2).length },
    estimatedCost() {
      if (!this.reserveForm.startTime || !this.reserveForm.endTime) return null
      const ms = new Date(this.reserveForm.endTime) - new Date(this.reserveForm.startTime)
      if (ms <= 0) return null
      const hours = ms / 3600000
      return (hours * 5).toFixed(2)
    },
    startPickerOptions() {
      return { disabledDate: (d) => d < new Date(new Date().setHours(0,0,0,0)) }
    },
    endPickerOptions() {
      return {
        disabledDate: (d) => {
          if (this.reserveForm.startTime) {
            return d < new Date(this.reserveForm.startTime)
          }
          return d < new Date(new Date().setHours(0,0,0,0))
        }
      }
    }
  },
  mounted() {
    this.fetch()
  },
  methods: {
    fetch() {
      getSpaces(this.query).then(res => {
        this.list = res.data || []
      })
    },
    resetQuery() {
      this.query = { status: null, floor: null }
      this.fetch()
    },
    openReserve(row) {
      this.reserveForm = { spaceId: row.id, spaceNo: row.spaceNo, floor: row.floor, startTime: '', endTime: '' }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.reserveForm && this.$refs.reserveForm.clearValidate()
      })
    },
    submitReserve() {
      this.$refs.reserveForm.validate(valid => {
        if (!valid) return
        if (new Date(this.reserveForm.startTime) >= new Date(this.reserveForm.endTime)) {
          this.$message.warning('结束时间必须晚于开始时间')
          return
        }
        this.submitting = true
        createReservation({
          spaceId: this.reserveForm.spaceId,
          startTime: this.reserveForm.startTime,
          endTime: this.reserveForm.endTime
        }).then(() => {
          this.$message.success('预约成功！请在预约时间内前往停车。')
          this.dialogVisible = false
          this.fetch()
        }).catch(e => {
          this.$message.error(e.message || '预约失败')
        }).finally(() => { this.submitting = false })
      })
    }
  }
}
</script>
<style scoped>
.summary-card >>> .el-card__body {
  padding: 16px;
}
</style>
