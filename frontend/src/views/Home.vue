<template>
  <div class="home-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="solar-term-card">
          <div slot="header" class="card-header">
            <i class="el-icon-date"></i>
            <span>当前节气</span>
          </div>
          <div class="solar-term-content" v-if="currentSolarTerm">
            <div class="solar-term-name">{{ currentSolarTerm.data.name }}</div>
            <div class="solar-term-date">{{ currentSolarTerm.data.date }}</div>
            <div class="solar-term-desc">{{ currentSolarTerm.currentSolarTermDesc }}</div>
          </div>
          <el-skeleton v-else :rows="3" animated></el-skeleton>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card class="location-card">
          <div slot="header" class="card-header">
            <i class="el-icon-location"></i>
            <span>位置信息</span>
            <el-button type="text" size="small" @click="getLocation">
              <i class="el-icon-refresh"></i> 重新定位
            </el-button>
          </div>
          <div class="location-content">
            <div v-if="location.province">
              <el-tag type="success" size="medium">{{ location.province }}</el-tag>
              <el-tag type="primary" size="medium" style="margin-left: 10px;">{{ location.city }}</el-tag>
              <el-tag v-if="location.district" type="info" size="medium" style="margin-left: 10px;">{{ location.district }}</el-tag>
            </div>
            <div v-else>
              <el-alert title="点击按钮获取位置信息，或在个人中心设置默认地址" type="info" show-icon></el-alert>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card class="advice-card">
          <div slot="header" class="card-header">
            <i class="el-icon-notebook-1"></i>
            <span>农事建议</span>
          </div>
          <div v-loading="loading" class="advice-list">
            <el-timeline v-if="adviceList.length > 0">
              <el-timeline-item
                v-for="(advice, index) in adviceList"
                :key="advice.id"
                :type="getAdviceType(index)"
                placement="top"
              >
                <el-card>
                  <h4>{{ advice.title }}</h4>
                  <p>{{ advice.content }}</p>
                  <div style="margin-top: 10px;">
                    <el-tag size="small" :type="advice.category === '作物管理' ? 'success' : 'info'">
                      {{ advice.category || '农事建议' }}
                    </el-tag>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-else description="暂无农事建议" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as farmingAdviceApi from '@/api/farmingAdvice'
import * as solarTermApi from '@/api/solarTerm'

export default {
  name: 'Home',
  data() {
    return {
      loading: false,
      currentSolarTerm: null,
      location: {
        province: '',
        city: '',
        district: ''
      },
      adviceList: []
    }
  },
  created() {
    this.loadCurrentSolarTerm()
    this.loadFarmingAdvice()
  },
  methods: {
    async loadCurrentSolarTerm() {
      try {
        this.currentSolarTerm = await solarTermApi.getCurrentSolarTerm()
      } catch (error) {
        console.error('获取当前节气失败', error)
      }
    },
    async loadFarmingAdvice() {
      this.loading = true
      try {
        const response = await farmingAdviceApi.getCurrentAdvice()
        if (response.advice) {
          this.adviceList = response.advice
        }
      } catch (error) {
        console.error('获取农事建议失败', error)
      } finally {
        this.loading = false
      }
    },
    getLocation() {
      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          async position => {
            const { latitude, longitude } = position.coords
            try {
              const response = await farmingAdviceApi.getAdviceByLocation({
                latitude,
                longitude
              })
              this.location = {
                province: response.province,
                city: response.city,
                district: response.district
              }
              if (response.advice) {
                this.adviceList = response.advice
              }
              this.$message.success('位置获取成功')
            } catch (error) {
              this.$message.error('位置解析失败')
            }
          },
          error => {
            this.$message.error('获取位置失败，请允许浏览器获取位置')
          }
        )
      } else {
        this.$message.error('您的浏览器不支持地理定位')
      }
    },
    getAdviceType(index) {
      const types = ['primary', 'success', 'warning', 'danger', 'info']
      return types[index % types.length]
    }
  }
}
</script>

<style scoped>
.home-container {
  max-width: 1000px;
  margin: 0 auto;
}

.card-header {
  font-size: 18px;
  font-weight: bold;
  display: flex;
  align-items: center;
}

.card-header i {
  margin-right: 8px;
  color: #4CAF50;
}

.solar-term-card {
  background: linear-gradient(135deg, #4CAF50 0%, #8BC34A 100%);
  color: #fff;
  border: none;
}

.solar-term-card ::v-deep .el-card__header {
  border-bottom-color: rgba(255, 255, 255, 0.3);
}

.solar-term-content {
  text-align: center;
  padding: 20px 0;
}

.solar-term-name {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 10px;
}

.solar-term-date {
  font-size: 16px;
  opacity: 0.9;
  margin-bottom: 15px;
}

.solar-term-desc {
  font-size: 14px;
  opacity: 0.85;
  line-height: 1.6;
}

.location-content {
  padding: 10px 0;
}

.advice-list {
  padding: 10px 0;
}

.advice-list h4 {
  margin: 0 0 10px 0;
  color: #333;
}

.advice-list p {
  margin: 0;
  color: #606266;
  line-height: 1.6;
}
</style>
