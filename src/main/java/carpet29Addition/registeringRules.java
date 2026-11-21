package carpet29Addition;

import carpet.api.settings.*;

import static carpet.api.settings.RuleCategory.*;

public class registeringRules
{
    //新建规则分类，记得去语言文件添加翻译键
    public static final String STORAGE_TECH = "Storage Tech";// 储电分类
    public static final String CALCULATOR = "calculator";// 计算器分类

    //规则设置
    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET},
            appSource = "gold_amount_calculator_for_piglin"
         )
    public static boolean goldAmountCalculatorForPiglin = true; // 金锭效率计算器,默认开启

    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET},
            appSource = "piglin_trade_efficiency_calculator"
         )
    public static boolean piglinTradeEfficiencyCalculator = true; // 猪灵交易效率计算器,默认开启

    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET,CREATIVE},
            appSource = "item_alarm_for_container"
         )
    public static boolean itemAlarmForContainer = true; // 容器进脏报警器,默认开启
    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET}
            //脚本还没写，先注释掉appSource = "box_loader_amount_calculator"
         )
    public static boolean boxLoaderAmountCalculator = true; // 打包机数量计算器,默认开启
    @Rule(
            categories = {"29", STORAGE_TECH, CREATIVE,FEATURE}
         )
    public static boolean hopperCounterCalculateBoxLoader = true; // 漏斗计数器计算打包机数量,默认开启
}
