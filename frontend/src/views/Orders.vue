<template>
  <div class="orders-container">
    <h2 class="page-title">我的订单</h2>

    <el-card>
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="全部订单" name="all">
        </el-tab-pane>
        <el-tab-pane label="待支付" name="PENDING">
        </el-tab-pane>
        <el-tab-pane label="已支付" name="PAID">
        </el-tab-pane>
        <el-tab-pane label="已发货" name="SHIPPED">
        </el-tab-pane>
        <el-tab-pane label="已完成" name="DELIVERED">
        </el-tab-pane>
      </el-tabs>

      <div class="orders-list" v-loading="loading">
        <div v-for="order in orders" :key="order.id" class="order-card">
          <div class="order-header">
            <span class="order-no">订单号: {{ order.orderNo }}</span>
            <span class="order-date">{{ order.createdAt }}</span>
            <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
          </div>

          <div class="order-items">
            <div v-for="item in order.orderItems" :key="item.id" class="order-item">
              <div class="item-info">
                <div class="item-thumb">
                  <img :src="item.product.imageUrl || defaultImage" alt="" />
                </div>
                <div class="item-detail">
                  <div class="item-name" @click="goToProduct(item.product.id)">{{ item.product.name }}</div>
                  <div class="item-price">¥{{ item.price }} / {{ item.product.unit || '斤' }} x {{ item.quantity }}</div>
                </div>
              </div>
              <div class="item-subtotal">
                ¥{{ (item.price * item.quantity).toFixed(2) }}
              </div>
            </div>
          </div>

          <div class="order-footer">
            <div class="order-total">
              订单金额: <span class="total-amount">¥{{ order.totalAmount }}</span>
            </div>
            <div class="order-actions">
              <el-button size="small" @click="viewOrder(order.id)">查看详情</el-button>
              <el-button
                v-if="order.status === 'PENDING'"
                type="primary"
                size="small"
                @click="handlePay(order)"
                :loading="paying"
              >
                去支付
              </el-button>
              <el-button
                v-if="order.status === 'SHIPPED'"
                type="success"
                size="small"
                @click="handleConfirm(order)"
                :loading="confirming"
              >
                确认收货
              </el-button>
            </div>
          </div>
        </div>

        <el-empty v-if="orders.length === 0 && !loading" description="暂无订单" />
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

    <el-dialog title="支付订单" :visible.sync="showPayDialog" width="400px">
      <div class="pay-dialog-content">
        <p>订单金额: <span class="pay-amount">¥{{ currentOrder?.totalAmount }}</span></p>
        <div class="pay-methods">
          <el-radio-group v-model="payMethod">
            <el-radio label="ALIPAY">支付宝</el-radio>
            <el-radio label="WECHAT">微信支付</el-radio>
          </el-radio-group>
        </div>
        <p class="pay-tip">支付将使用模拟支付接口，直接标记订单为支付成功</p>
      </div>
      <span slot="footer" class="dialog-footer">
        <el-button @click="showPayDialog = false">取消</el-button>
        <el-button type="primary" @click="submitPay" :loading="paying">确认支付</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import * as orderApi from '@/api/order'

export default {
  name: 'Orders',
  data() {
    return {
      loading: false,
      paying: false,
      confirming: false,
      activeTab: 'all',
      orders: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      showPayDialog: false,
      currentOrder: null,
      payMethod: 'ALIPAY',
      defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20vegetables%20and%20fruits%20farm%20products&image_size=square'
    }
  },
  created() {
    this.loadOrders()
  },
  methods: {
    async loadOrders() {
      this.loading = true
      try {
        const params = {
          page: this.currentPage - 1,
          size: this.pageSize
        }
        if (this.activeTab !== 'all') {
          params.status = this.activeTab
        }
        const response = await orderApi.getMyOrders(params)
        this.orders = response.content || []
        this.total = response.totalElements || 0
      } catch (error) {
        this.$message.error('加载订单失败')
      } finally {
        this.loading = false
      }
    },
    handleTabClick() {
      this.currentPage = 1
      this.loadOrders()
    },
    getStatusType(status) {
      const types = {
        PENDING: 'warning',
        PAID: 'primary',
        SHIPPED: 'info',
        DELIVERED: 'success'
      }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = {
        PENDING: '待支付',
        PAID: '已支付',
        SHIPPED: '已发货',
        DELIVERED: '已完成'
      }
      return texts[status] || status
    },
    goToProduct(productId) {
      this.$router.push(`/products/${productId}`)
    },
    viewOrder(orderId) {
      this.$router.push(`/orders/${orderId}`)
    },
    handlePay(order) {
      this.currentOrder = order
      this.showPayDialog = true
    },
    async submitPay() {
      if (!this.currentOrder) return
      this.paying = true
      try {
        await orderApi.payOrder(this.currentOrder.id, this.payMethod)
        this.$message.success('支付成功')
        this.showPayDialog = false
        this.loadOrders()
      } catch (error) {
        const msg = error.response?.data?.message || '支付失败'
        this.$message.error(msg)
      } finally {
        this.paying = false
      }
    },
    async handleConfirm(order) {
      try {
        await this.$confirm('确认已收到货物吗？', '提示', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        })
        this.confirming = true
        await orderApi.confirmDelivery(order.id)
        this.$message.success('确认收货成功')
        this.loadOrders()
      } catch (error) {
        if (error !== 'cancel') {
          const msg = error.response?.data?.message || '操作失败'
          this.$message.error(msg)
        }
      } finally {
        this.confirming = false
      }
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.loadOrders()
    },
    handleCurrentChange(val) {
      this.currentPage = val
      this.loadOrders()
    }
  }
}
</script>

<style scoped>
.orders-container {
  max-width: 1000px;
  margin: 0 auto;
}

.page-title {
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.order-card {
  border: 1px solid #ebeef5;
  border-radius: 4px;
  margin-bottom: 20px;
  overflow: hidden;
}

.order-header {
  background-color: #f5f7fa;
  padding: 15px 20px;
  display: flex;
  align-items: center;
  gap: 20px;
}

.order-no {
  font-weight: bold;
  color: #303133;
}

.order-date {
  color: #909399;
  font-size: 14px;
}

.order-items {
  padding: 15px 20px;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.order-item:last-child {
  border-bottom: none;
}

.item-info {
  display: flex;
  align-items: center;
  flex: 1;
}

.item-thumb {
  width: 80px;
  height: 80px;
  overflow: hidden;
  border-radius: 4px;
  background-color: #f5f5f5;
}

.item-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.item-detail {
  margin-left: 15px;
}

.item-name {
  font-size: 14px;
  color: #303133;
  margin-bottom: 8px;
  cursor: pointer;
}

.item-name:hover {
  color: #409eff;
}

.item-price {
  font-size: 13px;
  color: #909399;
}

.item-subtotal {
  font-size: 16px;
  font-weight: bold;
  color: #f56c6c;
  min-width: 100px;
  text-align: right;
}

.order-footer {
  padding: 15px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid #ebeef5;
}

.order-total {
  font-size: 14px;
  color: #606266;
}

.total-amount {
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.pay-dialog-content {
  text-align: center;
  padding: 20px;
}

.pay-amount {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
}

.pay-methods {
  margin: 20px 0;
}

.pay-tip {
  font-size: 12px;
  color: #909399;
}
</style>
