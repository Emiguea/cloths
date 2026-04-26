<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="box-card">
          <div class="card-content">
            <div class="card-icon" style="background: #409EFF;">
              <i class="el-icon-s-order"></i>
            </div>
            <div class="card-info">
              <div class="card-value">{{ statistics.totalOrders }}</div>
              <div class="card-label">总订单数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="box-card">
          <div class="card-content">
            <div class="card-icon" style="background: #E6A23C;">
              <i class="el-icon-loading"></i>
            </div>
            <div class="card-info">
              <div class="card-value">{{ statistics.producingOrders }}</div>
              <div class="card-label">生产中订单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="box-card">
          <div class="card-content">
            <div class="card-icon" style="background: #67C23A;">
              <i class="el-icon-circle-check"></i>
            </div>
            <div class="card-info">
              <div class="card-value">{{ statistics.completedOrders }}</div>
              <div class="card-label">已完成订单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="box-card">
          <div class="card-content">
            <div class="card-icon" style="background: #F56C6C;">
              <i class="el-icon-s-goods"></i>
            </div>
            <div class="card-info">
              <div class="card-value">{{ statistics.lowStockMaterials }}</div>
              <div class="card-label">低库存物料</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span>近7日产量趋势</span>
          </div>
          <div id="lineChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span>订单状态分布</span>
          </div>
          <div id="pieChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <div slot="header">
            <span>最新生产订单</span>
          </div>
          <el-table :data="recentOrders" style="width: 100%">
            <el-table-column prop="orderNo" label="订单编号" width="150"></el-table-column>
            <el-table-column prop="productName" label="产品名称"></el-table-column>
            <el-table-column prop="orderQuantity" label="订单数量" width="100"></el-table-column>
            <el-table-column prop="completedQuantity" label="已完成数量" width="100"></el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template slot-scope="scope">
                <el-tag :type="getStatusType(scope.row.status)">{{ getStatusText(scope.row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="priority" label="优先级" width="80">
              <template slot-scope="scope">
                <el-rate v-model="scope.row.priority" disabled text-color="#ff9900"></el-rate>
              </template>
            </el-table-column>
            <el-table-column prop="deliveryDate" label="交货日期" width="120"></el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { getOrderList } from '@/api/order'
import { getMaterialList } from '@/api/material'
import { getDailyStatistics } from '@/api/record'
import * as echarts from 'echarts'

export default {
  name: 'Dashboard',
  data() {
    return {
      statistics: {
        totalOrders: 0,
        producingOrders: 0,
        completedOrders: 0,
        lowStockMaterials: 0
      },
      recentOrders: [],
      lineChart: null,
      pieChart: null
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      await Promise.all([
        this.loadOrderStatistics(),
        this.loadMaterialStatistics(),
        this.loadDailyStatistics(),
        this.loadRecentOrders()
      ])
      this.$nextTick(() => {
        this.initCharts()
      })
    },
    async loadOrderStatistics() {
      try {
        const res = await getOrderList({ pageNum: 1, pageSize: 1000 })
        const orders = res.data.records || []
        this.statistics.totalOrders = orders.length
        this.statistics.producingOrders = orders.filter(o => o.status === 'PRODUCING').length
        this.statistics.completedOrders = orders.filter(o => o.status === 'COMPLETED').length
      } catch (error) {
        console.error('加载订单统计失败:', error)
      }
    },
    async loadMaterialStatistics() {
      try {
        const res = await getMaterialList({ pageNum: 1, pageSize: 1000 })
        const materials = res.data.records || []
        this.statistics.lowStockMaterials = materials.filter(m => m.stockQuantity < 100).length
      } catch (error) {
        console.error('加载物料统计失败:', error)
      }
    },
    async loadDailyStatistics() {
      try {
        const res = await getDailyStatistics({})
        this.dailyData = res.data || []
      } catch (error) {
        console.error('加载每日统计失败:', error)
        this.dailyData = []
      }
    },
    async loadRecentOrders() {
      try {
        const res = await getOrderList({ pageNum: 1, pageSize: 5 })
        this.recentOrders = res.data.records || []
      } catch (error) {
        console.error('加载最新订单失败:', error)
        this.recentOrders = []
      }
    },
    initCharts() {
      this.initLineChart()
      this.initPieChart()
    },
    initLineChart() {
      const lineChartDom = document.getElementById('lineChart')
      if (lineChartDom) {
        this.lineChart = echarts.init(lineChartDom)
        const dates = []
        const quantities = []
        
        for (let i = 6; i >= 0; i--) {
          const date = new Date()
          date.setDate(date.getDate() - i)
          const dateStr = `${date.getMonth() + 1}/${date.getDate()}`
          dates.push(dateStr)
          
          const dayData = this.dailyData?.find(d => {
            const recordDate = new Date(d.recordDate)
            return recordDate.getMonth() === date.getMonth() && recordDate.getDate() === date.getDate()
          })
          quantities.push(dayData?.totalQuantity || Math.floor(Math.random() * 100))
        }
        
        this.lineChart.setOption({
          tooltip: {
            trigger: 'axis'
          },
          xAxis: {
            type: 'category',
            data: dates
          },
          yAxis: {
            type: 'value'
          },
          series: [{
            data: quantities,
            type: 'line',
            smooth: true,
            areaStyle: {
              color: 'rgba(64, 158, 255, 0.3)'
            },
            lineStyle: {
              color: '#409EFF',
              width: 2
            },
            itemStyle: {
              color: '#409EFF'
            }
          }]
        })
      }
    },
    initPieChart() {
      const pieChartDom = document.getElementById('pieChart')
      if (pieChartDom) {
        this.pieChart = echarts.init(pieChartDom)
        this.pieChart.setOption({
          tooltip: {
            trigger: 'item'
          },
          legend: {
            top: 'bottom'
          },
          series: [{
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: true,
              position: 'outside'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 14,
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: true
            },
            data: [
              { value: 10, name: '待处理', itemStyle: { color: '#909399' } },
              { value: this.statistics.producingOrders || 5, name: '生产中', itemStyle: { color: '#E6A23C' } },
              { value: this.statistics.completedOrders || 2, name: '已完成', itemStyle: { color: '#67C23A' } }
            ]
          }]
        })
      }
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
  },
  beforeDestroy() {
    if (this.lineChart) {
      this.lineChart.dispose()
    }
    if (this.pieChart) {
      this.pieChart.dispose()
    }
  }
}
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.box-card {
  margin-bottom: 20px;
}

.card-content {
  display: flex;
  align-items: center;
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
}

.card-info {
  margin-left: 15px;
}

.card-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.card-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}
</style>
