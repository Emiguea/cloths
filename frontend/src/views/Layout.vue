<template>
  <el-container style="height: 100vh;">
    <el-header class="header">
      <div class="logo">
        <i class="el-icon-s-shop"></i>
        <span class="title">服装厂生产管理系统</span>
      </div>
      <div class="header-right">
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge" @click="showNotificationPanel">
          <el-button type="text" class="notification-btn" @click="showNotificationPanel">
            <i class="el-icon-bell"></i>
          </el-button>
        </el-badge>
        <div class="user-info">
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              <i class="el-icon-user-solid"></i>
              {{ realName }}
              <i class="el-icon-arrow-down el-icon--right"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="info">个人信息</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </el-header>
    <el-container>
      <el-aside width="200px">
        <el-menu
          :default-active="$route.path"
          class="el-menu-vertical-demo"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
          router
        >
          <el-menu-item index="/dashboard">
            <i class="el-icon-s-home"></i>
            <span slot="title">工作台</span>
          </el-menu-item>
          <el-menu-item index="/orders">
            <i class="el-icon-s-order"></i>
            <span slot="title">生产订单管理</span>
          </el-menu-item>
          <el-menu-item index="/materials">
            <i class="el-icon-s-goods"></i>
            <span slot="title">物料库存查询</span>
          </el-menu-item>
          <el-menu-item index="/progress">
            <i class="el-icon-time"></i>
            <span slot="title">生产进度跟踪</span>
          </el-menu-item>
          <el-submenu index="inventory-alerts">
            <template slot="title">
              <i class="el-icon-warning-outline"></i>
              <span>库存预警管理</span>
            </template>
            <el-menu-item index="/inventory-alerts">预警列表</el-menu-item>
          </el-submenu>
          <el-submenu index="quality">
            <template slot="title">
              <i class="el-icon-s-claim"></i>
              <span>质检追溯管理</span>
            </template>
            <el-menu-item index="/quality-inspections">质检记录</el-menu-item>
            <el-menu-item index="/defective-products">不合格品</el-menu-item>
            <el-menu-item index="/quality-trace">质量追溯</el-menu-item>
          </el-submenu>
          <el-menu-item index="/statistics">
            <i class="el-icon-s-data"></i>
            <span slot="title">产量统计报表</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="main-container">
        <router-view></router-view>
      </el-main>
    </el-container>
    
    <el-dialog title="通知消息" :visible.sync="notificationDialogVisible" width="500px" append-to-body>
      <div class="notification-header">
        <el-button type="text" size="small" @click="handleMarkAllRead" style="float: right;">全部标记已读</el-button>
      </div>
      <el-divider></el-divider>
      <div class="notification-list" v-if="notifications.length > 0">
        <div
          v-for="item in notifications"
          :key="item.id"
          class="notification-item"
          :class="{ 'unread': item.isRead === 0 }"
          @click="handleReadNotification(item)"
        >
          <div class="notification-icon">
            <i :class="getNotificationIcon(item.notificationType)"></i>
          </div>
          <div class="notification-content">
            <div class="notification-title">{{ item.title }}</div>
            <div class="notification-text">{{ item.content }}</div>
            <div class="notification-time">{{ item.createTime }}</div>
          </div>
          <div class="notification-dot" v-if="item.isRead === 0"></div>
        </div>
      </div>
      <el-empty v-else description="暂无通知消息"></el-empty>
    </el-dialog>
  </el-container>
</template>

<script>
import store from '@/store'
import { getUnreadNotifications, getUnreadCount, markAsRead, markAllAsRead } from '@/api/notification'

export default {
  name: 'Layout',
  data() {
    return {
      unreadCount: 0,
      notificationDialogVisible: false,
      notifications: []
    }
  },
  computed: {
    realName() {
      return store.getters.realName || store.getters.username || '未登录'
    }
  },
  mounted() {
    this.loadUnreadCount()
    this.refreshTimer = setInterval(() => {
      this.loadUnreadCount()
    }, 60000)
  },
  beforeDestroy() {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer)
    }
  },
  methods: {
    async loadUnreadCount() {
      try {
        const res = await getUnreadCount()
        this.unreadCount = res.data.count || 0
      } catch (error) {
        console.error('加载未读通知数量失败:', error)
      }
    },
    async showNotificationPanel() {
      this.notificationDialogVisible = true
      try {
        const res = await getUnreadNotifications()
        this.notifications = res.data || []
      } catch (error) {
        console.error('加载通知列表失败:', error)
      }
    },
    async handleReadNotification(item) {
      if (item.isRead === 0) {
        try {
          await markAsRead(item.id)
          item.isRead = 1
          this.unreadCount = Math.max(0, this.unreadCount - 1)
        } catch (error) {
          console.error('标记已读失败:', error)
        }
      }
    },
    async handleMarkAllRead() {
      try {
        await markAllAsRead()
        this.notifications.forEach(item => {
          item.isRead = 1
        })
        this.unreadCount = 0
        this.$message.success('已全部标记为已读')
      } catch (error) {
        console.error('全部标记已读失败:', error)
      }
    },
    getNotificationIcon(type) {
      const iconMap = {
        'INVENTORY_ALERT': 'el-icon-warning',
        'QUALITY_ALERT': 'el-icon-s-claim',
        'SYSTEM': 'el-icon-info'
      }
      return iconMap[type] || 'el-icon-info'
    },
    handleCommand(command) {
      if (command === 'logout') {
        this.$confirm('确定要退出登录吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          store.dispatch('logout')
          this.$message.success('已退出登录')
          this.$router.push('/login')
        }).catch(() => {})
      }
    }
  }
}
</script>

<style scoped>
.header {
  background-color: #409EFF;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 60px;
}

.logo {
  display: flex;
  align-items: center;
  font-size: 20px;
  font-weight: bold;
}

.logo .title {
  margin-left: 10px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.notification-badge {
  cursor: pointer;
}

.notification-btn {
  color: #fff;
  font-size: 20px;
}

.notification-btn:hover {
  color: #ecf5ff;
}

.user-info {
  cursor: pointer;
}

.el-dropdown-link {
  color: #fff;
  cursor: pointer;
}

.el-dropdown-link:hover {
  color: #ecf5ff;
}

.main-container {
  padding: 20px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 60px);
}

.el-menu-vertical-demo {
  height: 100%;
  border-right: none;
}

.notification-header {
  overflow: hidden;
}

.notification-list {
  max-height: 400px;
  overflow-y: auto;
}

.notification-item {
  display: flex;
  padding: 12px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  position: relative;
}

.notification-item:hover {
  background-color: #f5f7fa;
}

.notification-item.unread {
  background-color: #ecf5ff;
}

.notification-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #409EFF;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  margin-right: 12px;
  flex-shrink: 0;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-weight: 500;
  color: #303133;
  font-size: 14px;
  margin-bottom: 4px;
}

.notification-text {
  color: #606266;
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notification-time {
  color: #909399;
  font-size: 12px;
}

.notification-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background-color: #f56c6c;
  position: absolute;
  right: 12px;
  top: 16px;
}
</style>
