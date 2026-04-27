<template>
  <div class="statistics">
    <el-card>
      <div slot="header">
        <span>产量统计报表</span>
      </div>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="searchForm.startDate"
            type="date"
            placeholder="选择开始日期"
            value-format="yyyy-MM-dd"
            style="width: 200px;"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker
            v-model="searchForm.endDate"
            type="date"
            placeholder="选择结束日期"
            value-format="yyyy-MM-dd"
            style="width: 200px;"
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-card>
            <div slot="header">
              <span>每日产量趋势</span>
            </div>
            <div id="dailyChart" style="height: 400px;"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <div slot="header">
              <span>员工产量统计</span>
            </div>
            <div id="workerChart" style="height: 400px;"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
          <el-card>
            <div slot="header">
              <span>每日产量详情</span>
            </div>
            <el-table :data="dailyData" style="width: 100%">
              <el-table-column prop="recordDate" label="日期" width="150"></el-table-column>
              <el-table-column prop="totalQuantity" label="产量数量"></el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card>
            <div slot="header">
              <span>员工产量排名</span>
            </div>
            <el-table :data="workerData" style="width: 100%">
              <el-table-column prop="workerName" label="员工姓名" width="150"></el-table-column>
              <el-table-column prop="totalQuantity" label="产量数量"></el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="24">
          <el-card>
            <div slot="header">
              <span>产量记录明细</span>
            </div>
            <el-table
              :data="recordData"
              style="width: 100%"
              v-loading="loading"
            >
              <el-table-column prop="id" label="记录ID" width="80"></el-table-column>
              <el-table-column prop="orderId" label="订单ID" width="80"></el-table-column>
              <el-table-column prop="processId" label="工序ID" width="80"></el-table-column>
              <el-table-column prop="recordDate" label="记录日期" width="120"></el-table-column>
              <el-table-column prop="quantity" label="产量数量" width="100"></el-table-column>
              <el-table-column prop="workerName" label="操作人员" width="120"></el-table-column>
              <el-table-column prop="remark" label="备注" show-overflow-tooltip></el-table-column>
              <el-table-column prop="createTime" label="创建时间" width="180"></el-table-column>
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
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import { getRecordList, getDailyStatistics, getWorkerStatistics } from '@/api/record'
import * as echarts from 'echarts'

export default {
  name: 'Statistics',
  data() {
    return {
      loading: false,
      searchForm: {
        startDate: '',
        endDate: ''
      },
      dailyData: [],
      workerData: [],
      recordData: [],
      pageInfo: {
        pageNum: 1,
        pageSize: 10,
        total: 0
      },
      dailyChart: null,
      workerChart: null
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      await Promise.all([
        this.loadDailyStatistics(),
        this.loadWorkerStatistics(),
        this.loadRecordList()
      ])
      this.$nextTick(() => {
        this.initCharts()
      })
    },
    async loadDailyStatistics() {
      try {
        const res = await getDailyStatistics({
          startDate: this.searchForm.startDate,
          endDate: this.searchForm.endDate
        })
        this.dailyData = res.data || []
      } catch (error) {
        console.error('加载每日统计失败:', error)
        this.dailyData = []
      }
    },
    async loadWorkerStatistics() {
      try {
        const res = await getWorkerStatistics({
          startDate: this.searchForm.startDate,
          endDate: this.searchForm.endDate
        })
        this.workerData = res.data || []
      } catch (error) {
        console.error('加载员工统计失败:', error)
        this.workerData = []
      }
    },
    async loadRecordList() {
      this.loading = true
      try {
        const res = await getRecordList({
          pageNum: this.pageInfo.pageNum,
          pageSize: this.pageInfo.pageSize,
          startDate: this.searchForm.startDate,
          endDate: this.searchForm.endDate
        })
        this.recordData = res.data.records || []
        this.pageInfo.total = res.data.total || 0
      } catch (error) {
        console.error('加载记录列表失败:', error)
        this.recordData = []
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
        startDate: '',
        endDate: ''
      }
      this.handleSearch()
    },
    handleSizeChange(val) {
      this.pageInfo.pageSize = val
      this.loadRecordList()
    },
    handleCurrentChange(val) {
      this.pageInfo.pageNum = val
      this.loadRecordList()
    },
    initCharts() {
      this.initDailyChart()
      this.initWorkerChart()
    },
    initDailyChart() {
      const chartDom = document.getElementById('dailyChart')
      if (chartDom) {
        if (this.dailyChart) {
          this.dailyChart.dispose()
        }
        this.dailyChart = echarts.init(chartDom)
        
        const dates = this.dailyData.map(item => item.recordDate)
        const quantities = this.dailyData.map(item => item.totalQuantity)
        
        const option = {
          tooltip: {
            trigger: 'axis'
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            boundaryGap: false,
            data: dates.length > 0 ? dates : ['暂无数据']
          },
          yAxis: {
            type: 'value'
          },
          series: [{
            name: '产量',
            type: 'line',
            stack: 'Total',
            smooth: true,
            data: quantities.length > 0 ? quantities : [0],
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
        }
        
        this.dailyChart.setOption(option)
      }
    },
    initWorkerChart() {
      const chartDom = document.getElementById('workerChart')
      if (chartDom) {
        if (this.workerChart) {
          this.workerChart.dispose()
        }
        this.workerChart = echarts.init(chartDom)
        
        const workers = this.workerData.map(item => item.workerName)
        const quantities = this.workerData.map(item => item.totalQuantity)
        
        const option = {
          tooltip: {
            trigger: 'axis',
            axisPointer: {
              type: 'shadow'
            }
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '3%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            data: workers.length > 0 ? workers : ['暂无数据']
          },
          yAxis: {
            type: 'value'
          },
          series: [{
            name: '产量',
            type: 'bar',
            data: quantities.length > 0 ? quantities : [0],
            itemStyle: {
              color: function(params) {
                const colorList = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']
                return colorList[params.dataIndex % colorList.length]
              }
            }
          }]
        }
        
        this.workerChart.setOption(option)
      }
    }
  },
  beforeDestroy() {
    if (this.dailyChart) {
      this.dailyChart.dispose()
    }
    if (this.workerChart) {
      this.workerChart.dispose()
    }
  }
}
</script>

<style scoped>
.statistics {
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
