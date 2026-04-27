<template>
  <div class="order-list">
    <el-card>
      <div slot="header">
        <span>生产订单管理</span>
        <el-button
          type="primary"
          size="small"
          style="margin-left: 10px;"
          @click="handleAdd"
          v-permission="'order:create'"
        >新增订单</el-button>
        <el-button
          type="danger"
          size="small"
          style="margin-left: 10px;"
          @click="handleBatchDelete"
          :disabled="selectedIds.length === 0"
          v-permission="'order:delete'"
        >批量删除</el-button>
      </div>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="订单编号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单编号" clearable></el-input>
        </el-form-item>
        <el-form-item label="产品名称">
          <el-input v-model="searchForm.productName" placeholder="请输入产品名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="请选择订单状态" clearable>
            <el-option label="待处理" value="PENDING"></el-option>
            <el-option label="生产中" value="PRODUCING"></el-option>
            <el-option label="已完成" value="COMPLETED"></el-option>
            <el-option label="已交付" value="DELIVERED"></el-option>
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
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="orderNo" label="订单编号" width="150"></el-table-column>
        <el-table-column prop="productName" label="产品名称"></el-table-column>
        <el-table-column prop="styleNo" label="款号" width="120"></el-table-column>
        <el-table-column prop="color" label="颜色" width="80"></el-table-column>
        <el-table-column prop="size" label="尺码" width="80"></el-table-column>
        <el-table-column prop="orderQuantity" label="订单数量" width="100"></el-table-column>
        <el-table-column prop="completedQuantity" label="已完成数量" width="100">
          <template slot-scope="scope">
            <span>{{ scope.row.completedQuantity || 0 }}</span>
            <el-progress
              :percentage="Math.round((scope.row.completedQuantity || 0) / scope.row.orderQuantity * 100)"
              :stroke-width="8"
              style="margin-top: 5px;"
            ></el-progress>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="100">
          <template slot-scope="scope">
            <el-rate v-model="scope.row.priority" disabled text-color="#ff9900"></el-rate>
          </template>
        </el-table-column>
        <el-table-column prop="orderDate" label="下单日期" width="120"></el-table-column>
        <el-table-column prop="deliveryDate" label="交货日期" width="120"></el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              @click="handleEdit(scope.row)"
              v-permission="'order:update'"
            >编辑</el-button>
            <el-button
              type="danger"
              size="mini"
              @click="handleDelete(scope.row)"
              v-permission="'order:delete'"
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="700px">
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="订单编号" prop="orderNo">
              <el-input v-model="form.orderNo" :disabled="isEdit" placeholder="自动生成"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品名称" prop="productName">
              <el-input v-model="form.productName" placeholder="请输入产品名称"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="款号">
              <el-input v-model="form.styleNo" placeholder="请输入款号"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="颜色">
              <el-input v-model="form.color" placeholder="请输入颜色"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="尺码">
              <el-input v-model="form.size" placeholder="请输入尺码"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="订单数量" prop="orderQuantity">
              <el-input-number v-model="form.orderQuantity" :min="1" style="width: 100%;"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="下单日期" prop="orderDate">
              <el-date-picker
                v-model="form.orderDate"
                type="date"
                placeholder="选择日期"
                value-format="yyyy-MM-dd"
                style="width: 100%;"
              ></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="交货日期">
              <el-date-picker
                v-model="form.deliveryDate"
                type="date"
                placeholder="选择日期"
                value-format="yyyy-MM-dd"
                style="width: 100%;"
              ></el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="客户名称">
              <el-input v-model="form.customerName" placeholder="请输入客户名称"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="订单状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择订单状态" style="width: 100%;">
                <el-option label="待处理" value="PENDING"></el-option>
                <el-option label="生产中" value="PRODUCING"></el-option>
                <el-option label="已完成" value="COMPLETED"></el-option>
                <el-option label="已交付" value="DELIVERED"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="优先级" prop="priority">
              <el-rate v-model="form.priority" :max="5" show-text text-color="#ff9900"></el-rate>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row>
          <el-col :span="24">
            <el-form-item label="备注">
              <el-input
                type="textarea"
                :rows="3"
                v-model="form.remark"
                placeholder="请输入备注信息"
              ></el-input>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import {
  getOrderList,
  getOrderById,
  createOrder,
  updateOrder,
  deleteOrder,
  batchDeleteOrders,
  generateOrderNo
} from '@/api/order'

export default {
  name: 'OrderList',
  data() {
    return {
      loading: false,
      searchForm: {
        orderNo: '',
        productName: '',
        status: ''
      },
      tableData: [],
      pageInfo: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      selectedIds: [],
      dialogVisible: false,
      isEdit: false,
      dialogTitle: '新增订单',
      form: {
        id: null,
        orderNo: '',
        productName: '',
        styleNo: '',
        color: '',
        size: '',
        orderQuantity: 1,
        completedQuantity: 0,
        orderDate: '',
        deliveryDate: '',
        customerName: '',
        status: 'PENDING',
        priority: 1,
        remark: ''
      },
      rules: {
        orderNo: [
          { required: true, message: '请输入订单编号', trigger: 'blur' }
        ],
        productName: [
          { required: true, message: '请输入产品名称', trigger: 'blur' }
        ],
        orderQuantity: [
          { required: true, message: '请输入订单数量', trigger: 'blur' }
        ],
        orderDate: [
          { required: true, message: '请选择下单日期', trigger: 'change' }
        ],
        status: [
          { required: true, message: '请选择订单状态', trigger: 'change' }
        ],
        priority: [
          { required: true, message: '请选择优先级', trigger: 'change' }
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
        const res = await getOrderList({
          pageNum: this.pageInfo.pageNum,
          pageSize: this.pageInfo.pageSize,
          ...this.searchForm
        })
        this.tableData = res.data.records || []
        this.pageInfo.total = res.data.total || 0
      } catch (error) {
        console.error('加载订单列表失败:', error)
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
        orderNo: '',
        productName: '',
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
    handleSelectionChange(val) {
      this.selectedIds = val.map(item => item.id)
    },
    async handleAdd() {
      this.isEdit = false
      this.dialogTitle = '新增订单'
      this.form = {
        id: null,
        orderNo: '',
        productName: '',
        styleNo: '',
        color: '',
        size: '',
        orderQuantity: 1,
        completedQuantity: 0,
        orderDate: '',
        deliveryDate: '',
        customerName: '',
        status: 'PENDING',
        priority: 1,
        remark: ''
      }
      try {
        const res = await generateOrderNo()
        this.form.orderNo = res.data
      } catch (error) {
        console.error('生成订单编号失败:', error)
      }
      this.dialogVisible = true
    },
    async handleEdit(row) {
      this.isEdit = true
      this.dialogTitle = '编辑订单'
      try {
        const res = await getOrderById(row.id)
        this.form = { ...res.data }
      } catch (error) {
        console.error('获取订单详情失败:', error)
        this.$message.error('获取订单详情失败')
        return
      }
      this.dialogVisible = true
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除该订单吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteOrder(row.id)
        this.$message.success('删除成功')
        this.loadData()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除订单失败:', error)
          this.$message.error('删除失败')
        }
      }
    },
    async handleBatchDelete() {
      try {
        await this.$confirm(`确定要删除选中的 ${this.selectedIds.length} 个订单吗?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await batchDeleteOrders(this.selectedIds)
        this.$message.success('批量删除成功')
        this.selectedIds = []
        this.loadData()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除订单失败:', error)
          this.$message.error('批量删除失败')
        }
      }
    },
    async handleSubmit() {
      this.$refs.form.validate(async (valid) => {
        if (valid) {
          try {
            if (this.isEdit) {
              await updateOrder(this.form)
              this.$message.success('更新成功')
            } else {
              await createOrder(this.form)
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
    getStatusType(status) {
      const statusMap = {
        'PENDING': 'info',
        'PRODUCING': 'warning',
        'COMPLETED': 'success',
        'DELIVERED': 'primary'
      }
      return statusMap[status] || 'info'
    },
    getStatusText(status) {
      const textMap = {
        'PENDING': '待处理',
        'PRODUCING': '生产中',
        'COMPLETED': '已完成',
        'DELIVERED': '已交付'
      }
      return textMap[status] || status
    }
  }
}
</script>

<style scoped>
.order-list {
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
