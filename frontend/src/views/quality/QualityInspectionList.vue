<template>
  <div class="quality-inspection-list">
    <el-card>
      <div slot="header">
        <span>质检记录</span>
        <el-button
          type="primary"
          size="small"
          style="margin-left: 10px;"
          @click="handleAdd"
          v-permission="'quality:inspection'"
        >新增质检</el-button>
      </div>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="批次号">
          <el-input v-model="searchForm.batchNo" placeholder="请输入批次号" clearable></el-input>
        </el-form-item>
        <el-form-item label="订单ID">
          <el-input v-model="searchForm.orderId" placeholder="请输入订单ID" clearable></el-input>
        </el-form-item>
        <el-form-item label="质检结果">
          <el-select v-model="searchForm.result" placeholder="请选择" clearable>
            <el-option label="合格" value="QUALIFIED"></el-option>
            <el-option label="不合格" value="UNQUALIFIED"></el-option>
            <el-option label="待检" value="PENDING"></el-option>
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
        <el-table-column prop="batchNo" label="批次号" width="150"></el-table-column>
        <el-table-column prop="orderId" label="订单ID" width="80"></el-table-column>
        <el-table-column prop="processName" label="工序名称" width="120"></el-table-column>
        <el-table-column prop="inspectionQuantity" label="抽检数量" width="100"></el-table-column>
        <el-table-column prop="qualifiedQuantity" label="合格数量" width="100">
          <template slot-scope="scope">
            <span style="color: #67C23A;">{{ scope.row.qualifiedQuantity }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="unqualifiedQuantity" label="不合格数量" width="100">
          <template slot-scope="scope">
            <span v-if="scope.row.unqualifiedQuantity > 0" style="color: #F56C6C; font-weight: bold;">
              {{ scope.row.unqualifiedQuantity }}
            </span>
            <span v-else>0</span>
          </template>
        </el-table-column>
        <el-table-column prop="inspectionResult" label="质检结果" width="100">
          <template slot-scope="scope">
            <el-tag :type="getResultType(scope.row.inspectionResult)">
              {{ getResultText(scope.row.inspectionResult) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="inspectorName" label="检验员" width="100"></el-table-column>
        <el-table-column prop="createTime" label="质检时间" width="180"></el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              @click="handleView(scope.row)"
            >详情</el-button>
            <el-button
              type="warning"
              size="mini"
              @click="handleEdit(scope.row)"
              v-permission="'quality:inspection'"
            >编辑</el-button>
            <el-button
              type="danger"
              size="mini"
              @click="handleDelete(scope.row)"
              v-permission="'quality:inspection'"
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="form" :rules="rules" ref="form" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="批次号" prop="batchNo">
              <el-input v-model="form.batchNo" placeholder="请输入批次号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="订单ID">
              <el-input-number v-model="form.orderId" :min="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="工序名称">
              <el-input v-model="form.processName" placeholder="请输入工序名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工序进度ID">
              <el-input-number v-model="form.progressId" :min="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="抽检数量" prop="inspectionQuantity">
              <el-input-number v-model="form.inspectionQuantity" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="合格数量" prop="qualifiedQuantity">
              <el-input-number v-model="form.qualifiedQuantity" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="不合格数量" prop="unqualifiedQuantity">
              <el-input-number v-model="form.unqualifiedQuantity" :min="0" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="检验员工号">
              <el-input v-model="form.inspectorCode" placeholder="请输入检验员工号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="检验员姓名">
              <el-input v-model="form.inspectorName" placeholder="请输入检验员姓名"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注">
          <el-input
            type="textarea"
            :rows="3"
            v-model="form.remark"
            placeholder="请输入备注信息"
          ></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </span>
    </el-dialog>

    <el-dialog title="质检详情" :visible.sync="detailDialogVisible" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="批次号">{{ currentRecord.batchNo }}</el-descriptions-item>
        <el-descriptions-item label="订单ID">{{ currentRecord.orderId }}</el-descriptions-item>
        <el-descriptions-item label="工序名称">{{ currentRecord.processName }}</el-descriptions-item>
        <el-descriptions-item label="抽检数量">{{ currentRecord.inspectionQuantity }}</el-descriptions-item>
        <el-descriptions-item label="合格数量">
          <span style="color: #67C23A;">{{ currentRecord.qualifiedQuantity }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="不合格数量">
          <span v-if="currentRecord.unqualifiedQuantity > 0" style="color: #F56C6C; font-weight: bold;">
            {{ currentRecord.unqualifiedQuantity }}
          </span>
          <span v-else>0</span>
        </el-descriptions-item>
        <el-descriptions-item label="质检结果">
          <el-tag :type="getResultType(currentRecord.inspectionResult)">
            {{ getResultText(currentRecord.inspectionResult) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="检验员">{{ currentRecord.inspectorName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentRecord.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="质检时间">{{ currentRecord.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import {
  getQualityInspectionList,
  getQualityInspectionById,
  createQualityInspection,
  updateQualityInspection,
  deleteQualityInspection
} from '@/api/qualityInspection'

export default {
  name: 'QualityInspectionList',
  data() {
    return {
      loading: false,
      searchForm: {
        batchNo: '',
        orderId: '',
        result: ''
      },
      tableData: [],
      pageInfo: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      dialogVisible: false,
      detailDialogVisible: false,
      isEdit: false,
      dialogTitle: '新增质检',
      currentRecord: {},
      form: {
        id: null,
        batchNo: '',
        orderId: null,
        progressId: null,
        processName: '',
        inspectionQuantity: 0,
        qualifiedQuantity: 0,
        unqualifiedQuantity: 0,
        inspectionResult: 'PENDING',
        inspectorCode: '',
        inspectorName: '',
        remark: ''
      },
      rules: {
        batchNo: [
          { required: true, message: '请输入批次号', trigger: 'blur' }
        ],
        inspectionQuantity: [
          { required: true, message: '请输入抽检数量', trigger: 'blur' }
        ],
        qualifiedQuantity: [
          { required: true, message: '请输入合格数量', trigger: 'blur' }
        ],
        unqualifiedQuantity: [
          { required: true, message: '请输入不合格数量', trigger: 'blur' }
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
        const res = await getQualityInspectionList(params)
        this.tableData = res.data.records || []
        this.pageInfo.total = res.data.total || 0
      } catch (error) {
        console.error('加载质检记录失败:', error)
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
        batchNo: '',
        orderId: '',
        result: ''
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
      this.isEdit = false
      this.dialogTitle = '新增质检'
      this.form = {
        id: null,
        batchNo: '',
        orderId: null,
        progressId: null,
        processName: '',
        inspectionQuantity: 0,
        qualifiedQuantity: 0,
        unqualifiedQuantity: 0,
        inspectionResult: 'PENDING',
        inspectorCode: '',
        inspectorName: '',
        remark: ''
      }
      this.dialogVisible = true
    },
    async handleEdit(row) {
      this.isEdit = true
      this.dialogTitle = '编辑质检'
      try {
        const res = await getQualityInspectionById(row.id)
        this.form = { ...res.data }
      } catch (error) {
        console.error('获取质检详情失败:', error)
        this.$message.error('获取质检详情失败')
        return
      }
      this.dialogVisible = true
    },
    handleView(row) {
      this.currentRecord = { ...row }
      this.detailDialogVisible = true
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除该质检记录吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteQualityInspection(row.id)
        this.$message.success('删除成功')
        this.loadData()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除质检记录失败:', error)
          this.$message.error('删除失败')
        }
      }
    },
    async handleSubmit() {
      this.$refs.form.validate(async (valid) => {
        if (valid) {
          if (this.form.qualifiedQuantity + this.form.unqualifiedQuantity >= this.form.inspectionQuantity) {
            this.form.inspectionResult = this.form.unqualifiedQuantity > 0 ? 'UNQUALIFIED' : 'QUALIFIED'
          }
          try {
            if (this.isEdit) {
              await updateQualityInspection(this.form)
              this.$message.success('更新成功')
            } else {
              await createQualityInspection(this.form)
              this.$message.success('创建成功')
            }
            this.dialogVisible = false
            this.loadData()
          } catch (error) {
            console.error('提交失败:', error)
            this.$message.error('提交失败')
          }
        }
      })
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
.quality-inspection-list {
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
