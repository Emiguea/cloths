<template>
  <div class="inventory-alert-list">
    <el-card>
      <div slot="header">
        <span>库存预警列表</span>
        <el-button
          type="primary"
          size="small"
          style="margin-left: 10px;"
          @click="handleManualCheck"
          v-permission="'inventory:handle'"
        >手动检查</el-button>
      </div>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="预警状态">
          <el-select v-model="searchForm.alertStatus" placeholder="请选择" clearable>
            <el-option label="活动预警" value="ACTIVE"></el-option>
            <el-option label="已解决" value="RESOLVED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="searchForm.handleStatus" placeholder="请选择" clearable>
            <el-option label="待处理" value="PENDING"></el-option>
            <el-option label="处理中" value="PROCESSING"></el-option>
            <el-option label="已完成" value="DONE"></el-option>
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
        <el-table-column prop="materialCode" label="物料编码" width="120"></el-table-column>
        <el-table-column prop="materialName" label="物料名称"></el-table-column>
        <el-table-column prop="currentStock" label="当前库存" width="100">
          <template slot-scope="scope">
            <span style="color: #F56C6C; font-weight: bold;">{{ scope.row.currentStock }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="safetyStock" label="安全库存" width="100">
          <template slot-scope="scope">
            <span style="color: #67C23A;">{{ scope.row.safetyStock }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="shortageQuantity" label="缺料数量" width="100">
          <template slot-scope="scope">
            <el-tag type="danger">{{ scope.row.shortageQuantity }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="alertLevel" label="预警级别" width="100">
          <template slot-scope="scope">
            <el-tag :type="getAlertLevelType(scope.row.alertLevel)">
              {{ getAlertLevelText(scope.row.alertLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="alertStatus" label="预警状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.alertStatus === 'ACTIVE' ? 'warning' : 'success'">
              {{ scope.row.alertStatus === 'ACTIVE' ? '活动' : '已解决' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handleStatus" label="处理状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getHandleStatusType(scope.row.handleStatus)">
              {{ getHandleStatusText(scope.row.handleStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="预警时间" width="180"></el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              @click="handleView(scope.row)"
            >详情</el-button>
            <el-button
              type="warning"
              size="mini"
              @click="handleProcess(scope.row)"
              v-permission="'inventory:handle'"
              :disabled="scope.row.handleStatus === 'DONE'"
            >处理</el-button>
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

    <el-dialog title="预警详情" :visible.sync="detailDialogVisible" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="物料编码">{{ currentAlert.materialCode }}</el-descriptions-item>
        <el-descriptions-item label="物料名称">{{ currentAlert.materialName }}</el-descriptions-item>
        <el-descriptions-item label="当前库存">
          <span style="color: #F56C6C; font-weight: bold;">{{ currentAlert.currentStock }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="安全库存">
          <span style="color: #67C23A;">{{ currentAlert.safetyStock }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="缺料数量">
          <el-tag type="danger">{{ currentAlert.shortageQuantity }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预警级别">
          <el-tag :type="getAlertLevelType(currentAlert.alertLevel)">
            {{ getAlertLevelText(currentAlert.alertLevel) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="预警状态" :span="2">
          <el-tag :type="currentAlert.alertStatus === 'ACTIVE' ? 'warning' : 'success'">
            {{ currentAlert.alertStatus === 'ACTIVE' ? '活动预警' : '已解决' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处理人">{{ currentAlert.handleUsername || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ currentAlert.handleTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理备注" :span="2">{{ currentAlert.handleRemark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="预警时间">{{ currentAlert.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog title="处理预警" :visible.sync="processDialogVisible" width="500px">
      <el-form :model="processForm" :rules="processRules" ref="processForm" label-width="100px">
        <el-form-item label="处理备注" prop="remark">
          <el-input
            type="textarea"
            :rows="4"
            v-model="processForm.remark"
            placeholder="请输入处理备注"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProcess">确认处理</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getInventoryAlertList, handleAlert, manualCheck } from '@/api/inventoryAlert'

export default {
  name: 'InventoryAlertList',
  data() {
    return {
      loading: false,
      searchForm: {
        alertStatus: '',
        handleStatus: ''
      },
      tableData: [],
      pageInfo: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      detailDialogVisible: false,
      processDialogVisible: false,
      currentAlert: {},
      processForm: {
        remark: ''
      },
      processRules: {
        remark: [
          { required: true, message: '请输入处理备注', trigger: 'blur' }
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
          pageSize: this.pageInfo.pageSize,
          ...this.searchForm
        }
        Object.keys(params).forEach(key => {
          if (params[key] === '' || params[key] === null) {
            delete params[key]
          }
        })
        const res = await getInventoryAlertList(params)
        this.tableData = res.data.records || []
        this.pageInfo.total = res.data.total || 0
      } catch (error) {
        console.error('加载预警列表失败:', error)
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
        alertStatus: '',
        handleStatus: ''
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
    handleView(row) {
      this.currentAlert = { ...row }
      this.detailDialogVisible = true
    },
    handleProcess(row) {
      this.currentAlert = { ...row }
      this.processForm.remark = ''
      this.processDialogVisible = true
    },
    async submitProcess() {
      this.$refs.processForm.validate(async (valid) => {
        if (valid) {
          try {
            await handleAlert(this.currentAlert.id, { remark: this.processForm.remark })
            this.$message.success('处理成功')
            this.processDialogVisible = false
            this.loadData()
          } catch (error) {
            console.error('处理预警失败:', error)
            this.$message.error('处理失败')
          }
        }
      })
    },
    async handleManualCheck() {
      try {
        await manualCheck()
        this.$message.success('检查完成')
        this.loadData()
      } catch (error) {
        console.error('手动检查失败:', error)
        this.$message.error('检查失败')
      }
    },
    getAlertLevelType(level) {
      const typeMap = {
        'WARNING': 'warning',
        'CRITICAL': 'danger'
      }
      return typeMap[level] || 'info'
    },
    getAlertLevelText(level) {
      const textMap = {
        'WARNING': '一般预警',
        'CRITICAL': '紧急预警'
      }
      return textMap[level] || level
    },
    getHandleStatusType(status) {
      const typeMap = {
        'PENDING': 'danger',
        'PROCESSING': 'warning',
        'DONE': 'success'
      }
      return typeMap[status] || 'info'
    },
    getHandleStatusText(status) {
      const textMap = {
        'PENDING': '待处理',
        'PROCESSING': '处理中',
        'DONE': '已完成'
      }
      return textMap[status] || status
    }
  }
}
</script>

<style scoped>
.inventory-alert-list {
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
