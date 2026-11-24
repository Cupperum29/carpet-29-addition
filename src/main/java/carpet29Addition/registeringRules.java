package carpet29Addition;

import carpet.api.settings.*;

import static carpet.api.settings.RuleCategory.*;

public class registeringRules
{
    //新建规则分类，记得去语言文件添加翻译键
    public static final String STORAGE_TECH = "Storage Tech";// 储电分类
    public static final String CALCULATOR = "calculator";// 计算器分类

    //规则设置

    //金锭效率计算器
    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET},
            appSource = "gold_amount_calculator_for_piglin"
         )
    public static boolean goldAmountCalculatorForPiglin = true; // 默认开启

    //猪灵交易效率计算器
    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET},
            appSource = "piglin_trade_efficiency_calculator"
         )
    public static boolean piglinTradeEfficiencyCalculator = true; // 默认开启

    //容器进脏报警器
    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET,CREATIVE},
            appSource = "item_alarm_for_container"
         )
    public static boolean itemAlarmForContainer = false; // 默认关闭

    //打包机数量计算器
    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET},
            appSource = "box_loader_amount_calculator"
         )
    public static boolean boxLoaderAmountCalculator = true; // 默认开启

    //漏斗计数器计算打包机数量
    @Rule(
            categories = {"29", STORAGE_TECH, CREATIVE,FEATURE}
         )
    public static boolean hopperCounterCalculateBoxLoader = false; // 默认关闭

    //铲子右键土径变成泥土
    @Rule(
            categories = {"29", SURVIVAL,FEATURE}
         )
    public static boolean shovelRightClickToDirt = false; // 默认关闭

    //右键切换珊瑚类死活
    @Rule(
            categories = {"29", CREATIVE,FEATURE}
         )
    public static boolean SwitchBetweenLiveAndDeadCorals = false; // 默认关闭

    //仙人掌扳手切换珊瑚类颜色
    @Rule(
            categories = {"29", CREATIVE,FEATURE}
         )
    public static boolean flippinCactusSwitchCoralColor = false; // 默认关闭

    //骨粉右键死珊瑚类转换为活珊瑚类
    @Rule(
            categories = {"29", SURVIVAL,FEATURE}
         )
    public static boolean boneRightClickToConvert = false; // 默认关闭
}