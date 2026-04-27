<template>
  <el-container class="app-container">
    <el-aside width="200px" class="app-aside">
      <div class="logo">招投标管理系统</div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/projects">
          <el-icon><Folder /></el-icon>
          <span>项目管理</span>
        </el-menu-item>
        <el-menu-item index="/suppliers">
          <el-icon><User /></el-icon>
          <span>供应商管理</span>
        </el-menu-item>
        <el-menu-item index="/tenders">
          <el-icon><Document /></el-icon>
          <span>投标管理</span>
        </el-menu-item>
        <el-menu-item index="/deposits">
          <el-icon><Money /></el-icon>
          <span>保证金管理</span>
        </el-menu-item>
        <el-menu-item index="/evaluations">
          <el-icon><EditPen /></el-icon>
          <span>评标管理</span>
        </el-menu-item>
        <el-menu-item index="/contracts">
          <el-icon><Stamp /></el-icon>
          <span>合同管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import {
  Folder,
  User,
  Document,
  Money,
  EditPen,
  Stamp
} from '@element-plus/icons-vue'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  height: 100%;
  width: 100%;
}

.app-container {
  height: 100%;
}

.app-aside {
  background-color: #304156;
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
  background-color: #263445;
}

.app-main {
  background-color: #f0f2f5;
  padding: 20px;
}

.el-menu {
  border-right: none;
}
</style>