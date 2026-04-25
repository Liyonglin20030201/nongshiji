<template>
  <div class="order-detail-container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/orders' }">我的订单</el-breadcrumb-item>
      <el-breadcrumb-item>订单详情</el-breadcrumb-item>
    </el-breadcrumb>

    <el-card v-loading="loading">
      <div v-if="order">
        <div class="order-status-section">
          <div class="status-info">
            <el-steps :active="getStepActive()" finish-status="success" simple>
              <el-step title="待支付"></el-step>
              <el-step title="已支付"></el-step>
              <el-step title="已发货"></el-step>
              <el-step title="已完成"></el-step>
            </el-steps>
            <div class="status-text">
              <el-tag :type="getStatusType(order.status)" size="large">{{ getStatusText(order.status) }}</el-tag>
            </div>
          </div>
        </div>

        <el-divider></el-divider>

        <div class="order-info-section">
          <h3>收货信息</h3>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="收货人">{{ order.receiverName }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ order.receiverPhone }}</el-descriptions-item>
            <el-descriptions-item label="收货地址">{{ order.receiverAddress }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <el-divider></el-divider>

        <div class="order-goods-section">
          <h3>订单商品</h3>
          <el-table :data="order.orderItems" style="width: 100%">
            <el-table-column label="商品信息" min-width="300">
              <template slot-scope="scope">
                <div class="product-info">
                  <div class="product-thumb">
                    <img :src="scope.row.product.imageUrl || defaultImage" alt="" />
                  </div>
                  <div class="product-detail">
                    <div class="product-name" @click="goToProduct(scope.row.product.id)">{{ scope.row.product.name }}</div>
                    <div class="product-origin">
                      <i class="el-icon-location"></i>
                      {{ scope.row.product.originProvince }} {{ scope.row.product.originCity }}
                    </div>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="单价" width="120">
              <template slot-scope="scope">
                <span class="price">¥{{ scope.row.price }}</span>
              </template>
            </el-table-column>
            <el-table-column label="数量" width="100">
              <template slot-scope="scope">
                {{ scope.row.quantity }}
              </template>
            </el-table-column>
            <el-table-column label="小计" width="120">
              <template slot-scope="scope">
                <span class="subtotal">¥{{ (scope.row.price * scope.row.quantity).toFixed(2) }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <el-divider></el-divider>

        <div class="order-amount-section">
          <h3>订单金额</h3>
          <div class="amount-row">
            <span class="label">商品总额:</span>
            <span class="value">¥{{ order.totalAmount }}</span>
          </div>
          <div class="amount-row">
            <span class="label">运费:</span>
            <span class="value">¥0.00</span>
          </div>
          <div class="amount-row total-row">
            <span class="label">实付金额:</span>
            <span class="value total-amount">¥{{ order.totalAmount }}</span>
          </div>
        </div>

        <el-divider></el-divider>

        <div class="order-info-section">
          <h3>订单信息</h3>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="订单编号">{{ order.orderNo }}</el-descriptions-item>
            <el-descriptions-item label="支付方式">{{ getPaymentText(order.paymentMethod) }}</el-descriptions-item>
            <el-descriptions-item label="下单时间">{{ order.createdAt }}</el-descriptions-item>
            <el-descriptions-item label="支付时间">{{ order.paidAt || '-' }}</el-descriptions-item>
            <el-descriptions-item label="发货时间">{{ order.shippedAt || '-' }}</el-descriptions-item>
            <el-descriptions-item label="确认收货时间">{{ order.deliveredAt || '-' }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="order-actions" style="margin-top: 20px;">
          <el-button v-if="order.status === 'PENDING'" type="primary" @click="handlePay" :loading="paying">
            去支付
          </el-button>
          <el-button v-if="order.status === 'SHIPPED'" type="success" @click="handleConfirm" :loading="confirming">
            确认收货
          </el-button>
        </div>
      </div>
    </el-card>

    <el-dialog title="支付订单" :visible.sync="showPayDialog" width="400px">
      <div class="pay-dialog-content">
        <p>订单金额: <span class="pay-amount">¥{{ order?.totalAmount }}</span></p>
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
  name: 'OrderDetail',
  data() {
    return {
      loading: false,
      paying: false,
      confirming: false,
      order: null,
      showPayDialog: false,
      payMethod: 'ALIPAY',
      defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20vegetables%20and%20fruits%20farm%20products&image_size=square'
    }
  },
  created() {
    this.loadOrder()
  },
  methods: {
    async loadOrder() {
      this.loading = true
      try {
        this.order = await orderApi.getOrder(this.$route.params.id)
      } catch (error) {
        this.$message.error('订单不存在')
        this.$router.push('/orders')
      } finally {
        this.loading = false
      }
    },
    getStepActive() {
      const steps = {
        PENDING: 0,
        PAID: 1,
        SHIPPED: 2,
        DELIVERED: 3
      }
      return steps[this.order.status] || 0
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
    getPaymentText(method) {
      const texts = {
        ALIPAY: '支付宝',
        WECHAT: '微信支付'
      }
      return texts[method] || method
    },
    goToProduct(productId) {
      this.$router.push(`/products/${productId}`)
    },
    handlePay() {
      this.showPayDialog = true
    },
    async submitPay() {
      if (!this.order) return
      this.paying = true
      try {
        await orderApi.payOrder(this.order.id, this.payMethod)
        this.$message.success('支付成功')
        this.showPayDialog = false
        this.loadOrder()
      } catch (error) {
        const msg = error.response?.data?.message || '支付失败'
        this.$message.error(msg)
      } finally {
        this.paying = false
      }
    },
    async handleConfirm() {
      try {
        await this.$confirm('确认已收到货物吗？', '提示', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        })
        this.confirming = true
        await orderApi.confirmDelivery(this.order.id)
        this.$message.success('确认收货成功')
        this.loadOrder()
      } catch (error) {
        if (error !== 'cancel') {
          const msg = error.response?.data?.message || '操作失败'
          this.$message.error(msg)
        }
      } finally {
        this.confirming = false
      }
    }
  }
}
</script>

<style scoped>
.order-detail-container {
  max-width: 1000px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.order-status-section {
  padding: 20px;
}

.status-info {
  max-width: 600px;
  margin: 0 auto;
}

.status-text {
  text-align: center;
  margin-top: 20px;
}

.order-info-section h3 {
  margin-bottom: 15px;
  font-size: 16px;
  color: #303133;
}

.order-goods-section h3 {
  margin-bottom: 15px;
  font-size: 16px;
  color: #303133;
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
}

.product-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-detail {
  margin-left: 15px;
  flex: 1;
}

.product-name {
  font-size: 14px;
  color: #303133;
  margin-bottom: 8px;
  cursor: pointer;
}

.product-name:hover {
  color: #409eff;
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

.subtotal {
  font-size: 14px;
  font-weight: bold;
  color: #f56c6c;
}

.order-amount-section h3 {
  margin-bottom: 15px;
  font-size: 16px;
  color: #303133;
}

.amount-row {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #606266;
}

.total-row {
  font-weight: bold;
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
}

.total-amount {
  font-size: 18px;
  color: #f56c6c;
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
