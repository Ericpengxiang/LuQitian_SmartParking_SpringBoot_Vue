<template>
  <div>
    <h2 style="margin-bottom:20px">车位管理</h2>
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px">
      <el-form inline>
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
          <el-button icon="el-icon-refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button type="primary" icon="el-icon-plus" @click="openAdd">新增车位</el-button>
    </div>

    <el-row :gutter="12" style="margin-bottom:16px">
      <el-col :span="6" v-for="s in statusSummary" :key="s.label">
        <el-card shadow="never" :style="'background:' + s.bg + ';border-color:' + s.border">
          <div style="display:flex;align-items:center">
            <i :class="s.icon" :style="'color:' + s.color + ';font-size:20px;margin-right:8px'"></i>
            <div>
              <div style="font-size:12px" :style="'color:' + s.color">{{ s.label }}</div>
              <div style="font-size:20px;font-weight:bold" :style="'color:' + s.color">{{ s.count }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-table :data="list" border stripe style="width:100%">
      <el-table-column prop="id" label="ID" width="70" align="center"/>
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
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template slot-scope="scope">{{ formatTime(scope.row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" align="center">
        <template slot-scope="scope">
          <el-button size="mini" icon="el-icon-edit" @click="openEdit(scope.row)">编辑</el-button>
          <el-button v-if="scope.row.status!==0" size="mini" type="success" @click="updateStatus(scope.row, 0)">设为空闲</el-button>
          <el-button size="mini" type="danger" icon="el-icon-delete" @click="del(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="margin-top:12px;text-align:right;color:#909399;font-size:13px">共 {{ list.length }} 个车位</div>

    <el-dialog :title="editId ? '编辑车位' : '新增车位'" :visible.sync="dialogVisible" width="420px">
      <el-form :model="form" :rules="rules" ref="form" label-width="90px">
        <el-form-item label="车位编号" prop="spaceNo">
          <el-input v-model="form.spaceNo" placeholder="如 A-001" maxlength="20"/>
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="form.floor" :min="1" :max="10" style="width:100%"/>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>
<script>
import { getSpaces, addSpace, updateSpace, updateSpaceStatus, deleteSpace } from '@/api/space'
export default {
  data() {
    return {
      query: { status: null, floor: null },
      list: [],
      floors: [1, 2, 3, 4, 5],
      dialogVisible: false,
      editId: null,
      form: { spaceNo: '', floor: 1 },
      rules: {
        spaceNo: [{ required: true, message: '请输入车位编号', trigger: 'blur' }],
        floor: [{ required: true, message: '请输入楼层', trigger: 'blur' }]
      },
      submitting: false
    }
  },
  computed: {
    statusSummary() {
      return [
        { label: '总车位', count: this.list.length, color: '#409EFF', bg: '#e6f0ff', border: '#b3d8ff', icon: 'el-icon-location' },
        { label: '空闲', count: this.list.filter(s => s.status === 0).length, color: '#67C23A', bg: '#f0f9eb', border: '#b3e19d', icon: 'el-icon-circle-check' },
        { label: '占用', count: this.list.filter(s => s.status === 1).length, color: '#F56C6C', bg: '#fef0f0', border: '#fbc4c4', icon: 'el-icon-remove-outline' },
        { label: '预约中', count: this.list.filter(s => s.status === 2).length, color: '#E6A23C', bg: '#fdf6ec', border: '#f5dab1', icon: 'el-icon-time' }
      ]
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
    openAdd() {
      this.editId = null
      this.form = { spaceNo: '', floor: 1 }
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.form && this.$refs.form.clearValidate())
    },
    openEdit(row) {
      this.editId = row.id
      this.form = { spaceNo: row.spaceNo, floor: row.floor }
      this.dialogVisible = true
    },
    submit() {
      this.$refs.form.validate(valid => {
        if (!valid) return
        this.submitting = true
        const fn = this.editId ? () => updateSpace(this.editId, this.form) : () => addSpace(this.form)
        fn().then(() => {
          this.$message.success('保存成功')
          this.dialogVisible = false
          this.fetch()
        }).catch(e => {
          this.$message.error(e.message || '操作失败')
        }).finally(() => { this.submitting = false })
      })
    },
    updateStatus(row, status) {
      this.$confirm(`确定将车位 ${row.spaceNo} 设为空闲？`, '提示', { type: 'warning' }).then(() => {
        updateSpaceStatus(row.id, status).then(() => {
          this.$message.success('状态已更新')
          this.fetch()
        })
      })
    },
    del(id) {
      this.$confirm('确定删除该车位？', '提示', { type: 'warning' }).then(() => {
        deleteSpace(id).then(() => {
          this.$message.success('已删除')
          this.fetch()
        }).catch(e => {
          this.$message.error(e.message || '删除失败')
        })
      })
    },
    formatTime(t) {
      if (!t) return '-'
      return new Date(t).toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-')
    }
  }
}
</script>
<style scoped>
.el-card >>> .el-card__body {
  padding: 14px 16px;
}
</style>
