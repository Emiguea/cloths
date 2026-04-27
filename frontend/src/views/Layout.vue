<template>
  <el-container style="height: 100vh;">
    <el-header class="header">
      <div class="logo">
        <i class="el-icon-s-shop"></i>
        <span class="title">服装厂生产管理系统</span>
      </div>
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
  </el-container>
</template>

<script>
import store from '@/store'

export default {
  name: 'Layout',
  computed: {
    realName() {
      return store.getters.realName || store.getters.username || '未登录'
    }
  },
  methods: {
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
</style>
