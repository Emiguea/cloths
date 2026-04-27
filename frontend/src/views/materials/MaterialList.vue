<template>
  <div class="material-list">
    <el-card>
      <div slot="header">
        <span>物料库存查询</span>
        <el-button
          type="primary"
          size="small"
          style="margin-left: 10px;"
          @click="handleAdd"
          v-permission="'material:create'"
        >新增物料</el-button>
      </div>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="物料名称">
          <el-input v-model="searchForm.materialName" placeholder="请输入物料名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="物料分类">
          <el-select v-model="searchForm.category" placeholder="请选择物料分类" clearable>
            <el-option label="面料" value="面料"></el-option>
            <el-option label="辅料" value="辅料"></el-option>
            <el-option label="配件" value="配件"></el-option>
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
        <el-table-column prop="materialCode" label="物料编码" width="120"></el-table-column>
        <el-table-column prop="materialName" label="物料名称"></el-table-column>
        <el-table-column prop="category" label="物料分类" width="100">
          <template slot-scope="scope">
            <el-tag :type="getCategoryType(scope.row.category)">{{ scope.row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="unit" label="单位" width="80"></el-table-column>
        <el-table-column prop="stockQuantity" label="库存数量" width="120">
          <template slot-scope="scope">
            <span :style="{ color: scope.row.stockQuantity < 100 ? '#F56C6C' : '#67C23A' }">
              {{ scope.row.stockQuantity }}
            </span>
            <el-progress
              v-if="scope.row.stockQuantity < 100"
              :percentage="Math.min(Math.round(scope.row.stockQuantity), 100)"
              :stroke-width="8"
              :color="'#F56C6C'"
              style="margin-top: 5px;"
            ></el-progress>
          </template>
        </el-table-column>
        <el-table-column prop="unitPrice" label="单价" width="100">
          <template slot-scope="scope">
            <span>¥{{ scope.row.unitPrice || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="supplier" label="供应商" width="150"></el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              @click="handleEdit(scope.row)"
              v-permission="'material:update'"
            >编辑</el-button>
            <el-button
              type="danger"
              size="mini"
              @click="handleDelete(scope.row)"
              v-permission="'material:delete'"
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
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="物料编码" prop="materialCode">
          <el-input v-model="form.materialCode" placeholder="请输入物料编码"></el-input>
        </el-form-item>
        <el-form-item label="物料名称" prop="materialName">
          <el-input v-model="form.materialName" placeholder="请输入物料名称"></el-input>
        </el-form-item>
        <el-form-item label="物料分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择物料分类" style="width: 100%;">
            <el-option label="面料" value="面料"></el-option>
            <el-option label="辅料" value="辅料"></el-option>
            <el-option label="配件" value="配件"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-select v-model="form.unit" placeholder="请选择单位" style="width: 100%;">
            <el-option label="米" value="米"></el-option>
            <el-option label="件" value="件"></el-option>
            <el-option label="公斤" value="公斤"></el-option>
            <el-option label="个" value="个"></el-option>
            <el-option label="轴" value="轴"></el-option>
            <el-option label="条" value="条"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="库存数量" prop="stockQuantity">
          <el-input-number v-model="form.stockQuantity" :min="0" :precision="2" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="单价" prop="unitPrice">
          <el-input-number v-model="form.unitPrice" :min="0" :precision="2" style="width: 100%;"></el-input-number>
        </el-form-item>
        <el-form-item label="供应商">
          <el-input v-model="form.supplier" placeholder="请输入供应商"></el-input>
        </el-form-item>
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
  getMaterialList,
  getMaterialById,
  createMaterial,
  updateMaterial,
  deleteMaterial
} from '@/api/material'

export default {
  name: 'MaterialList',
  data() {
    return {
      loading: false,
      searchForm: {
        materialName: '',
        category: ''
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
      dialogTitle: '新增物料',
      form: {
        id: null,
        materialCode: '',
        materialName: '',
        category: '',
        unit: '',
        stockQuantity: 0,
        unitPrice: 0,
        supplier: ''
      },
      rules: {
        materialCode: [
          { required: true, message: '请输入物料编码', trigger: 'blur' }
        ],
        materialName: [
          { required: true, message: '请输入物料名称', trigger: 'blur' }
        ],
        category: [
          { required: true, message: '请选择物料分类', trigger: 'change' }
        ],
        unit: [
          { required: true, message: '请选择单位', trigger: 'change' }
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
        const res = await getMaterialList({
          pageNum: this.pageInfo.pageNum,
          pageSize: this.pageInfo.pageSize,
          ...this.searchForm
        })
        this.tableData = res.data.records || []
        this.pageInfo.total = res.data.total || 0
      } catch (error) {
        console.error('加载物料列表失败:', error)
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
        materialName: '',
        category: ''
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
    handleAdd() {
      this.isEdit = false
      this.dialogTitle = '新增物料'
      this.form = {
        id: null,
        materialCode: '',
        materialName: '',
        category: '',
        unit: '',
        stockQuantity: 0,
        unitPrice: 0,
        supplier: ''
      }
      this.dialogVisible = true
    },
    async handleEdit(row) {
      this.isEdit = true
      this.dialogTitle = '编辑物料'
      try {
        const res = await getMaterialById(row.id)
        this.form = { ...res.data }
      } catch (error) {
        console.error('获取物料详情失败:', error)
        this.$message.error('获取物料详情失败')
        return
      }
      this.dialogVisible = true
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除该物料吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteMaterial(row.id)
        this.$message.success('删除成功')
        this.loadData()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除物料失败:', error)
          this.$message.error('删除失败')
        }
      }
    },
    async handleSubmit() {
      this.$refs.form.validate(async (valid) => {
        if (valid) {
          try {
            if (this.isEdit) {
              await updateMaterial(this.form)
              this.$message.success('更新成功')
            } else {
              await createMaterial(this.form)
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
    getCategoryType(category) {
      const typeMap = {
        '面料': 'primary',
        '辅料': 'success',
        '配件': 'warning'
      }
      return typeMap[category] || 'info'
    }
  }
}
</script>

<style scoped>
.material-list {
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
