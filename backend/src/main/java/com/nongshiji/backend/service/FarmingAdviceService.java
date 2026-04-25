package com.nongshiji.backend.service;

import com.nongshiji.backend.entity.FarmingAdvice;
import com.nongshiji.backend.entity.SolarTerm;
import com.nongshiji.backend.entity.User;
import com.nongshiji.backend.repository.FarmingAdviceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class FarmingAdviceService {

    @Autowired
    private FarmingAdviceRepository farmingAdviceRepository;

    @Autowired
    private SolarTermService solarTermService;

    @Autowired
    private LocationService locationService;

    @PostConstruct
    public void initFarmingAdvice() {
        if (farmingAdviceRepository.count() == 0) {
            initializeDefaultAdvice();
        }
    }

    private void initializeDefaultAdvice() {
        Object[][] defaultAdvices = {
                {"立春", "黑龙江省", "哈尔滨市", "冬小麦返青管理", "黑龙江地区立春后气温开始回升，冬小麦开始返青。要及时耙地保墒，追施返青肥。注意预防倒春寒对冬小麦的冻害。", "作物管理"},
                {"立春", "吉林省", "长春市", "备耕准备", "吉林地区要做好春耕准备工作，检修农机具，选好种子。冬小麦返青管理，注意倒春寒。", "作物管理"},
                {"立春", "辽宁省", "沈阳市", "春播准备", "辽宁地区开始春播准备，检修农具，准备种子和肥料。注意防寒防冻。", "作物管理"},
                {"立春", "河北省", "石家庄市", "冬小麦管理", "河北地区冬小麦开始返青，要及时追肥浇水。注意预防倒春寒。", "作物管理"},
                {"立春", "山东省", "济南市", "春季田间管理", "山东地区冬小麦返青，要及时追肥浇水。果树开始萌动，做好修剪和病虫害防治。", "作物管理"},
                {"立春", "河南省", "郑州市", "春播准备", "河南地区开始春播准备，检修农机具。冬小麦返青管理。", "作物管理"},
                {"立春", "江苏省", "南京市", "早春作物管理", "江苏地区油菜、小麦田间管理，清沟排水，适时追肥。", "作物管理"},
                {"立春", "浙江省", "杭州市", "春耕开始", "浙江地区开始春耕，早稻育秧准备。茶园春季管理。", "作物管理"},
                {"立春", "安徽省", "合肥市", "春季田间管理", "安徽地区小麦、油菜田间管理，防治病虫害。", "作物管理"},
                {"立春", "福建省", "福州市", "春播开始", "福建地区春播开始，早稻育秧。果树春季管理。", "作物管理"},
                {"立春", "江西省", "南昌市", "春耕准备", "江西地区春耕准备，早稻育秧。油菜田间管理。", "作物管理"},
                {"立春", "湖北省", "武汉市", "春季田间管理", "湖北地区小麦、油菜田间管理。早稻育秧准备。", "作物管理"},
                {"立春", "湖南省", "长沙市", "春播开始", "湖南地区春播开始，早稻育秧。茶园春季管理。", "作物管理"},
                {"立春", "广东省", "广州市", "春耕大忙", "广东地区春耕大忙，早稻播种育秧。蔬菜种植。", "作物管理"},
                {"立春", "广西壮族自治区", "南宁市", "春播开始", "广西地区春播开始，早稻育秧。甘蔗田间管理。", "作物管理"},
                {"立春", "四川省", "成都市", "春季田间管理", "四川地区小麦、油菜田间管理。果树修剪。", "作物管理"},
                {"立春", "贵州省", "贵阳市", "春耕准备", "贵州地区春耕准备，检修农机具。小麦、油菜田间管理。", "作物管理"},
                {"立春", "云南省", "昆明市", "春播开始", "云南地区春播开始，烤烟育苗。果树春季管理。", "作物管理"},
                {"立春", "陕西省", "西安市", "冬小麦返青", "陕西地区冬小麦返青，及时追肥浇水。注意倒春寒。", "作物管理"},
                {"立春", "甘肃省", "兰州市", "春播准备", "甘肃地区春播准备，检修农机具。冬小麦管理。", "作物管理"},
                {"立春", "青海省", "西宁市", "备耕工作", "青海地区备耕工作，检修农机具，准备种子。", "作物管理"},
                {"立春", "宁夏回族自治区", "银川市", "春播准备", "宁夏地区春播准备，检修农机具。冬小麦管理。", "作物管理"},
                {"立春", "新疆维吾尔自治区", "乌鲁木齐市", "备耕工作", "新疆地区备耕工作，检修农机具，准备种子和地膜。", "作物管理"},
                {"立春", "内蒙古自治区", "呼和浩特市", "备耕工作", "内蒙古地区备耕工作，检修农机具，准备种子。", "作物管理"},
                {"立春", "西藏自治区", "拉萨市", "备耕工作", "西藏地区备耕工作，检修农机具。", "作物管理"},
                {"立春", "北京市", "北京市", "春季田间管理", "北京地区冬小麦返青管理，注意倒春寒。设施蔬菜管理。", "作物管理"},
                {"立春", "天津市", "天津市", "春季田间管理", "天津地区冬小麦返青管理。设施蔬菜管理。", "作物管理"},
                {"立春", "上海市", "上海市", "早春作物管理", "上海地区油菜、小麦田间管理。设施蔬菜管理。", "作物管理"},
                {"立春", "重庆市", "重庆市", "春季田间管理", "重庆地区小麦、油菜田间管理。果树修剪。", "作物管理"},
                {"立春", "海南省", "海口市", "春耕大忙", "海南地区春耕大忙，早稻播种。热带作物管理。", "作物管理"},

                {"立春", null, null, "春季管理开始", "立春是春季的开始，要做好春播准备工作。北方地区要做好冬小麦的返青管理，南方地区开始准备春播作物。注意倒春寒对作物的影响。", "作物管理"},

                {"雨水", "黑龙江省", "哈尔滨市", "耙地保墒", "黑龙江地区雨水节气气温回升，降水增多。要及时耙地保墒，为春播做好准备。", "作物管理"},
                {"雨水", "吉林省", "长春市", "清沟排水", "吉林地区降水增多，要做好清沟排水，防止渍害。", "作物管理"},
                {"雨水", "辽宁省", "沈阳市", "春耕准备", "辽宁地区春耕准备，检修农机具，准备种子。", "作物管理"},
                {"雨水", "河北省", "石家庄市", "小麦追肥", "河北地区小麦进入返青期，适时追肥。", "作物管理"},
                {"雨水", "山东省", "济南市", "清沟排水", "山东地区降水增多，做好清沟排水。油菜、小麦追肥。", "作物管理"},
                {"雨水", "河南省", "郑州市", "春播准备", "河南地区春播准备，检修农机具。", "作物管理"},
                {"雨水", "江苏省", "南京市", "清沟排水", "江苏地区降水增多，做好清沟排水。油菜、小麦追肥。", "作物管理"},
                {"雨水", "浙江省", "杭州市", "早稻育秧", "浙江地区早稻育秧开始，注意保温。", "作物管理"},
                {"雨水", "安徽省", "合肥市", "清沟排水", "安徽地区降水增多，做好清沟排水。", "作物管理"},
                {"雨水", "福建省", "福州市", "早稻育秧", "福建地区早稻育秧。", "作物管理"},
                {"雨水", "江西省", "南昌市", "早稻育秧", "江西地区早稻育秧开始。", "作物管理"},
                {"雨水", "湖北省", "武汉市", "清沟排水", "湖北地区降水增多，做好清沟排水。", "作物管理"},
                {"雨水", "湖南省", "长沙市", "早稻育秧", "湖南地区早稻育秧开始。", "作物管理"},
                {"雨水", "广东省", "广州市", "早稻播种", "广东地区早稻播种育秧。", "作物管理"},
                {"雨水", "广西壮族自治区", "南宁市", "早稻播种", "广西地区早稻播种。", "作物管理"},
                {"雨水", "四川省", "成都市", "小麦管理", "四川地区小麦拔节期管理。", "作物管理"},
                {"雨水", "贵州省", "贵阳市", "清沟排水", "贵州地区降水增多，做好清沟排水。", "作物管理"},
                {"雨水", "云南省", "昆明市", "烤烟育苗", "云南地区烤烟育苗。", "作物管理"},
                {"雨水", "陕西省", "西安市", "小麦追肥", "陕西地区小麦返青追肥。", "作物管理"},
                {"雨水", "甘肃省", "兰州市", "春播准备", "甘肃地区春播准备。", "作物管理"},
                {"雨水", "北京市", "北京市", "设施蔬菜管理", "北京地区设施蔬菜管理，注意保温。", "作物管理"},
                {"雨水", "上海市", "上海市", "清沟排水", "上海地区降水增多，做好清沟排水。", "作物管理"},

                {"雨水", null, null, "降水增多", "雨水节气气温回升、降水增多，是春耕春种的好时机。要做好清沟排水，防止渍害。油菜、小麦要适时追肥。", "作物管理"}
        };

        for (Object[] advice : defaultAdvices) {
            FarmingAdvice fa = new FarmingAdvice();
            fa.setSolarTerm((String) advice[0]);
            fa.setProvince((String) advice[1]);
            fa.setCity((String) advice[2]);
            fa.setTitle((String) advice[3]);
            fa.setContent((String) advice[4]);
            fa.setCategory((String) advice[5]);
            farmingAdviceRepository.save(fa);
        }
    }

    public List<FarmingAdvice> getAdviceByLocationAndSolarTerm(String province, String city, String solarTerm) {
        List<FarmingAdvice> advice = farmingAdviceRepository.findBySolarTermAndProvinceAndCity(solarTerm, province, city);
        if (advice.isEmpty()) {
            advice = farmingAdviceRepository.findBySolarTermAndProvinceAndCity(solarTerm, province, null);
        }
        if (advice.isEmpty()) {
            advice = farmingAdviceRepository.findBySolarTermOrderByCreatedAtDesc(solarTerm);
        }
        return advice;
    }

    public List<FarmingAdvice> getCurrentAdviceByLocation(Double latitude, Double longitude) {
        SolarTerm currentTerm = solarTermService.getCurrentSolarTerm();
        if (currentTerm == null) {
            return new ArrayList<>();
        }

        Map<String, String> address = locationService.convertToAddress(latitude, longitude);
        String province = address.get("province");
        String city = address.get("city");

        return getAdviceByLocationAndSolarTerm(province, city, currentTerm.getName());
    }

    public List<FarmingAdvice> getCurrentAdviceByUser(User user) {
        if (user == null || user.getProvince() == null) {
            SolarTerm currentTerm = solarTermService.getCurrentSolarTerm();
            if (currentTerm != null) {
                return farmingAdviceRepository.findBySolarTermOrderByCreatedAtDesc(currentTerm.getName());
            }
            return new ArrayList<>();
        }

        SolarTerm currentTerm = solarTermService.getCurrentSolarTerm();
        if (currentTerm == null) {
            return new ArrayList<>();
        }

        return getAdviceByLocationAndSolarTerm(user.getProvince(), user.getCity(), currentTerm.getName());
    }
}
