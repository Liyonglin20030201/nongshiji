package com.nongshiji.backend.service;

import com.nongshiji.backend.entity.SolarTerm;
import com.nongshiji.backend.repository.SolarTermRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.time.LocalDate;
import java.time.Month;
import java.util.Arrays;
import java.util.List;

@Service
public class SolarTermService {

    @Autowired
    private SolarTermRepository solarTermRepository;

    private static final List<String> SOLAR_TERMS = Arrays.asList(
            "立春", "雨水", "惊蛰", "春分", "清明", "谷雨",
            "立夏", "小满", "芒种", "夏至", "小暑", "大暑",
            "立秋", "处暑", "白露", "秋分", "寒露", "霜降",
            "立冬", "小雪", "大雪", "冬至", "小寒", "大寒"
    );

    private static final String[] TERM_DESCRIPTIONS = {
            "东风解冻，蛰虫始振，鱼陟负冰",
            "獭祭鱼，鸿雁来，草木萌动",
            "桃始华，仓庚鸣，鹰化为鸠",
            "玄鸟至，雷乃发声，始电",
            "桐始华，田鼠化为鴽，虹始见",
            "萍始生，鸣鸠拂其羽，戴胜降于桑",
            "蝼蝈鸣，蚯蚓出，王瓜生",
            "苦菜秀，靡草死，麦秋至",
            "螳螂生，鵙始鸣，反舌无声",
            "鹿角解，蝉始鸣，半夏生",
            "温风至，蟋蟀居辟，鹰始鸷",
            "腐草为萤，土润溽暑，大雨时行",
            "凉风至，白露降，寒蝉鸣",
            "鹰乃祭鸟，天地始肃，禾乃登",
            "鸿雁来，玄鸟归，群鸟养羞",
            "雷始收声，蛰虫坯户，水始涸",
            "鸿雁来宾，雀入大水为蛤，菊有黄华",
            "豺乃祭兽，草木黄落，蛰虫咸俯",
            "水始冰，地始冻，雉入大水为蜃",
            "虹藏不见，天气上腾，闭塞而成冬",
            "鹖鴠不鸣，虎始交，荔挺出",
            "蚯蚓结，麋角解，水泉动",
            "雁北乡，鹊始巢，雉始雊",
            "鸡始乳，鸷鸟厉疾，水泽腹坚"
    };

    @PostConstruct
    public void initSolarTerms() {
        int currentYear = LocalDate.now().getYear();
        if (solarTermRepository.findByYearOrderBySequence(currentYear).isEmpty()) {
            initializeSolarTermsForYear(currentYear);
        }
        if (solarTermRepository.findByYearOrderBySequence(currentYear + 1).isEmpty()) {
            initializeSolarTermsForYear(currentYear + 1);
        }
    }

    private void initializeSolarTermsForYear(int year) {
        LocalDate[] termDates = getSolarTermDatesForYear(year);
        for (int i = 0; i < 24; i++) {
            SolarTerm term = new SolarTerm();
            term.setName(SOLAR_TERMS.get(i));
            term.setYear(year);
            term.setDate(termDates[i]);
            term.setSequence(i + 1);
            term.setDescription(TERM_DESCRIPTIONS[i]);
            solarTermRepository.save(term);
        }
    }

    private LocalDate[] getSolarTermDatesForYear(int year) {
        int[] monthDays = {
                5, 19,
                4, 19,
                5, 20,
                5, 20,
                5, 21,
                5, 21,
                7, 23,
                7, 23,
                8, 23,
                8, 23,
                7, 22,
                7, 21
        };

        int yearOffset = (year - 2024) % 4;
        if (yearOffset < 0) yearOffset += 4;

        LocalDate[] dates = new LocalDate[24];
        int month = 1;
        for (int i = 0; i < 24; i += 2) {
            int day1 = monthDays[i];
            int day2 = monthDays[i + 1];

            if (isLeapYear(year)) {
                if (month >= 3) {
                    day1 += 1;
                    day2 += 1;
                }
            }

            day1 = adjustDay(year, month, day1);
            day2 = adjustDay(year, month, day2);

            dates[i] = LocalDate.of(year, month, day1);
            dates[i + 1] = LocalDate.of(year, month, day2);
            month++;
        }

        return dates;
    }

    private int adjustDay(int year, int month, int baseDay) {
        int yearOffset = (year - 2024);
        int adjustment = (yearOffset / 4) - (yearOffset / 100) + (yearOffset / 400);
        int result = baseDay + (yearOffset % 4);
        return Math.max(1, Math.min(31, result));
    }

    private boolean isLeapYear(int year) {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
    }

    public SolarTerm getCurrentSolarTerm() {
        LocalDate today = LocalDate.now();
        List<SolarTerm> terms = solarTermRepository.findByYearAndDateBeforeOrEqualOrderByDateDesc(today.getYear(), today);
        if (!terms.isEmpty()) {
            return terms.get(0);
        }
        List<SolarTerm> allTerms = solarTermRepository.findByYearOrderBySequence(today.getYear());
        if (!allTerms.isEmpty()) {
            return allTerms.get(allTerms.size() - 1);
        }
        return null;
    }

    public List<SolarTerm> getAllSolarTerms(int year) {
        return solarTermRepository.findByYearOrderBySequence(year);
    }

    public List<String> getSolarTermNames() {
        return SOLAR_TERMS;
    }
}
