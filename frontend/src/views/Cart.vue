<template>
  <div class="cart-container">
    <h2 class="page-title">购物车</h2>

    <el-card v-loading="loading">
      <template v-if="cartItems.length > 0">
        <el-table :data="cartItems" style="width: 100%">
          <el-table-column type="selection" width="55" v-model="selectedIds" @selection-change="handleSelectionChange">
          </el-table-column>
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
              <span class="price">¥{{ scope.row.product.price }}</span>
              <span class="unit">/{{ scope.row.product.unit || '斤' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="180">
            <template slot-scope="scope">
              <el-input-number
                v-model="scope.row.quantity"
                :min="1"
                :max="scope.row.product.stock"
                :disabled="updating"
                @change="handleQuantityChange(scope.row)"
              >
              </el-input-number>
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template slot-scope="scope">
              <span class="subtotal">¥{{ (scope.row.product.price * scope.row.quantity).toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template slot-scope="scope">
              <el-button type="text" @click="handleRemove(scope.row)" :disabled="updating">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="cart-footer">
          <div class="footer-left">
            <el-button @click="removeSelected" :disabled="selectedItems.length === 0">
              删除选中
            </el-button>
          </div>
          <div class="footer-right">
            <span class="total-text">
              已选 <span class="total-count">{{ selectedItems.length }}</span> 件商品，
              合计: <span class="total-amount">¥{{ selectedTotal.toFixed(2) }}</span>
            </span>
            <el-button
              type="primary"
              size="large"
              @click="handleCheckout"
              :disabled="selectedItems.length === 0"
              :loading="checkingOut"
            >
              去结算
            </el-button>
          </div>
        </div>
      </template>

      <el-empty v-else description="购物车空空如也">
        <el-button type="primary" @click="$router.push('/products')">去逛逛</el-button>
      </el-empty>
    </el-card>

    <el-dialog title="确认订单" :visible.sync="showOrderDialog" width="600px">
      <el-form :model="orderForm" label-width="100px">
        <el-form-item label="收货人" required>
          <el-input v-model="orderForm.receiverName" placeholder="请输入收货人姓名"></el-input>
        </el-form-item>
        <el-form-item label="联系电话" required>
          <el-input v-model="orderForm.receiverPhone" placeholder="请输入联系电话"></el-input>
        </el-form-item>
        <el-form-item label="收货地址" required>
          <el-input
            v-model="orderForm.receiverAddress"
            type="textarea"
            :rows="3"
            placeholder="请输入详细收货地址"
          ></el-input>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-radio-group v-model="orderForm.paymentMethod">
            <el-radio label="ALIPAY">支付宝</el-radio>
            <el-radio label="WECHAT">微信支付</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <div class="order-summary">
        <div class="summary-title">订单商品</div>
        <div class="summary-items">
          <div v-for="item in selectedItems" :key="item.id" class="summary-item">
            <span>{{ item.product.name }}</span>
            <span>x {{ item.quantity }}</span>
            <span>¥{{ (item.product.price * item.quantity).toFixed(2) }}</span>
          </div>
        </div>
        <div class="summary-total">
          总计: <span class="total-amount">¥{{ selectedTotal.toFixed(2) }}</span>
        </div>
      </div>

      <span slot="footer" class="dialog-footer">
        <el-button @click="showOrderDialog = false">取消</el-button>
        <el-button type="primary" @click="submitOrder" :loading="submitting">提交订单</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { mapState, mapActions, mapGetters } from 'vuex'
import * as orderApi from '@/api/order'

export default {
  name: 'Cart',
  data() {
    return {
      loading: false,
      updating: false,
      checkingOut: false,
      submitting: false,
      selectedIds: [],
      selectedItems: [],
      showOrderDialog: false,
      orderForm: {
        receiverName: '',
        receiverPhone: '',
        receiverAddress: '',
        paymentMethod: 'ALIPAY'
      },
      defaultImage: 'https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=fresh%20vegetables%20and%20fruits%20farm%20products&image_size=square'
    }
  },
  computed: {
    ...mapState(['cartItems']),
    ...mapGetters(['cartTotal']),
    selectedTotal() {
      return this.selectedItems.reduce((sum, item) => {
        return sum + (item.product?.price || 0) * (item.quantity || 0)
      }, 0)
    }
  },
  created() {
    this.loadCart()
  },
  methods: {
    ...mapActions(['fetchCart', 'updateCartItem', 'removeFromCart']),
    async loadCart() {
      this.loading = true
      try {
        await this.fetchCart()
      } catch (error) {
        this.$message.error('加载购物车失败')
      } finally {
        this.loading = false
      }
    },
    handleSelectionChange(selection) {
      this.selectedItems = selection
      this.selectedIds = selection.map(item => item.id)
    },
    async handleQuantityChange(row) {
      this.updating = true
      try {
        await this.updateCartItem({ id: row.id, quantity: row.quantity })
      } catch (error) {
        this.$message.error('更新数量失败')
        await this.fetchCart()
      } finally {
        this.updating = false
      }
    },
    async handleRemove(row) {
      try {
        await this.removeFromCart(row.id)
        this.$message.success('已移除')
      } catch (error) {
        this.$message.error('移除失败')
      }
    },
    async removeSelected() {
      for (const item of this.selectedItems) {
        try {
          await this.removeFromCart(item.id)
        } catch (error) {
          console.error('移除失败', error)
        }
      }
      this.$message.success('已移除选中商品')
      this.selectedItems = []
      this.selectedIds = []
    },
    goToProduct(productId) {
      this.$router.push(`/products/${productId}`)
    },
    handleCheckout() {
      if (this.selectedItems.length === 0) {
        this.$message.warning('请选择要结算的商品')
        return
      }
      this.showOrderDialog = true
    },
    async submitOrder() {
      if (!this.orderForm.receiverName || !this.orderForm.receiverPhone || !this.orderForm.receiverAddress) {
        this.$message.warning('请填写完整的收货信息')
        return
      }

      this.submitting = true
      try {
        const response = await orderApi.createOrder({
          cartItemIds: this.selectedItems.map(item => item.id),
          receiverName: this.orderForm.receiverName,
          receiverPhone: this.orderForm.receiverPhone,
          receiverAddress: this.orderForm.receiverAddress,
          paymentMethod: this.orderForm.paymentMethod
        })

        this.$message.success('订单提交成功，支付完成')
        this.showOrderDialog = false
        await this.fetchCart()
        this.selectedItems = []
        this.selectedIds = []
        this.$router.push(`/orders/${response.id}`)
      } catch (error) {
        const msg = error.response?.data?.message || '订单提交失败'
        this.$message.error(msg)
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
.cart-container {
  max-width: 1000px;
  margin: 0 auto;
}

.page-title {
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: bold;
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
  font-size: 16px;
  font-weight: bold;
  color: #f56c6c;
}

.unit {
  font-size: 12px;
  color: #909399;
}

.subtotal {
  font-size: 16px;
  font-weight: bold;
  color: #f56c6c;
}

.cart-footer {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.total-text {
  font-size: 14px;
  color: #606266;
}

.total-count {
  color: #f56c6c;
  font-weight: bold;
}

.total-amount {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
}

.order-summary {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.summary-title {
  font-weight: bold;
  margin-bottom: 10px;
}

.summary-items {
  margin-bottom: 10px;
}

.summary-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px dashed #dcdfe6;
}

.summary-item:last-child {
  border-bottom: none;
}

.summary-total {
  text-align: right;
  font-size: 16px;
}
</style>
