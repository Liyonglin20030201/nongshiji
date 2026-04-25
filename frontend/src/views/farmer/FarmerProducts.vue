<template>
  <div class="farmer-products-container">
    <div class="page-header">
      <h2>商品管理</h2>
      <el-button type="primary" @click="$router.push('/farmer/products/add')">
        <i class="el-icon-plus"></i> 发布新商品
      </el-button>
    </div>

    <el-card>
      <div class="products-list" v-loading="loading">
        <el-table :data="products" style="width: 100%">
          <el-table-column label="商品信息" min-width="300">
            <template slot-scope="scope">
              <div class="product-info">
                <div class="product-thumb">
                  <img :src="scope.row.imageUrl || defaultImage" alt="" />
                </div>
                <div class="product-detail">
                  <div class="product-name">{{ scope.row.name }}</div>
                  <div class="product-origin">
                    <i class="el-icon-location"></i>
                    {{ scope.row.originProvince }} {{ scope.row.originCity }}
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="价格" width="120">
            <template slot-scope="scope">
              <span class="price">¥{{ scope.row.price }}</span>
              <span class="unit">/{{ scope.row.unit || '斤' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="库存" width="100">
            <template slot-scope="scope">
              <span :class="{ 'out-of-stock': scope.row.stock <= 0 }">{{ scope.row.stock }}</span>
            </template>
          </el-table-column>
          <el-table-column label="预计发货" width="120">
            <template slot-scope="scope">
              {{ scope.row.expectedShipDate }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template slot-scope="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template slot-scope="scope">
              <el-button type="text" size="small" @click="editProduct(scope.row.id)">编辑</el-button>
              <el-button
                v-if="scope.row.status !== 'DELETED'"
                type="text"
                size="small"
                style="color: #f56c6c;"
                @click="handleDelete(scope.row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="products.length === 0 && !loading" description="暂无商品">
          <el-button type="primary" @click="$router.push('/farmer/products/add')">发布第一个商品</el-button>
        </el-empty>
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
    </el-card>
  </div>
</template>

<script>
import * as productApi from '@/api/product'

export default {
  name: 'FarmerProducts',
  data() {
    return {
      loading: false,
      products: [],
      currentPage: 1,
      pageSize: 10,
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
        const response = await productApi.getMyProducts(params)
        this.products = response.content || []
        this.total = response.totalElements || 0
      } catch (error) {
        this.$message.error('加载商品失败')
      } finally {
        this.loading = false
      }
    },
    getStatusType(status) {
      const types = {
        AVAILABLE: 'success',
        SOLD_OUT: 'warning',
        DELETED: 'danger'
      }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = {
        AVAILABLE: '在售',
        SOLD_OUT: '已售罄',
        DELETED: '已删除'
      }
      return texts[status] || status
    },
    editProduct(id) {
      this.$router.push(`/farmer/products/edit/${id}`)
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除该商品吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await productApi.deleteProduct(row.id)
        this.$message.success('删除成功')
        this.loadProducts()
      } catch (error) {
        if (error !== 'cancel') {
          const msg = error.response?.data?.message || '删除失败'
          this.$message.error(msg)
        }
      }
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
.farmer-products-container {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.product-info {
  display: flex;
  align-items: center;
}

.product-thumb {
  width: 60px;
  height: 60px;
  overflow: hidden;
  border-radius: 4px;
  background-color: #f5f5f5;
}

.product-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-detail {
  margin-left: 12px;
  flex: 1;
}

.product-name {
  font-size: 14px;
  color: #303133;
  margin-bottom: 6px;
  font-weight: 500;
}

.product-origin {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
}

.product-origin i {
  margin-right: 4px;
}

.price {
  font-size: 14px;
  font-weight: bold;
  color: #f56c6c;
}

.unit {
  font-size: 12px;
  color: #909399;
}

.out-of-stock {
  color: #f56c6c;
  font-weight: bold;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>
