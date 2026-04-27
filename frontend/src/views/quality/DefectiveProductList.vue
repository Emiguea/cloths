<template>
  <div class="defective-product-list">
    <el-card>
      <div slot="header">
        <span>不合格品管理</span>
        <el-button
          type="primary"
          size="small"
          style="margin-left: 10px;"
          @click="handleAdd"
          v-permission="'quality:defective'"
        >新增不合格品</el-button>
      </div>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="批次号">
          <el-input v-model="searchForm.batchNo" placeholder="请输入批次号" clearable></el-input>
        </el-form-item>
        <el-form-item label="操作员工号">
          <el-input v-model="searchForm.workerCode" placeholder="请输入工号" clearable></el-input>
        </el-form-item>
        <el-form-item label="不合格原因">
          <el-input v-model="searchForm.defectiveReason" placeholder="请输入原因" clearable></el-input>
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
        <el-table-column prop="processName" label="工序名称" width="120"></el-table-column>
        <el-table-column prop="defectiveCode" label="不合格品编号" width="120"></el-table-column>
        <el-table-column prop="defectiveReason" label="不合格原因"></el-table-column>
        <el-table-column prop="defectiveQuantity" label="不合格数量" width="100">
          <template slot-scope="scope">
            <el-tag type="danger">{{ scope.row.defectiveQuantity }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="workerName" label="操作员工" width="100"></el-table-column>
        <el-table-column prop="handleMethod" label="处理方式" width="100">
          <template slot-scope="scope">
            <el-tag :type="getHandleMethodType(scope.row.handleMethod)">
              {{ getHandleMethodText(scope.row.handleMethod) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="录入时间" width="180"></el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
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
              v-permission="'quality:defective'"
            >编辑</el-button>
            <el-button
              type="danger"
              size="mini"
              @click="handleDelete(scope.row)"
              v-permission="'quality:defective'"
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
            <el-form-item label="质检记录ID">
              <el-input-number v-model="form.inspectionId" :min="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="订单ID">
              <el-input-number v-model="form.orderId" :min="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="工序进度ID">
              <el-input-number v-model="form.progressId" :min="1" style="width: 100%;"></el-input-number>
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
            <el-form-item label="不合格品编号">
              <el-input v-model="form.defectiveCode" placeholder="请输入不合格品编号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="操作员工号">
              <el-input v-model="form.workerCode" placeholder="请输入操作员工号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="操作员工姓名">
              <el-input v-model="form.workerName" placeholder="请输入操作员工姓名"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="不合格数量" prop="defectiveQuantity">
              <el-input-number v-model="form.defectiveQuantity" :min="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="处理方式">
              <el-select v-model="form.handleMethod" placeholder="请选择处理方式" style="width: 100%;">
                <el-option label="返工" value="REWORK"></el-option>
                <el-option label="报废" value="SCRAP"></el-option>
                <el-option label="已返工" value="REWORKED"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="不合格原因" prop="defectiveReason">
          <el-input
            type="textarea"
            :rows="2"
            v-model="form.defectiveReason"
            placeholder="请输入不合格原因"
          ></el-input>
        </el-form-item>
        <el-form-item label="处理结果">
          <el-input
            type="textarea"
            :rows="2"
            v-model="form.handleResult"
            placeholder="请输入处理结果"
          ></el-input>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            type="textarea"
            :rows="2"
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

    <el-dialog title="不合格品详情" :visible.sync="detailDialogVisible" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="批次号">{{ currentDefective.batchNo }}</el-descriptions-item>
        <el-descriptions-item label="工序名称">{{ currentDefective.processName }}</el-descriptions-item>
        <el-descriptions-item label="不合格品编号">{{ currentDefective.defectiveCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="不合格数量">
          <el-tag type="danger">{{ currentDefective.defectiveQuantity }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="操作员工号">{{ currentDefective.workerCode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作员工姓名">{{ currentDefective.workerName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理方式">
          <el-tag :type="getHandleMethodType(currentDefective.handleMethod)">
            {{ getHandleMethodText(currentDefective.handleMethod) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="录入时间">{{ currentDefective.createTime }}</el-descriptions-item>
        <el-descriptions-item label="不合格原因" :span="2">{{ currentDefective.defectiveReason || '-' }}</el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2">{{ currentDefective.handleResult || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentDefective.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import {
  getDefectiveProductList,
  getDefectiveProductById,
  createDefectiveProduct,
  updateDefectiveProduct,
  deleteDefectiveProduct
} from '@/api/defectiveProduct'

export default {
  name: 'DefectiveProductList',
  data() {
    return {
      loading: false,
      searchForm: {
        batchNo: '',
        workerCode: '',
        defectiveReason: ''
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
      dialogTitle: '新增不合格品',
      currentDefective: {},
      form: {
        id: null,
        batchNo: '',
        inspectionId: null,
        orderId: null,
        progressId: null,
        processName: '',
        defectiveCode: '',
        defectiveReason: '',
        defectiveQuantity: 1,
        workerCode: '',
        workerName: '',
        handleMethod: '',
        handleResult: '',
        remark: ''
      },
      rules: {
        batchNo: [
          { required: true, message: '请输入批次号', trigger: 'blur' }
        ],
        defectiveReason: [
          { required: true, message: '请输入不合格原因', trigger: 'blur' }
        ],
        defectiveQuantity: [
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
        const res = await getDefectiveProductList(params)
        this.tableData = res.data.records || []
        this.pageInfo.total = res.data.total || 0
      } catch (error) {
        console.error('加载不合格品列表失败:', error)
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
        workerCode: '',
        defectiveReason: ''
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
      this.dialogTitle = '新增不合格品'
      this.form = {
        id: null,
        batchNo: '',
        inspectionId: null,
        orderId: null,
        progressId: null,
        processName: '',
        defectiveCode: '',
        defectiveReason: '',
        defectiveQuantity: 1,
        workerCode: '',
        workerName: '',
        handleMethod: '',
        handleResult: '',
        remark: ''
      }
      this.dialogVisible = true
    },
    async handleEdit(row) {
      this.isEdit = true
      this.dialogTitle = '编辑不合格品'
      try {
        const res = await getDefectiveProductById(row.id)
        this.form = { ...res.data }
      } catch (error) {
        console.error('获取不合格品详情失败:', error)
        this.$message.error('获取不合格品详情失败')
        return
      }
      this.dialogVisible = true
    },
    handleView(row) {
      this.currentDefective = { ...row }
      this.detailDialogVisible = true
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除该不合格品记录吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteDefectiveProduct(row.id)
        this.$message.success('删除成功')
        this.loadData()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除不合格品记录失败:', error)
          this.$message.error('删除失败')
        }
      }
    },
    async handleSubmit() {
      this.$refs.form.validate(async (valid) => {
        if (valid) {
          try {
            if (this.isEdit) {
              await updateDefectiveProduct(this.form)
              this.$message.success('更新成功')
            } else {
              await createDefectiveProduct(this.form)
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
    }
  }
}
</script>

<style scoped>
.defective-product-list {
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
