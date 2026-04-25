<template>
  <div class="product-detail-container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/products' }">预售商品</el-breadcrumb-item>
      <el-breadcrumb-item>{{ product?.name }}</el-breadcrumb-item>
    </el-breadcrumb>

    <el-card v-loading="loading" class="product-card">
      <el-row :gutter="40">
        <el-col :span="10">
          <div class="product-image">
            <img :src="product?.imageUrl || defaultImage" alt="" />
          </div>
        </el-col>
        <el-col :span="14">
          <div class="product-detail-info">
            <h1 class="product-name">{{ product?.name }}</h1>
            <div class="product-price">
              <span class="price">¥{{ product?.price }}</span>
              <span class="unit">/{{ product?.unit || '斤' }}</span>
            </div>
            <div class="product-stock" v-if="product">
              <span>库存: {{ product.stock }}</span>
            </div>
            <div class="product-section">
              <div class="section-label">产地</div>
              <div class="section-value">
                <i class="el-icon-location"></i>
                {{ product?.originProvince }} {{ product?.originCity }} {{ product?.originDistrict }}
              </div>
            </div>
            <div class="product-section">
              <div class="section-label">预计发货时间</div>
              <div class="section-value">
                <i class="el-icon-time"></i>
                {{ product?.expectedShipDate }}
              </div>
            </div>
            <div class="product-section">
              <div class="section-label">商品状态</div>
              <div class="section-value">
                <el-tag :type="product?.status === 'AVAILABLE' ? 'success' : 'danger'">
                  {{ product?.status === 'AVAILABLE' ? '在售' : '已售罄' }}
                </el-tag>
              </div>
            </div>
            <div class="product-section" v-if="product?.description">
              <div class="section-label">商品描述</div>
              <div class="section-value">{{ product.description }}</div>
            </div>
            <div class="action-section">
              <el-input-number
                v-model="quantity"
                :min="1"
                :max="product?.stock || 999"
                :disabled="product?.status !== 'AVAILABLE'"
                style="width: 150px;"
              >
              </el-input-number>
              <el-button
                type="primary"
                size="large"
                @click="addToCart"
                :disabled="product?.status !== 'AVAILABLE'"
                :loading="addingCart"
              >
                <i class="el-icon-shopping-cart-full"></i>
                加入购物车
              </el-button>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script>
import * as productApi from '@/api/product'
import { mapActions } from 'vuex'

export default {
  name: 'ProductDetail',
  data() {
    return {
      loading: false,
      addingCart: false,
      product: null,
      quantity: 1,
      defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20vegetables%20and%20fruits%20farm%20products&image_size=square'
    }
  },
  created() {
    this.loadProduct()
  },
  methods: {
    ...mapActions(['addToCart']),
    async loadProduct() {
      this.loading = true
      try {
        this.product = await productApi.getPublicProduct(this.$route.params.id)
      } catch (error) {
        console.error('加载商品详情失败', error)
        this.$message.error('商品不存在')
        this.$router.push('/products')
      } finally {
        this.loading = false
      }
    },
    async addToCart() {
      if (!this.product) return
      this.addingCart = true
      try {
        await this.addToCart({
          productId: this.product.id,
          quantity: this.quantity
        })
        this.$message.success('已加入购物车')
      } catch (error) {
        const msg = error.response?.data?.message || '加入购物车失败'
        this.$message.error(msg)
      } finally {
        this.addingCart = false
      }
    }
  }
}
</script>

<style scoped>
.product-detail-container {
  max-width: 1000px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.product-image {
  width: 100%;
  height: 400px;
  overflow: hidden;
  background-color: #f5f5f5;
  border-radius: 4px;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-detail-info {
  padding: 20px 0;
}

.product-name {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20px;
}

.product-price {
  margin-bottom: 15px;
  padding: 15px;
  background-color: #fff5f5;
  border-radius: 4px;
}

.price {
  font-size: 28px;
  font-weight: bold;
  color: #f56c6c;
}

.unit {
  font-size: 16px;
  color: #909399;
}

.product-stock {
  font-size: 14px;
  color: #606266;
  margin-bottom: 15px;
}

.product-section {
  margin-bottom: 15px;
  display: flex;
  align-items: flex-start;
}

.section-label {
  width: 100px;
  color: #909399;
  font-size: 14px;
}

.section-value {
  flex: 1;
  color: #303133;
  font-size: 14px;
  line-height: 1.6;
}

.section-value i {
  margin-right: 4px;
  color: #4CAF50;
}

.action-section {
  margin-top: 30px;
  display: flex;
  align-items: center;
  gap: 15px;
}
</style>
