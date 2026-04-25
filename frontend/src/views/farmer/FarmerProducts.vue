<template>
  <div class="farmer-products-container">
    <div class="page-header">
      <h2>商品管理</h2>
      <el-button type="primary" @click="$router.push('/farmer/products/add')">
        <i class="el-icon-plus"></i> 发布新商品
      </el-button>
    </div>

    <el-card>
      <div class="filter-bar">
        <el-tabs v-model="activeStatus" @tab-click="handleStatusChange">
          <el-tab-pane label="全部商品" name="all"></el-tab-pane>
          <el-tab-pane label="在售" name="AVAILABLE"></el-tab-pane>
          <el-tab-pane label="已下架" name="OFF_SHELF"></el-tab-pane>
          <el-tab-pane label="已售罄" name="SOLD_OUT"></el-tab-pane>
        </el-tabs>
      </div>

      <div class="products-list" v-loading="loading">
        <el-table
          :data="filteredProducts"
          style="width: 100%"
          :empty-text="emptyText"
        >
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
                  <div class="product-date">
                    <i class="el-icon-time"></i>
                    预计发货: {{ scope.row.expectedShipDate }}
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
          <el-table-column label="状态" width="120">
            <template slot-scope="scope">
              <el-tag :type="getStatusType(scope.row.status)" size="medium">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="250" fixed="right">
            <template slot-scope="scope">
              <el-button
                v-if="scope.row.status === 'AVAILABLE'"
                type="text"
                size="small"
                style="color: #E6A23C;"
                @click="handleOffShelf(scope.row)"
                :loading="scope.row.loading"
              >
                <i class="el-icon-download"></i> 下架
              </el-button>
              <el-button
                v-else-if="scope.row.status === 'OFF_SHELF' || scope.row.status === 'SOLD_OUT'"
                type="text"
                size="small"
                style="color: #67C23A;"
                @click="handleOnShelf(scope.row)"
                :loading="scope.row.loading"
                :disabled="scope.row.status === 'SOLD_OUT' && scope.row.stock <= 0"
              >
                <i class="el-icon-upload"></i> 上架
              </el-button>
              <el-button
                type="text"
                size="small"
                @click="editProduct(scope.row.id)"
              >
                <i class="el-icon-edit"></i> 编辑
              </el-button>
              <el-button
                v-if="scope.row.status !== 'DELETED'"
                type="text"
                size="small"
                style="color: #F56C6C;"
                @click="handleDelete(scope.row)"
              >
                <i class="el-icon-delete"></i> 删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="filteredProducts.length === 0 && !loading" :description="emptyText">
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

    <el-dialog title="商品统计" :visible.sync="showStats" width="600px">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card available">
            <div class="stat-number">{{ stats.available }}</div>
            <div class="stat-label">在售商品</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card off-shelf">
            <div class="stat-number">{{ stats.offShelf }}</div>
            <div class="stat-label">已下架</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card sold-out">
            <div class="stat-number">{{ stats.soldOut }}</div>
            <div class="stat-label">已售罄</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card total">
            <div class="stat-number">{{ stats.total }}</div>
            <div class="stat-label">总计</div>
          </el-card>
        </el-col>
      </el-row>
    </el-dialog>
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
      activeStatus: 'all',
      showStats: false,
      stats: {
        available: 0,
        offShelf: 0,
        soldOut: 0,
        total: 0
      },
      defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20vegetables%20and%20fruits%20farm%20products&image_size=square'
    }
  },
  computed: {
    filteredProducts() {
      if (this.activeStatus === 'all') {
        return this.products.filter(p => p.status !== 'DELETED')
      }
      return this.products.filter(p => p.status === this.activeStatus)
    },
    emptyText() {
      if (this.activeStatus === 'all') {
        return '暂无商品'
      }
      return `暂无${this.getStatusText(this.activeStatus)}商品`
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
        this.calculateStats()
      } catch (error) {
        this.$message.error('加载商品失败')
      } finally {
        this.loading = false
      }
    },
    calculateStats() {
      this.stats = {
        available: 0,
        offShelf: 0,
        soldOut: 0,
        total: 0
      }
      this.products.forEach(p => {
        if (p.status === 'DELETED') return
        this.stats.total++
        if (p.status === 'AVAILABLE') {
          this.stats.available++
        } else if (p.status === 'OFF_SHELF') {
          this.stats.offShelf++
        } else if (p.status === 'SOLD_OUT') {
          this.stats.soldOut++
        }
      })
    },
    getStatusType(status) {
      const types = {
        AVAILABLE: 'success',
        OFF_SHELF: 'info',
        SOLD_OUT: 'warning',
        DELETED: 'danger'
      }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = {
        AVAILABLE: '在售',
        OFF_SHELF: '已下架',
        SOLD_OUT: '已售罄',
        DELETED: '已删除',
        all: '全部'
      }
      return texts[status] || status
    },
    handleStatusChange() {
      this.currentPage = 1
    },
    editProduct(id) {
      this.$router.push(`/farmer/products/edit/${id}`)
    },
    async handleOffShelf(row) {
      try {
        await this.$confirm('确定要下架该商品吗？下架后消费者将无法购买。', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        this.$set(row, 'loading', true)
        await productApi.offShelfProduct(row.id)
        row.status = 'OFF_SHELF'
        this.$message.success('下架成功')
        this.calculateStats()
      } catch (error) {
        if (error !== 'cancel') {
          const msg = error.response?.data?.message || '下架失败'
          this.$message.error(msg)
        }
      } finally {
        this.$set(row, 'loading', false)
      }
    },
    async handleOnShelf(row) {
      if (row.status === 'SOLD_OUT' && row.stock <= 0) {
        this.$message.warning('库存为0，请先编辑商品添加库存')
        return
      }
      try {
        await this.$confirm('确定要上架该商品吗？上架后消费者可以购买。', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'success'
        })
        this.$set(row, 'loading', true)
        await productApi.onShelfProduct(row.id)
        row.status = 'AVAILABLE'
        this.$message.success('上架成功')
        this.calculateStats()
      } catch (error) {
        if (error !== 'cancel') {
          const msg = error.response?.data?.message || '上架失败'
          this.$message.error(msg)
        }
      } finally {
        this.$set(row, 'loading', false)
      }
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除该商品吗？删除后不可恢复。', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'error'
        })
        await productApi.deleteProduct(row.id)
        const index = this.products.findIndex(p => p.id === row.id)
        if (index > -1) {
          this.products.splice(index, 1)
        }
        this.$message.success('删除成功')
        this.calculateStats()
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

.filter-bar {
  margin-bottom: 20px;
}

.filter-bar ::v-deep .el-tabs__header {
  margin-bottom: 0;
}

.products-list {
  padding: 0;
}

.product-info {
  display: flex;
  align-items: center;
}

.product-thumb {
  width: 80px;
  height: 80px;
  overflow: hidden;
  border-radius: 4px;
  background-color: #f5f5f5;
  flex-shrink: 0;
}

.product-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-detail {
  margin-left: 12px;
  flex: 1;
  min-width: 0;
}

.product-name {
  font-size: 14px;
  color: #303133;
  margin-bottom: 6px;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-origin,
.product-date {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  margin-bottom: 4px;
}

.product-origin i,
.product-date i {
  margin-right: 4px;
}

.price {
  font-size: 16px;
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

.stat-card {
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.available .stat-number {
  color: #67C23A;
}

.off-shelf .stat-number {
  color: #909399;
}

.sold-out .stat-number {
  color: #E6A23C;
}

.total .stat-number {
  color: #409EFF;
}
</style>
