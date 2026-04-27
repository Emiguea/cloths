<template>
  <div class="quality-trace">
    <el-card>
      <div slot="header">
        <span>质量追溯</span>
      </div>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="追溯类型">
          <el-select v-model="searchForm.traceType" placeholder="请选择追溯类型" style="width: 150px;">
            <el-option label="按批次号" value="batch"></el-option>
            <el-option label="按责任人" value="worker"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item :label="searchForm.traceType === 'batch' ? '批次号' : '责任人工号/姓名'">
          <el-input
            v-model="searchForm.keyword"
            :placeholder="searchForm.traceType === 'batch' ? '请输入批次号' : '请输入工号或姓名'"
            clearable
            style="width: 200px;"
          ></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch" v-permission="'quality:trace'">追溯查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <div v-if="traceResult.length > 0">
        <el-divider content-position="left">追溯结果</el-divider>
        
        <el-table
          :data="traceResult"
          style="width: 100%"
          row-class-name="trace-row"
        >
          <el-table-column prop="defective.defectiveCode" label="不合格品编号" width="150">
            <template slot-scope="scope">
              <span style="color: #F56C6C; font-weight: bold;">{{ scope.row.defective?.defectiveCode || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="defective.batchNo" label="批次号" width="150"></el-table-column>
          <el-table-column prop="defective.defectiveReason" label="不合格原因"></el-table-column>
          <el-table-column prop="defective.defectiveQuantity" label="不合格数量" width="100">
            <template slot-scope="scope">
              <el-tag type="danger">{{ scope.row.defective?.defectiveQuantity || 0 }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="defective.workerName" label="操作员工" width="100">
            <template slot-scope="scope">
              <span v-if="scope.row.defective?.workerName" style="color: #E6A23C;">
                {{ scope.row.defective.workerName }}
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="defective.workerCode" label="工号" width="100">
            <template slot-scope="scope">
              <span v-if="scope.row.defective?.workerCode" style="color: #E6A23C;">
                {{ scope.row.defective.workerCode }}
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="defective.handleMethod" label="处理方式" width="100">
            <template slot-scope="scope">
              <el-tag :type="getHandleMethodType(scope.row.defective?.handleMethod)">
                {{ getHandleMethodText(scope.row.defective?.handleMethod) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="相关信息" width="200">
            <template slot-scope="scope">
              <div class="trace-info">
                <div v-if="scope.row.order">
                  <span style="font-weight: bold;">订单:</span> {{ scope.row.order?.orderNo || '-' }}
                  <span style="margin-left: 10px;">{{ scope.row.order?.productName || '' }}</span>
                </div>
                <div v-if="scope.row.progress">
                  <span style="font-weight: bold;">工序:</span> {{ scope.row.progress?.processName || '-' }}
                </div>
                <div v-if="scope.row.inspection">
                  <span style="font-weight: bold;">检验:</span> {{ scope.row.inspection?.inspectorName || '-' }}
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="defective.createTime" label="录入时间" width="180"></el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template slot-scope="scope">
              <el-button
                type="primary"
                size="mini"
                @click="handleViewDetail(scope.row)"
                v-permission="'quality:trace'"
              >详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <el-empty v-else-if="hasSearched" description="未找到追溯记录"></el-empty>
      <el-empty v-else description="请输入追溯条件进行查询" :image-size="60"></el-empty>
    </el-card>

    <el-dialog title="追溯详情" :visible.sync="detailDialogVisible" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="批次号" :span="2">
          <span style="font-weight: bold; font-size: 16px;">{{ currentTrace.defective?.batchNo }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="不合格品编号">{{ currentTrace.defective?.defectiveCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="不合格数量">
          <el-tag type="danger">{{ currentTrace.defective?.defectiveQuantity || 0 }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="不合格原因" :span="2">{{ currentTrace.defective?.defectiveReason || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作员工号">{{ currentTrace.defective?.workerCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作员工姓名">{{ currentTrace.defective?.workerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理方式">
          <el-tag :type="getHandleMethodType(currentTrace.defective?.handleMethod)">
            {{ getHandleMethodText(currentTrace.defective?.handleMethod) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="录入时间">{{ currentTrace.defective?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2">{{ currentTrace.defective?.handleResult || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentTrace.defective?.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">关联订单信息</el-divider>
      <el-descriptions :column="2" border v-if="currentTrace.order">
        <el-descriptions-item label="订单编号">{{ currentTrace.order?.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="产品名称">{{ currentTrace.order?.productName }}</el-descriptions-item>
        <el-descriptions-item label="款号">{{ currentTrace.order?.styleNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="订单数量">{{ currentTrace.order?.orderQuantity }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag>{{ currentTrace.order?.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="下单日期">{{ currentTrace.order?.orderDate }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-else description="暂无关联订单信息" :image-size="40"></el-empty>
      
      <el-divider content-position="left">关联工序信息</el-divider>
      <el-descriptions :column="2" border v-if="currentTrace.progress">
        <el-descriptions-item label="工序名称">{{ currentTrace.progress?.processName }}</el-descriptions-item>
        <el-descriptions-item label="工序顺序">{{ currentTrace.progress?.processOrder }}</el-descriptions-item>
        <el-descriptions-item label="计划数量">{{ currentTrace.progress?.plannedQuantity }}</el-descriptions-item>
        <el-descriptions-item label="已完成数量">{{ currentTrace.progress?.completedQuantity }}</el-descriptions-item>
        <el-descriptions-item label="工序状态">
          <el-tag>{{ currentTrace.progress?.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="负责人">{{ currentTrace.progress?.workerName || '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-else description="暂无关联工序信息" :image-size="40"></el-empty>
      
      <el-divider content-position="left">关联质检信息</el-divider>
      <el-descriptions :column="2" border v-if="currentTrace.inspection">
        <el-descriptions-item label="抽检数量">{{ currentTrace.inspection?.inspectionQuantity }}</el-descriptions-item>
        <el-descriptions-item label="合格数量">{{ currentTrace.inspection?.qualifiedQuantity }}</el-descriptions-item>
        <el-descriptions-item label="不合格数量">{{ currentTrace.inspection?.unqualifiedQuantity }}</el-descriptions-item>
        <el-descriptions-item label="检验员">{{ currentTrace.inspection?.inspectorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="质检结果">
          <el-tag :type="getResultType(currentTrace.inspection?.inspectionResult)">
            {{ getResultText(currentTrace.inspection?.inspectionResult) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="质检时间">{{ currentTrace.inspection?.createTime }}</el-descriptions-item>
      </el-descriptions>
      <el-empty v-else description="暂无关联质检信息" :image-size="40"></el-empty>
    </el-dialog>
  </div>
</template>

<script>
import { getTraceByBatch, getTraceByWorker } from '@/api/defectiveProduct'

export default {
  name: 'QualityTrace',
  data() {
    return {
      searchForm: {
        traceType: 'batch',
        keyword: ''
      },
      traceResult: [],
      hasSearched: false,
      detailDialogVisible: false,
      currentTrace: {}
    }
  },
  methods: {
    async handleSearch() {
      if (!this.searchForm.keyword) {
        this.$message.warning('请输入追溯条件')
        return
      }
      
      this.hasSearched = true
      try {
        let res
        if (this.searchForm.traceType === 'batch') {
          res = await getTraceByBatch(this.searchForm.keyword)
        } else {
          res = await getTraceByWorker(this.searchForm.keyword)
        }
        this.traceResult = res.data || []
        if (this.traceResult.length === 0) {
          this.$message.info('未找到追溯记录')
        }
      } catch (error) {
        console.error('追溯查询失败:', error)
        this.$message.error('查询失败')
      }
    },
    handleReset() {
      this.searchForm = {
        traceType: 'batch',
        keyword: ''
      }
      this.traceResult = []
      this.hasSearched = false
    },
    handleViewDetail(row) {
      this.currentTrace = { ...row }
      this.detailDialogVisible = true
    },
    getHandleMethodType(method) {
      const typeMap = {
        'REWORK': 'warning',
        'SCRAP': 'danger',
        'REWORKED': 'success'
      }
      return typeMap[method] || 'info'
    },
    getHandleMethodText(method) {
      const textMap = {
        'REWORK': '返工',
        'SCRAP': '报废',
        'REWORKED': '已返工'
      }
      return textMap[method] || (method || '-')
    },
    getResultType(result) {
      const typeMap = {
        'QUALIFIED': 'success',
        'UNQUALIFIED': 'danger',
        'PENDING': 'info'
      }
      return typeMap[result] || 'info'
    },
    getResultText(result) {
      const textMap = {
        'QUALIFIED': '合格',
        'UNQUALIFIED': '不合格',
        'PENDING': '待检'
      }
      return textMap[result] || result
    }
  }
}
</script>

<style scoped>
.quality-trace {
  padding: 0;
}

.search-form {
  margin-bottom: 20px;
}

.trace-info {
  font-size: 12px;
  color: #606266;
}

.trace-info div {
  margin-bottom: 4px;
}

.trace-row {
  cursor: pointer;
}

.trace-row:hover {
  background-color: #f5f7fa;
}
</style>
