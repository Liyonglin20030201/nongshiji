<template>
  <div id="app">
    <el-container>
      <el-header v-if="isLoggedIn">
        <el-menu mode="horizontal" :default-active="activeRoute" background-color="#4CAF50" text-color="#fff" active-text-color="#ffd04b" router>
          <el-menu-item index="/">
            <i class="el-icon-home"></i>
            农事提醒
          </el-menu-item>
          <el-menu-item index="/products">
            <i class="el-icon-shopping-bag-1"></i>
            预售商品
          </el-menu-item>
          <el-menu-item index="/cart">
            <i class="el-icon-shopping-cart-full"></i>
            购物车
            <el-badge :value="cartCount" :hidden="cartCount === 0" class="item">
            </el-badge>
          </el-menu-item>
          <el-menu-item index="/orders">
            <i class="el-icon-s-order"></i>
            我的订单
          </el-menu-item>
          <el-menu-item v-if="isFarmer" index="/farmer/products">
            <i class="el-icon-goods"></i>
            商品管理
          </el-menu-item>
          <el-menu-item v-if="isFarmer" index="/farmer/orders">
            <i class="el-icon-s-order"></i>
            订单管理
          </el-menu-item>
          <el-submenu index="user" style="float: right;">
            <template slot="title">
              <i class="el-icon-user"></i>
              {{ username }}
            </template>
            <el-menu-item index="/profile">
              <i class="el-icon-setting"></i>
              个人中心
            </el-menu-item>
            <el-menu-item @click="logout">
              <i class="el-icon-switch-button"></i>
              退出登录
            </el-menu-item>
          </el-submenu>
        </el-menu>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'App',
  computed: {
    isLoggedIn() {
      return this.$store.getters.isLoggedIn
    },
    isFarmer() {
      return this.$store.getters.isFarmer
    },
    username() {
      return this.$store.getters.username
    },
    activeRoute() {
      return this.$route.path
    },
    cartCount() {
      return this.$store.getters.cartCount
    }
  },
  methods: {
    logout() {
      this.$store.dispatch('logout')
      this.$router.push('/login')
    }
  }
}
</script>

<style>
#app {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.el-header {
  background-color: #4CAF50;
  color: #fff;
  padding: 0;
}

.el-menu {
  border-bottom: none;
}

.el-main {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
}

.page-header {
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.card-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.item {
  margin-top: 10px;
}
</style>
