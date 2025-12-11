<template>
  <div class="dashboard-container">
    <h2 class="dashboard-title">欢迎使用SCM系统</h2>
    <div class="dashboard-stats">
      <el-card class="stat-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>总采购订单</span>
            <el-button type="text" size="small">查看详情</el-button>
          </div>
        </template>
        <div class="card-content">
          <div class="stat-number">1,234</div>
          <div class="stat-change">
            <el-icon class="icon-up"><ArrowUp /></el-icon>
            <span>12.5%</span>
            <span class="stat-text">较上月</span>
          </div>
        </div>
      </el-card>
      <el-card class="stat-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>总销售订单</span>
            <el-button type="text" size="small">查看详情</el-button>
          </div>
        </template>
        <div class="card-content">
          <div class="stat-number">2,345</div>
          <div class="stat-change">
            <el-icon class="icon-up"><ArrowUp /></el-icon>
            <span>8.2%</span>
            <span class="stat-text">较上月</span>
          </div>
        </div>
      </el-card>
      <el-card class="stat-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>当前库存</span>
            <el-button type="text" size="small">查看详情</el-button>
          </div>
        </template>
        <div class="card-content">
          <div class="stat-number">56,789</div>
          <div class="stat-change">
            <el-icon class="icon-down"><ArrowDown /></el-icon>
            <span>3.1%</span>
            <span class="stat-text">较上月</span>
          </div>
        </div>
      </el-card>
      <el-card class="stat-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>供应商数量</span>
            <el-button type="text" size="small">查看详情</el-button>
          </div>
        </template>
        <div class="card-content">
          <div class="stat-number">89</div>
          <div class="stat-change">
            <el-icon class="icon-up"><ArrowUp /></el-icon>
            <span>5.7%</span>
            <span class="stat-text">较上月</span>
          </div>
        </div>
      </el-card>
    </div>
    <div class="dashboard-charts">
      <el-card class="chart-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>销售趋势</span>
          </div>
        </template>
        <div class="chart-content">
          <div id="salesChart" ref="salesChart" style="width: 100%; height: 300px;"></div>
        </div>
      </el-card>
      <el-card class="chart-card" shadow="hover">
        <template #header>
          <div class="card-header">
            <span>库存分布</span>
          </div>
        </template>
        <div class="chart-content">
          <div id="stockChart" ref="stockChart" style="width: 100%; height: 300px;"></div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import { ArrowUp, ArrowDown } from '@element-plus/icons-vue'

const salesChart = ref(null)
const stockChart = ref(null)
let salesChartInstance = null
let stockChartInstance = null

// 初始化销售趋势图表
const initSalesChart = () => {
  if (salesChart.value) {
    salesChartInstance = echarts.init(salesChart.value)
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
        data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          name: '销售额',
          type: 'line',
          stack: 'Total',
          data: [120, 132, 101, 134, 90, 230, 210, 234, 290, 330, 310, 350],
          lineStyle: {
            color: '#1890ff'
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              {
                offset: 0,
                color: 'rgba(24, 144, 255, 0.3)'
              },
              {
                offset: 1,
                color: 'rgba(24, 144, 255, 0.1)'
              }
            ])
          }
        }
      ]
    }
    salesChartInstance.setOption(option)
  }
}

// 初始化库存分布图表
const initStockChart = () => {
  if (stockChart.value) {
    stockChartInstance = echarts.init(stockChart.value)
    const option = {
      tooltip: {
        trigger: 'item'
      },
      legend: {
        orient: 'vertical',
        left: 'left'
      },
      series: [
        {
          name: '库存分布',
          type: 'pie',
          radius: '50%',
          data: [
            { value: 335, name: '电子设备' },
            { value: 310, name: '办公用品' },
            { value: 234, name: '原材料' },
            { value: 135, name: '成品' },
            { value: 1548, name: '其他' }
          ],
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          }
        }
      ]
    }
    stockChartInstance.setOption(option)
  }
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  if (salesChartInstance) {
    salesChartInstance.resize()
  }
  if (stockChartInstance) {
    stockChartInstance.resize()
  }
}

onMounted(() => {
  initSalesChart()
  initStockChart()
  window.addEventListener('resize', handleResize)
})

// 组件销毁时清理资源
import { onUnmounted } from 'vue'
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (salesChartInstance) {
    salesChartInstance.dispose()
  }
  if (stockChartInstance) {
    stockChartInstance.dispose()
  }
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px 0;
}

.dashboard-title {
  margin-bottom: 20px;
  color: #303133;
  font-size: 24px;
}

.dashboard-stats {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.stat-card {
  flex: 1;
  min-width: 200px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-content {
  padding: 20px 0;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
}

.stat-change {
  display: flex;
  align-items: center;
  font-size: 14px;
}

.icon-up {
  color: #67c23a;
  margin-right: 5px;
}

.icon-down {
  color: #f56c6c;
  margin-right: 5px;
}

.stat-change span:first-of-type {
  font-weight: bold;
  margin-right: 5px;
}

.stat-change .icon-up + span {
  color: #67c23a;
}

.stat-change .icon-down + span {
  color: #f56c6c;
}

.stat-text {
  color: #909399;
}

.dashboard-charts {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.chart-card {
  flex: 1;
  min-width: 400px;
}

.chart-content {
  padding: 20px 0;
}
</style>