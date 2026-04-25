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
            <div class="solar-term-name">{{ currentSolarTerm.name }}</div>
            <div class="solar-term-date">{{ currentSolarTerm.date }}</div>
            <div class="solar-term-desc">{{ currentSolarTerm.description }}</div>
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
            <el-button-group style="margin-left: auto;">
              <el-button type="primary" size="small" @click="getCurrentLocation" :loading="gettingLocation">
                <i class="el-icon-position"></i> 获取当前位置
              </el-button>
              <el-button type="text" size="small" @click="showLocationDialog">
                <i class="el-icon-edit"></i> 手动选择
              </el-button>
            </el-button-group>
          </div>
          <div class="location-content">
            <div v-if="currentLocation.province">
              <el-alert
                :title="locationMessage"
                type="success"
                show-icon
                :closable="false"
              >
              </el-alert>
              <div style="margin-top: 15px;">
                <el-tag type="success" size="large">{{ currentLocation.province }}</el-tag>
                <el-tag type="primary" size="large" style="margin-left: 10px;" v-if="currentLocation.city">{{ currentLocation.city }}</el-tag>
                <el-tag type="info" size="large" style="margin-left: 10px;" v-if="currentLocation.district">{{ currentLocation.district }}</el-tag>
              </div>
            </div>
            <div v-else>
              <el-alert title="点击「获取当前位置」按钮获取您的位置，或者点击「手动选择」来设置位置，系统将根据位置为您推送对应的农事建议" type="info" show-icon :closable="false">
              </el-alert>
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
            <el-tag v-if="adviceList.length > 0" type="success" size="small" style="margin-left: 10px;">
              共 {{ adviceList.length }} 条建议
            </el-tag>
            <el-tag v-else-if="!loading" type="warning" size="small" style="margin-left: 10px;">
              暂无匹配建议
            </el-tag>
          </div>
          <div v-loading="loading" class="advice-list">
            <div v-if="adviceList.length > 0">
              <div
                v-for="(advice, index) in adviceList"
                :key="advice.id"
                class="advice-item"
                :class="`advice-item-${index % 4}`"
              >
                <div class="advice-icon">
                  <i :class="getAdviceIcon(advice.category)"></i>
                </div>
                <div class="advice-content">
                  <div class="advice-title">
                    <span class="title-text">{{ advice.title }}</span>
                    <el-tag v-if="advice.province" size="small" type="info" style="margin-left: 10px;">
                      {{ advice.province }}
                      <span v-if="advice.city">{{ ' · ' + advice.city }}</span>
                    </el-tag>
                    <el-tag v-else size="small" type="info" style="margin-left: 10px;">
                      全国通用
                    </el-tag>
                  </div>
                  <div class="advice-text">{{ advice.content }}</div>
                  <div class="advice-meta">
                    <el-tag size="mini" :type="getCategoryType(advice.category)">
                      {{ advice.category || '农事建议' }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </div>

            <el-empty v-else-if="!loading" description="暂无农事建议">
              <template #description>
                <div>
                  <p>当前位置暂无匹配的农事建议</p>
                  <p style="margin-top: 10px;">请尝试获取位置或选择其他地区</p>
                </div>
              </template>
              <el-button type="primary" @click="showLocationDialog">选择地区</el-button>
            </el-empty>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog title="选择地区" :visible.sync="locationDialogVisible" width="500px">
      <el-form :model="manualLocation" label-width="80px">
        <el-form-item label="省份">
          <el-select
            v-model="manualLocation.province"
            placeholder="请选择省份"
            style="width: 100%;"
            @change="onProvinceChange"
          >
            <el-option
              v-for="province in provinces"
              :key="province"
              :label="province"
              :value="province"
            ></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="城市">
          <el-select
            v-model="manualLocation.city"
            placeholder="请选择城市"
            style="width: 100%;"
            :disabled="!manualLocation.province"
            clearable
          >
            <el-option
              v-for="city in cities"
              :key="city"
              :label="city"
              :value="city"
            ></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="locationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="applyManualLocation">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import * as farmingAdviceApi from '@/api/farmingAdvice'
import * as solarTermApi from '@/api/solarTerm'
import { mapState } from 'vuex'

const provinces = [
  '北京市', '天津市', '河北省', '山西省', '内蒙古自治区',
  '辽宁省', '吉林省', '黑龙江省',
  '上海市', '江苏省', '浙江省', '安徽省', '福建省', '江西省', '山东省',
  '河南省', '湖北省', '湖南省', '广东省', '广西壮族自治区', '海南省',
  '重庆市', '四川省', '贵州省', '云南省', '西藏自治区',
  '陕西省', '甘肃省', '青海省', '宁夏回族自治区', '新疆维吾尔自治区',
  '台湾省', '香港特别行政区', '澳门特别行政区'
]

const cityMap = {
  '北京市': ['北京市'],
  '天津市': ['天津市'],
  '河北省': ['石家庄市', '唐山市', '秦皇岛市', '邯郸市', '邢台市', '保定市', '张家口市', '承德市', '沧州市', '廊坊市', '衡水市'],
  '山西省': ['太原市', '大同市', '阳泉市', '长治市', '晋城市', '朔州市', '晋中市', '运城市', '忻州市', '临汾市', '吕梁市'],
  '内蒙古自治区': ['呼和浩特市', '包头市', '乌海市', '赤峰市', '通辽市', '鄂尔多斯市', '呼伦贝尔市', '巴彦淖尔市', '乌兰察布市'],
  '辽宁省': ['沈阳市', '大连市', '鞍山市', '抚顺市', '本溪市', '丹东市', '锦州市', '营口市', '阜新市', '辽阳市', '盘锦市', '铁岭市', '朝阳市', '葫芦岛市'],
  '吉林省': ['长春市', '吉林市', '四平市', '辽源市', '通化市', '白山市', '松原市', '白城市'],
  '黑龙江省': ['哈尔滨市', '齐齐哈尔市', '鸡西市', '鹤岗市', '双鸭山市', '大庆市', '伊春市', '佳木斯市', '七台河市', '牡丹江市', '黑河市', '绥化市'],
  '上海市': ['上海市'],
  '江苏省': ['南京市', '无锡市', '徐州市', '常州市', '苏州市', '南通市', '连云港市', '淮安市', '盐城市', '扬州市', '镇江市', '泰州市', '宿迁市'],
  '浙江省': ['杭州市', '宁波市', '温州市', '嘉兴市', '湖州市', '绍兴市', '金华市', '衢州市', '舟山市', '台州市', '丽水市'],
  '安徽省': ['合肥市', '芜湖市', '蚌埠市', '淮南市', '马鞍山市', '淮北市', '铜陵市', '安庆市', '黄山市', '滁州市', '阜阳市', '宿州市', '六安市', '亳州市', '池州市', '宣城市'],
  '福建省': ['福州市', '厦门市', '莆田市', '三明市', '泉州市', '漳州市', '南平市', '龙岩市', '宁德市'],
  '江西省': ['南昌市', '景德镇市', '萍乡市', '九江市', '新余市', '鹰潭市', '赣州市', '吉安市', '宜春市', '抚州市', '上饶市'],
  '山东省': ['济南市', '青岛市', '淄博市', '枣庄市', '东营市', '烟台市', '潍坊市', '济宁市', '泰安市', '威海市', '日照市', '临沂市', '德州市', '聊城市', '滨州市', '菏泽市'],
  '河南省': ['郑州市', '开封市', '洛阳市', '平顶山市', '安阳市', '鹤壁市', '新乡市', '焦作市', '濮阳市', '许昌市', '漯河市', '三门峡市', '南阳市', '商丘市', '信阳市', '周口市', '驻马店市'],
  '湖北省': ['武汉市', '黄石市', '十堰市', '宜昌市', '襄阳市', '鄂州市', '荆门市', '孝感市', '荆州市', '黄冈市', '咸宁市', '随州市'],
  '湖南省': ['长沙市', '株洲市', '湘潭市', '衡阳市', '邵阳市', '岳阳市', '常德市', '张家界市', '益阳市', '郴州市', '永州市', '怀化市', '娄底市'],
  '广东省': ['广州市', '韶关市', '深圳市', '珠海市', '汕头市', '佛山市', '江门市', '湛江市', '茂名市', '肇庆市', '惠州市', '梅州市', '汕尾市', '河源市', '阳江市', '清远市', '东莞市', '中山市', '潮州市', '揭阳市', '云浮市'],
  '广西壮族自治区': ['南宁市', '柳州市', '桂林市', '梧州市', '北海市', '防城港市', '钦州市', '贵港市', '玉林市', '百色市', '贺州市', '河池市', '来宾市', '崇左市'],
  '海南省': ['海口市', '三亚市', '三沙市', '儋州市'],
  '重庆市': ['重庆市'],
  '四川省': ['成都市', '自贡市', '攀枝花市', '泸州市', '德阳市', '绵阳市', '广元市', '遂宁市', '内江市', '乐山市', '南充市', '眉山市', '宜宾市', '广安市', '达州市', '雅安市', '巴中市', '资阳市'],
  '贵州省': ['贵阳市', '六盘水市', '遵义市', '安顺市', '毕节市', '铜仁市'],
  '云南省': ['昆明市', '曲靖市', '玉溪市', '保山市', '昭通市', '丽江市', '普洱市', '临沧市'],
  '西藏自治区': ['拉萨市', '日喀则市', '昌都市', '林芝市', '山南市', '那曲市'],
  '陕西省': ['西安市', '铜川市', '宝鸡市', '咸阳市', '渭南市', '延安市', '汉中市', '榆林市', '安康市', '商洛市'],
  '甘肃省': ['兰州市', '嘉峪关市', '金昌市', '白银市', '天水市', '武威市', '张掖市', '平凉市', '酒泉市', '庆阳市', '定西市', '陇南市'],
  '青海省': ['西宁市', '海东市'],
  '宁夏回族自治区': ['银川市', '石嘴山市', '吴忠市', '固原市', '中卫市'],
  '新疆维吾尔自治区': ['乌鲁木齐市', '克拉玛依市', '吐鲁番市', '哈密市']
}

export default {
  name: 'Home',
  data() {
    return {
      loading: false,
      gettingLocation: false,
      currentSolarTerm: null,
      currentLocation: {
        province: '',
        city: '',
        district: '',
        latitude: null,
        longitude: null
      },
      locationDialogVisible: false,
      manualLocation: {
        province: '',
        city: ''
      },
      provinces: provinces,
      cities: [],
      adviceList: []
    }
  },
  computed: {
    ...mapState(['user']),
    locationMessage() {
      let msg = '当前位置：'
      if (this.currentLocation.province) {
        msg += this.currentLocation.province
        if (this.currentLocation.city) {
          msg += ' · ' + this.currentLocation.city
        }
        if (this.currentLocation.district) {
          msg += ' · ' + this.currentLocation.district
        }
        msg += ' - 系统已根据此位置推送农事建议'
      }
      return msg
    }
  },
  created() {
    this.loadCurrentSolarTerm()
    this.loadFromStorage()
    if (this.currentLocation.province) {
      this.loadFarmingAdvice()
    } else if (this.user && this.user.province) {
      this.currentLocation.province = this.user.province
      this.currentLocation.city = this.user.city || ''
      this.loadFarmingAdvice()
    }
  },
  methods: {
    loadFromStorage() {
      const savedLocation = localStorage.getItem('nongshiji_location')
      if (savedLocation) {
        try {
          this.currentLocation = JSON.parse(savedLocation)
        } catch (e) {
          console.error('解析位置信息失败', e)
        }
      }
    },
    saveToStorage() {
      localStorage.setItem('nongshiji_location', JSON.stringify(this.currentLocation))
    },
    async loadCurrentSolarTerm() {
      try {
        const response = await solarTermApi.getCurrentSolarTerm()
        if (response.success) {
          this.currentSolarTerm = response.data
        }
      } catch (error) {
        console.error('获取当前节气失败', error)
      }
    },
    async loadFarmingAdvice() {
      this.loading = true
      try {
        const params = {}
        if (this.currentLocation.latitude && this.currentLocation.longitude) {
          params.latitude = this.currentLocation.latitude
          params.longitude = this.currentLocation.longitude
        }

        let response
        if (this.currentLocation.latitude && this.currentLocation.longitude) {
          response = await farmingAdviceApi.getCurrentAdvice(
            this.currentLocation.latitude,
            this.currentLocation.longitude
          )
        } else {
          response = await farmingAdviceApi.getCurrentAdvice()
        }

        if (response.advice) {
          this.adviceList = response.advice
        } else if (response.currentSolarTerm) {
          if (this.currentLocation.province) {
            const byTermResponse = await this.$http.get('/api/farming-advice/by-term', {
              params: {
                solarTerm: response.currentSolarTerm,
                province: this.currentLocation.province,
                city: this.currentLocation.city
              }
            })
            if (byTermResponse.data && byTermResponse.data.advice) {
              this.adviceList = byTermResponse.data.advice
            }
          }
        }
      } catch (error) {
        console.error('获取农事建议失败', error)
        this.$message.error('获取农事建议失败')
      } finally {
        this.loading = false
      }
    },
    async getCurrentLocation() {
      if (!navigator.geolocation) {
        this.$message.warning('您的浏览器不支持地理定位，请手动选择地区')
        this.showLocationDialog()
        return
      }

      this.gettingLocation = true

      try {
        const position = await new Promise((resolve, reject) => {
          navigator.geolocation.getCurrentPosition(resolve, reject, {
            enableHighAccuracy: true,
            timeout: 10000,
            maximumAge: 0
          })
        })

        const { latitude, longitude } = position.coords
        this.currentLocation.latitude = latitude
        this.currentLocation.longitude = longitude

        try {
          const response = await farmingAdviceApi.getAdviceByLocation({
            latitude,
            longitude
          })

          if (response.province) {
            this.currentLocation.province = response.province || ''
            this.currentLocation.city = response.city || ''
            this.currentLocation.district = response.district || ''
          }

          if (response.advice) {
            this.adviceList = response.advice
          }

          this.saveToStorage()
          this.$message.success('位置获取成功')
        } catch (error) {
          this.$message.warning('位置解析失败，请手动选择地区')
          this.showLocationDialog()
        }
      } catch (error) {
        console.error('获取位置失败', error)
        let errorMsg = '获取位置失败'
        if (error.code === 1) {
          errorMsg = '您拒绝了位置访问权限，请手动选择地区'
        } else if (error.code === 2) {
          errorMsg = '无法获取位置信息，请手动选择地区'
        } else if (error.code === 3) {
          errorMsg = '获取位置超时，请手动选择地区'
        }
        this.$message.warning(errorMsg)
        this.showLocationDialog()
      } finally {
        this.gettingLocation = false
      }
    },
    showLocationDialog() {
      this.manualLocation = {
        province: this.currentLocation.province || '',
        city: this.currentLocation.city || ''
      }
      if (this.manualLocation.province) {
        this.cities = cityMap[this.manualLocation.province] || []
      }
      this.locationDialogVisible = true
    },
    onProvinceChange(province) {
      this.manualLocation.city = ''
      this.cities = cityMap[province] || []
    },
    applyManualLocation() {
      if (!this.manualLocation.province) {
        this.$message.warning('请选择省份')
        return
      }

      this.currentLocation.province = this.manualLocation.province
      this.currentLocation.city = this.manualLocation.city || ''
      this.currentLocation.district = ''
      this.currentLocation.latitude = null
      this.currentLocation.longitude = null

      this.saveToStorage()
      this.locationDialogVisible = false
      this.loadFarmingAdvice()
      this.$message.success('位置已更新')
    },
    getAdviceIcon(category) {
      const icons = {
        '作物管理': 'el-icon-s-promotion',
        '病虫害防治': 'el-icon-warning-outline',
        '施肥管理': 'el-icon-edit',
        '灌溉排水': 'el-icon-water-cup',
        '收获储存': 'el-icon-box',
        '农机管理': 'el-icon-setting'
      }
      return icons[category] || 'el-icon-document'
    },
    getCategoryType(category) {
      const types = {
        '作物管理': 'success',
        '病虫害防治': 'danger',
        '施肥管理': 'primary',
        '灌溉排水': 'info',
        '收获储存': 'warning',
        '农机管理': ''
      }
      return types[category] || 'info'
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

.solar-term-card ::v-deep .card-header i {
  color: #fff;
}

.solar-term-content {
  text-align: center;
  padding: 20px 0;
}

.solar-term-name {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 10px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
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
  max-width: 600px;
  margin: 0 auto;
}

.location-card {
  border-left: 4px solid #4CAF50;
}

.location-content {
  padding: 10px 0;
}

.advice-card {
  border-left: 4px solid #409EFF;
}

.advice-list {
  padding: 10px 0;
}

.advice-item {
  display: flex;
  padding: 20px;
  margin-bottom: 15px;
  border-radius: 8px;
  background-color: #f9f9f9;
  border-left: 4px solid #409EFF;
  transition: all 0.3s ease;
}

.advice-item:hover {
  transform: translateX(5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.advice-item-0 {
  border-left-color: #409EFF;
}

.advice-item-1 {
  border-left-color: #67C23A;
}

.advice-item-2 {
  border-left-color: #E6A23C;
}

.advice-item-3 {
  border-left-color: #F56C6C;
}

.advice-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background-color: #409EFF;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-right: 20px;
}

.advice-icon i {
  font-size: 28px;
  color: #fff;
}

.advice-content {
  flex: 1;
}

.advice-title {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.title-text {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.advice-text {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  margin-bottom: 10px;
}

.advice-meta {
  display: flex;
  gap: 8px;
}
</style>
