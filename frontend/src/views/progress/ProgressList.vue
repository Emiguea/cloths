<template>
  <div class="progress-list">
    <el-card>
      <div slot="header">
        <span>生产进度跟踪</span>
        <el-button
          type="primary"
          size="small"
          style="margin-left: 10px;"
          @click="handleAdd"
          v-permission="'progress:create'"
        >新增工序</el-button>
      </div>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单ID">
          <el-input v-model="searchForm.orderId" placeholder="请输入订单ID" clearable></el-input>
        </el-form-item>
        <el-form-item label="工序状态">
          <el-select v-model="searchForm.status" placeholder="请选择工序状态" clearable>
            <el-option label="待开始" value="PENDING"></el-option>
            <el-option label="进行中" value="IN_PROGRESS"></el-option>
            <el-option label="已完成" value="COMPLETED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table
        :data="tableData"
        style="width: 100%"
        v-loading="loading"
      >
        <el-table-column prop="orderId" label="订单ID" width="100"></el-table-column>
        <el-table-column prop="processName" label="工序名称" width="150"></el-table-column>
        <el-table-column prop="processOrder" label="工序顺序" width="80"></el-table-column>
        <el-table-column prop="plannedQuantity" label="计划数量" width="100"></el-table-column>
        <el-table-column prop="completedQuantity" label="已完成数量" width="120">
          <template slot-scope="scope">
            <span>{{ scope.row.completedQuantity || 0 }}</span>
            <el-progress
              :percentage="Math.round((scope.row.completedQuantity || 0) / scope.row.plannedQuantity * 100)"
              :stroke-width="8"
              style="margin-top: 5px;"
            ></el-progress>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="工序状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="workerName" label="负责人" width="100"></el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180"></el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180"></el-table-column>
        <el-table-column prop="remark" label="备注" width="150" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="success"
              size="mini"
              @click="handleStart(scope.row)"
              :disabled="scope.row.status !== 'PENDING'"
              v-permission="'progress:start'"
            >开始</el-button>
            <el-button
              type="primary"
              size="mini"
              @click="handleAddRecord(scope.row)"
              :disabled="scope.row.status !== 'IN_PROGRESS'"
              v-permission="'progress:report'"
            >报工</el-button>
            <el-button
              type="warning"
              size="mini"
              @click="handleComplete(scope.row)"
              :disabled="scope.row.status !== 'IN_PROGRESS'"
              v-permission="'progress:complete'"
            >完成</el-button>
            <el-button
              type="danger"
              size="mini"
              @click="handleDelete(scope.row)"
              v-permission="'progress:delete'"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pageInfo.pageNum"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageInfo.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pageInfo.total"
        ></el-pagination>
      </div>
    </el-card>

    <el-dialog title="新增工序进度" :visible.sync="progressDialogVisible" width="600px">
      <el-form :model="progressForm" :rules="progressRules" ref="progressForm" label-width="100px">
        <el-form-item label="订单ID" prop="orderId">
          <el-input-number v-model="progressForm.orderId" :min="1" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="工序名称" prop="processName">
          <el-input v-model="progressForm.processName" placeholder="请输入工序名称"></el-input>
        </el-form-item>
        <el-form-item label="工序顺序" prop="processOrder">
          <el-input-number v-model="progressForm.processOrder" :min="1" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="计划数量" prop="plannedQuantity">
          <el-input-number v-model="progressForm.plannedQuantity" :min="1" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="progressForm.workerName" placeholder="请输入负责人"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            type="textarea"
            :rows="3"
            v-model="progressForm.remark"
            placeholder="请输入备注信息"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="progressDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleProgressSubmit">确定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="产量报工" :visible.sync="recordDialogVisible" width="500px">
      <el-form :model="recordForm" :rules="recordRules" ref="recordForm" label-width="100px">
        <el-form-item label="产量数量" prop="quantity">
          <el-input-number v-model="recordForm.quantity" :min="1" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="操作人员" prop="workerName">
          <el-input v-model="recordForm.workerName" placeholder="请输入操作人员"></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            type="textarea"
            :rows="3"
            v-model="recordForm.remark"
            placeholder="请输入备注信息"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="recordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRecordSubmit">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getProgressList,
  createProgress,
  startProgress,
  completeProgress,
  deleteProgress
} from '@/api/progress'
import { createRecord } from '@/api/record'

export default {
  name: 'ProgressList',
  data() {
    return {
      loading: false,
      searchForm: {
        orderId: '',
        status: ''
      },
      tableData: [],
      pageInfo: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      progressDialogVisible: false,
      progressForm: {
        orderId: null,
        processName: '',
        processOrder: 1,
        plannedQuantity: 1,
        workerName: '',
        remark: ''
      },
      progressRules: {
        orderId: [
          { required: true, message: '请输入订单ID', trigger: 'blur' }
        ],
        processName: [
          { required: true, message: '请输入工序名称', trigger: 'blur' }
        ],
        processOrder: [
          { required: true, message: '请输入工序顺序', trigger: 'blur' }
        ],
        plannedQuantity: [
          { required: true, message: '请输入计划数量', trigger: 'blur' }
        ]
      },
      recordDialogVisible: false,
      currentProgress: null,
      recordForm: {
        orderId: null,
        processId: null,
        quantity: 1,
        workerName: '',
        remark: ''
      },
      recordRules: {
        quantity: [
          { required: true, message: '请输入产量数量', trigger: 'blur' }
        ]
      }
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const params = {
          pageNum: this.pageInfo.pageNum,
          pageSize: this.pageInfo.pageSize
        }
        if (this.searchForm.orderId) {
          params.orderId = this.searchForm.orderId
        }
        if (this.searchForm.status) {
          params.status = this.searchForm.status
        }
        const res = await getProgressList(params)
        this.tableData = res.data.records || []
        this.pageInfo.total = res.data.total || 0
      } catch (error) {
        console.error('加载进度列表失败:', error)
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.pageInfo.pageNum = 1
      this.loadData()
    },
    handleReset() {
      this.searchForm = {
        orderId: '',
        status: ''
      }
      this.handleSearch()
    },
    handleSizeChange(val) {
      this.pageInfo.pageSize = val
      this.loadData()
    },
    handleCurrentChange(val) {
      this.pageInfo.pageNum = val
      this.loadData()
    },
    handleAdd() {
      this.progressForm = {
        orderId: null,
        processName: '',
        processOrder: 1,
        plannedQuantity: 1,
        workerName: '',
        remark: ''
      }
      this.progressDialogVisible = true
    },
    async handleStart(row) {
      try {
        await this.$confirm('确定要开始该工序吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await startProgress(row.id)
        this.$message.success('开始成功')
        this.loadData()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('开始工序失败:', error)
          this.$message.error('开始失败')
        }
      }
    },
    handleAddRecord(row) {
      this.currentProgress = row
      this.recordForm = {
        orderId: row.orderId,
        processId: row.id,
        quantity: 1,
        workerName: row.workerName || '',
        remark: ''
      }
      this.recordDialogVisible = true
    },
    async handleComplete(row) {
      try {
        await this.$confirm('确定要完成该工序吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await completeProgress(row.id)
        this.$message.success('完成成功')
        this.loadData()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('完成工序失败:', error)
          this.$message.error('完成失败')
        }
      }
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除该工序进度吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteProgress(row.id)
        this.$message.success('删除成功')
        this.loadData()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除工序失败:', error)
          this.$message.error('删除失败')
        }
      }
    },
    async handleProgressSubmit() {
      this.$refs.progressForm.validate(async (valid) => {
        if (valid) {
          try {
            await createProgress(this.progressForm)
            this.$message.success('创建成功')
            this.progressDialogVisible = false
            this.loadData()
          } catch (error) {
            console.error('提交失败:', error)
            this.$message.error('提交失败')
          }
        }
      })
    },
    async handleRecordSubmit() {
      this.$refs.recordForm.validate(async (valid) => {
        if (valid) {
          try {
            await createRecord(this.recordForm)
            this.$message.success('报工成功')
            this.recordDialogVisible = false
            this.loadData()
          } catch (error) {
            console.error('报工失败:', error)
            this.$message.error('报工失败')
          }
        }
      })
    },
    getStatusType(status) {
      const statusMap = {
        'PENDING': 'info',
        'IN_PROGRESS': 'warning',
        'COMPLETED': 'success'
      }
      return statusMap[status] || 'info'
    },
    getStatusText(status) {
      const textMap = {
        'PENDING': '待开始',
        'IN_PROGRESS': '进行中',
        'COMPLETED': '已完成'
      }
      return textMap[status] || status
    }
  }
}
</script>

<style scoped>
.progress-list {
  padding: 0;
}

.search-form {
  margin-bottom: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
