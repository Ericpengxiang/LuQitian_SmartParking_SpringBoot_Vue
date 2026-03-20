<template>
  <div>
    <h2 style="margin-bottom:20px">数据统计概览</h2>
    <el-row :gutter="20" style="margin-bottom:20px">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#e6f0ff"><i class="el-icon-location" style="color:#409EFF;font-size:28px"></i></div>
          <div class="stat-info">
            <div class="stat-label">总车位数</div>
            <div class="stat-value" style="color:#409EFF">{{ dashboard.totalSpaces || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#e6ffe6"><i class="el-icon-circle-check" style="color:#67C23A;font-size:28px"></i></div>
          <div class="stat-info">
            <div class="stat-label">空闲车位</div>
            <div class="stat-value" style="color:#67C23A">{{ dashboard.freeSpaces || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#fff3e0"><i class="el-icon-data-analysis" style="color:#E6A23C;font-size:28px"></i></div>
          <div class="stat-info">
            <div class="stat-label">车位利用率</div>
            <div class="stat-value" style="color:#E6A23C">{{ dashboard.utilizationRate || 0 }}%</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#ffe6e6"><i class="el-icon-money" style="color:#F56C6C;font-size:28px"></i></div>
          <div class="stat-info">
            <div class="stat-label">累计收入(元)</div>
            <div class="stat-value" style="color:#F56C6C">{{ dashboard.totalRevenue || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-bottom:20px">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#f0e6ff"><i class="el-icon-document" style="color:#9B59B6;font-size:28px"></i></div>
          <div class="stat-info">
            <div class="stat-label">总预约数</div>
            <div class="stat-value" style="color:#9B59B6">{{ dashboard.totalReservations || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#e6fff0"><i class="el-icon-success" style="color:#1ABC9C;font-size:28px"></i></div>
          <div class="stat-info">
            <div class="stat-label">已完成预约</div>
            <div class="stat-value" style="color:#1ABC9C">{{ dashboard.completedReservations || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#ffe6f0"><i class="el-icon-s-order" style="color:#E91E63;font-size:28px"></i></div>
          <div class="stat-info">
            <div class="stat-label">占用车位</div>
            <div class="stat-value" style="color:#E91E63">{{ dashboard.occupiedSpaces || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background:#e6f5ff"><i class="el-icon-time" style="color:#2196F3;font-size:28px"></i></div>
          <div class="stat-info">
            <div class="stat-label">预约中车位</div>
            <div class="stat-value" style="color:#2196F3">{{ dashboard.reservedSpaces || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <div slot="header" style="display:flex;align-items:center;justify-content:space-between">
            <span>近7日收入趋势</span>
            <el-tag type="success" size="small">元/天</el-tag>
          </div>
          <div ref="revenueChart" style="height:300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header" style="display:flex;align-items:center;justify-content:space-between">
            <span>近7日预约数量</span>
            <el-tag type="primary" size="small">次/天</el-tag>
          </div>
          <div ref="reservationChart" style="height:300px"></div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" style="margin-top:20px">
      <el-col :span="12">
        <el-card>
          <div slot="header">车位状态分布</div>
          <div ref="spaceStatusChart" style="height:260px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header">系统信息</div>
          <el-descriptions :column="1" border style="margin-top:10px">
            <el-descriptions-item label="系统名称">智慧停车管理系统</el-descriptions-item>
            <el-descriptions-item label="版本">v1.0.0</el-descriptions-item>
            <el-descriptions-item label="总车位数">{{ dashboard.totalSpaces || 0 }} 个</el-descriptions-item>
            <el-descriptions-item label="空闲率">{{ freeRate }}%</el-descriptions-item>
            <el-descriptions-item label="预约完成率">{{ completionRate }}%</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>
<script>
import * as echarts from 'echarts'
import { getDashboard, getRevenue, getReservationTrend } from '@/api/statistics'
export default {
  data() {
    return { dashboard: {} }
  },
  computed: {
    freeRate() {
      const total = this.dashboard.totalSpaces || 0
      const free = this.dashboard.freeSpaces || 0
      if (total === 0) return 0
      return Math.round(free * 100 / total * 100) / 100
    },
    completionRate() {
      const total = this.dashboard.totalReservations || 0
      const completed = this.dashboard.completedReservations || 0
      if (total === 0) return 0
      return Math.round(completed * 100 / total * 100) / 100
    }
  },
  mounted() {
    this.fetchDashboard()
    this.fetchCharts()
  },
  methods: {
    fetchDashboard() {
      getDashboard().then(res => {
        this.dashboard = res.data || {}
        this.$nextTick(() => {
          this.renderSpaceStatusChart()
        })
      })
    },
    fetchCharts() {
      getRevenue(7).then(res => {
        const data = res.data || []
        const chart = echarts.init(this.$refs.revenueChart)
        chart.setOption({
          tooltip: { trigger: 'axis', formatter: '{b}<br/>收入: ¥{c}' },
          grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
          xAxis: { type: 'category', data: data.map(d => d.date.slice(5)), axisLabel: { fontSize: 11 } },
          yAxis: { type: 'value', name: '元', axisLabel: { formatter: '¥{value}' } },
          series: [{
            type: 'bar',
            data: data.map(d => d.amount),
            itemStyle: { color: '#409EFF' },
            barMaxWidth: 40
          }]
        })
      })
      getReservationTrend(7).then(res => {
        const data = res.data || []
        const chart = echarts.init(this.$refs.reservationChart)
        chart.setOption({
          tooltip: { trigger: 'axis', formatter: '{b}<br/>预约数: {c}次' },
          grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
          xAxis: { type: 'category', data: data.map(d => d.date.slice(5)), axisLabel: { fontSize: 11 } },
          yAxis: { type: 'value', name: '次', minInterval: 1 },
          series: [{
            type: 'line',
            data: data.map(d => d.count),
            smooth: true,
            symbol: 'circle',
            symbolSize: 8,
            itemStyle: { color: '#67C23A' }
          }]
        })
      })
    },
    renderSpaceStatusChart() {
      const chart = echarts.init(this.$refs.spaceStatusChart)
      const free = this.dashboard.freeSpaces || 0
      const occupied = this.dashboard.occupiedSpaces || 0
      const reserved = this.dashboard.reservedSpaces || 0
      chart.setOption({
        tooltip: { trigger: 'item', formatter: '{b}: {c}个 ({d}%)' },
        legend: { orient: 'vertical', right: '5%', top: 'center' },
        series: [{
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['40%', '50%'],
          data: [
            { value: free, name: '空闲', itemStyle: { color: '#67C23A' } },
            { value: occupied, name: '占用', itemStyle: { color: '#F56C6C' } },
            { value: reserved, name: '预约中', itemStyle: { color: '#E6A23C' } }
          ],
          label: { formatter: '{b}\n{c}个' }
        }]
      })
    }
  }
}
</script>
<style scoped>
.stat-card >>> .el-card__body {
  display: flex;
  align-items: center;
  padding: 20px;
}
.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
}
.stat-info {
  flex: 1;
}
.stat-label {
  font-size: 13px;
  color: #909399;
  margin-bottom: 6px;
}
.stat-value {
  font-size: 28px;
  font-weight: bold;
  line-height: 1;
}
</style>
