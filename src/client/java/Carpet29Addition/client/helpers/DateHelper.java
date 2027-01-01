package Carpet29Addition.client.helpers;

import com.nlf.calendar.Lunar;
import com.nlf.calendar.Solar;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DateHelper
{
    public static final Map<String,int[]> FESTIVAL_DATE = Map.ofEntries
            (
                    Map.entry("元旦",new int[]{1,1,3}),
                    Map.entry("春节",new int[]{lunarToSolar(1,1)[0],lunarToSolar(1,1)[1],3}),
                    Map.entry("清明",new int[]{4,5,3}),
                    Map.entry("劳动",new int[]{5,1,3}),
                    Map.entry("端午",new int[]{lunarToSolar(5,5)[0],lunarToSolar(5,5)[1],3}),
                    Map.entry("中秋",new int[]{lunarToSolar(8,15)[0],lunarToSolar(8,15)[1],3}),
                    Map.entry("国庆",new int[]{10,1,7})
            );
    //判断日期是否为节假日
    public static boolean isFestival(final LocalDate date)
    {
        for(String festival : FESTIVAL_DATE.keySet()) if(isDateInRange(date,FESTIVAL_DATE.get(festival))) return true;
        return false;
    }
    //判断日期是否在指定范围内，范围为闭区间
    public static boolean isDateInRange(final LocalDate date, LocalDate start, LocalDate end)
    {
        if(start.isAfter(end))
        {
            LocalDate tmp = start;
            start = end;
            end = tmp;
        }
        return !date.isBefore(start) && !date.isAfter(end);
    }
    public static boolean isDateInRange(final LocalDate date, final LocalDate[] range)
    {
        if(range.length == 1)
        {
            LocalDate target = range[0];
            return date.equals(target);
        }
        return isDateInRange(date,range[0],range[1]);
    }
    public static boolean isDateInRange(final LocalDate date,final int[] range)
    {
        /*
        switch(range.length)
        {
            //单日期，两个数字分别表示月份和日期
            case 2:return date.equals(LocalDate.of(YEAR,range[0],range[1]));
            //单日期+放假时长
            case 3:
            {
                LocalDate begin = LocalDate.of(YEAR,range[0],range[1]);
                LocalDate end = begin.plusDays(range[2]);
                return isDateInRange(date,begin,end);
            }
            //[起始日期,结束日期]
            case 4:
            {
                LocalDate begin = LocalDate.of(YEAR,range[0],range[1]);
                LocalDate end = LocalDate.of(YEAR,range[2],range[3]);
                return isDateInRange(date,begin,end);
            }
            default:return false;
        }
        */
        //上面更易读的版本
        if(range.length < 2 || range.length > 4) return false;
        if(range.length == 2) return date.equals(LocalDate.of(LocalDate.now().getYear(),range[0],range[1]));//单日期，两个数字分别表示月份和日期
        LocalDate begin = LocalDate.of(LocalDate.now().getYear(),range[0],range[1]);
        LocalDate end;
        if(range.length == 3)//单日期+放假时长
        {
            if(range[2] < 1) return false;
            end = begin.plusDays(range[2]-1);//这里要减一是因为放假时长是包含自己的
        }
        else end = LocalDate.of(LocalDate.now().getYear(),range[2],range[3]);//[起始日期,结束日期]
        return isDateInRange(date,begin,end);
    }
    //今年农历日月转换为今年公历日月，传统节假日用
    public static int[] lunarToSolar(int month,int day)
    {
        LocalDate today = LocalDate.now();//现在的日期
        Solar solarDate = Lunar.fromYmd(LocalDate.now().getYear(),month,day).getSolar();
        return new int[]{solarDate.getMonth(),solarDate.getDay()};
    }
    public static List<String> getFestivalSplashText(Map<String, List<String>> festivalMap, LocalDate date)
    {
        List<String> texts = new ArrayList<>();
        festivalMap.forEach((festival,text) -> {if(isDateInRange(date,FESTIVAL_DATE.get(festival))) texts.addAll(text);});
        return texts;
    }
    public static List<String> getFestivalSplashText(Map<String, List<String>> festivalMap)
    {
        List<String> texts = new ArrayList<>();
        festivalMap.forEach((festival,text) -> {if(isDateInRange(LocalDate.now(),FESTIVAL_DATE.get(festival))) texts.addAll(text);});
        return texts;
    }
}
