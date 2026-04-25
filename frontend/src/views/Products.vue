<template>
  <div class="products-container">
    <div class="search-bar">
      <el-input
        v-model="keyword"
        placeholder="搜索预售商品"
        prefix-icon="el-icon-search"
        clearable
        @keyup.enter.native="searchProducts"
        @clear="loadProducts"
        style="width: 300px;"
      >
      </el-input>
      <el-button type="primary" @click="searchProducts" style="margin-left: 10px;">
        <i class="el-icon-search"></i> 搜索
      </el-button>
    </div>

    <div class="products-grid" v-loading="loading">
      <el-card
        v-for="product in products"
        :key="product.id"
        class="product-card"
        :body-style="{ padding: '0px' }"
        @click.native="goToDetail(product.id)"
      >
        <div class="product-image">
          <img :src="product.imageUrl || defaultImage" alt="" />
        </div>
        <div class="product-info">
          <div class="product-name">{{ product.name }}</div>
          <div class="product-price">
            <span class="price">¥{{ product.price }}</span>
            <span class="unit">/{{ product.unit || '斤' }}</span>
          </div>
          <div class="product-meta">
            <span>库存: {{ product.stock }}</span>
            <span>发货: {{ product.expectedShipDate }}</span>
          </div>
          <div class="product-origin">
            <i class="el-icon-location"></i>
            <span>{{ product.originProvince }} {{ product.originCity }}</span>
          </div>
        </div>
      </el-card>

      <el-empty v-if="products.length === 0 && !loading" description="暂无商品" />
    </div>

    <div class="pagination-container" v-if="total > 0">
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="currentPage"
        :page-sizes="[10, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
      >
      </el-pagination>
    </div>
  </div>
</template>

<script>
import * as productApi from '@/api/product'

export default {
  name: 'Products',
  data() {
    return {
      loading: false,
      keyword: '',
      products: [],
      currentPage: 1,
      pageSize: 12,
      total: 0,
      defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20vegetables%20and%20fruits%20farm%20products&image_size=square'
    }
  },
  created() {
    this.loadProducts()
  },
  methods: {
    async loadProducts() {
      this.loading = true
      try {
        const params = {
          page: this.currentPage - 1,
          size: this.pageSize
        }
        if (this.keyword.trim()) {
          params.keyword = this.keyword
        }
        const response = await productApi.getPublicProducts(params)
        this.products = response.content || []
        this.total = response.totalElements || 0
      } catch (error) {
        console.error('加载商品失败', error)
        this.$message.error('加载商品失败')
      } finally {
        this.loading = false
      }
    },
    searchProducts() {
      this.currentPage = 1
      this.loadProducts()
    },
    goToDetail(id) {
      this.$router.push(`/products/${id}`)
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.loadProducts()
    },
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadProducts()
    }
  }
}
</script>

<style scoped>
.products-container {
  max-width: 1200px;
  margin: 0 auto;
}

.search-bar {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.product-card {
  cursor: pointer;
  transition: all 0.3s ease;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.product-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
  background-color: #f5f5f5;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-info {
  padding: 15px;
}

.product-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  margin-bottom: 8px;
}

.price {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
}

.unit {
  font-size: 14px;
  color: #909399;
}

.product-meta {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
  display: flex;
  justify-content: space-between;
}

.product-origin {
  font-size: 13px;
  color: #606266;
  display: flex;
  align-items: center;
}

.product-origin i {
  margin-right: 4px;
  color: #4CAF50;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
