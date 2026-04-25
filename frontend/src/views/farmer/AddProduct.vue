<template>
  <div class="add-product-container">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/farmer/products' }">商品管理</el-breadcrumb-item>
      <el-breadcrumb-item>{{ isEdit ? '编辑商品' : '发布新商品' }}</el-breadcrumb-item>
    </el-breadcrumb>

    <el-card>
      <el-form :model="productForm" :rules="rules" ref="productForm" label-width="120px" style="max-width: 600px;">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="productForm.name" placeholder="请输入商品名称"></el-input>
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单价" prop="price">
              <el-input-number
                v-model="productForm.price"
                :min="0"
                :precision="2"
                :step="1"
                style="width: 100%;"
              ></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input-number
                v-model="productForm.stock"
                :min="0"
                :precision="0"
                :step="1"
                style="width: 100%;"
              ></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="单位" prop="unit">
          <el-select v-model="productForm.unit" placeholder="请选择单位" style="width: 200px;">
            <el-option label="斤" value="斤"></el-option>
            <el-option label="公斤" value="公斤"></el-option>
            <el-option label="个" value="个"></el-option>
            <el-option label="袋" value="袋"></el-option>
            <el-option label="箱" value="箱"></el-option>
            <el-option label="件" value="件"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="productForm.description"
            type="textarea"
            :rows="4"
            placeholder="请输入商品描述"
          ></el-input>
        </el-form-item>

        <el-form-item label="预计发货时间" prop="expectedShipDate">
          <el-date-picker
            v-model="productForm.expectedShipDate"
            type="date"
            placeholder="选择预计发货日期"
            style="width: 200px;"
            value-format="yyyy-MM-dd"
          ></el-date-picker>
        </el-form-item>

        <el-divider content-position="left">产地信息</el-divider>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="省份" prop="originProvince">
              <el-input v-model="productForm.originProvince" placeholder="如：北京市"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="城市" prop="originCity">
              <el-input v-model="productForm.originCity" placeholder="如：北京市"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区县" prop="originDistrict">
              <el-input v-model="productForm.originDistrict" placeholder="如：海淀区"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="商品图片">
          <el-input v-model="productForm.imageUrl" placeholder="请输入图片URL（可选）"></el-input>
          <div class="image-preview" v-if="productForm.imageUrl">
            <img :src="productForm.imageUrl" alt="预览" @error="handleImageError" />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitting">
            {{ isEdit ? '保存修改' : '发布商品' }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import * as productApi from '@/api/product'

export default {
  name: 'AddProduct',
  data() {
    return {
      submitting: false,
      isEdit: false,
      productId: null,
      productForm: {
        name: '',
        price: 0,
        stock: 0,
        unit: '斤',
        description: '',
        expectedShipDate: '',
        originProvince: '',
        originCity: '',
        originDistrict: '',
        imageUrl: ''
      },
      rules: {
        name: [
          { required: true, message: '请输入商品名称', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        price: [
          { required: true, message: '请输入单价', trigger: 'blur' },
          { type: 'number', min: 0.01, message: '单价必须大于0', trigger: 'blur' }
        ],
        stock: [
          { required: true, message: '请输入库存', trigger: 'blur' },
          { type: 'number', min: 1, message: '库存必须大于0', trigger: 'blur' }
        ],
        expectedShipDate: [
          { required: true, message: '请选择预计发货时间', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    if (this.$route.params.id) {
      this.isEdit = true
      this.productId = this.$route.params.id
      this.loadProduct()
    }
  },
  methods: {
    async loadProduct() {
      try {
        const product = await productApi.getPublicProduct(this.productId)
        this.productForm = {
          name: product.name,
          price: product.price,
          stock: product.stock,
          unit: product.unit || '斤',
          description: product.description || '',
          expectedShipDate: product.expectedShipDate,
          originProvince: product.originProvince || '',
          originCity: product.originCity || '',
          originDistrict: product.originDistrict || '',
          imageUrl: product.imageUrl || ''
        }
      } catch (error) {
        this.$message.error('加载商品失败')
        this.$router.push('/farmer/products')
      }
    },
    handleImageError() {
      this.$message.warning('图片URL无效')
    },
    async handleSubmit() {
      this.$refs.productForm.validate(async valid => {
        if (valid) {
          this.submitting = true
          try {
            if (this.isEdit) {
              await productApi.updateProduct(this.productId, this.productForm)
              this.$message.success('修改成功')
            } else {
              await productApi.createProduct(this.productForm)
              this.$message.success('发布成功')
            }
            this.$router.push('/farmer/products')
          } catch (error) {
            const msg = error.response?.data?.message || (this.isEdit ? '修改失败' : '发布失败')
            this.$message.error(msg)
          } finally {
            this.submitting = false
          }
        }
      })
    },
    handleCancel() {
      this.$router.push('/farmer/products')
    }
  }
}
</script>

<style scoped>
.add-product-container {
  max-width: 800px;
  margin: 0 auto;
}

.breadcrumb {
  margin-bottom: 20px;
}

.image-preview {
  margin-top: 10px;
  max-width: 200px;
  max-height: 200px;
  overflow: hidden;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.image-preview img {
  width: 100%;
  height: auto;
  display: block;
}
</style>
