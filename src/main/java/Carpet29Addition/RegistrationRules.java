package Carpet29Addition;

import Carpet29Addition.validators.NCUpdateDetectorBroadcastRadiusValidator;

import carpet.api.settings.*;

import static carpet.api.settings.RuleCategory.*;

public class RegistrationRules
{
    //新建规则分类，记得去语言文件添加翻译键
    //翻译键格式："carpet.category.分类名"，分类名即下面等于号后面的字符串，没有不会报错但是没法翻译
    public static final String STORAGE_TECH = "Storage Tech";// 储电分类
    public static final String CALCULATOR = "Calculator";// 计算器分类

    //规则设置，记得为每个规则添加.name、.desc、.extra.x（可选）翻译键
    //没有name和desc会报错no language key provided！！
    //extra. 后面的数字区别行，虽然支持换行符\n，但是这样看着清爽些（不过我还是用了换行符）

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
            categories = {"29", STORAGE_TECH, CALCULATOR, SCARPET, CREATIVE, EXPERIMENTAL},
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
            categories = {"29", STORAGE_TECH, CREATIVE, FEATURE}
         )
    public static boolean hopperCounterCalculateBoxLoader = false; // 默认关闭

    //铲子右键土径变成泥土
    @Rule(
            categories = {"29", SURVIVAL, FEATURE}
         )
    public static boolean shovelRightClickToDirt = false; // 默认关闭

    //右键切换珊瑚类死活
    @Rule(
            categories = {"29", CREATIVE, FEATURE}
         )
    public static boolean switchBetweenLiveAndDeadCorals = false; // 默认关闭

    //右键切换珊瑚类死活报警器
    @Rule(
            categories = {"29", CREATIVE, FEATURE}
         )
    public static boolean switchBetweenLiveAndDeadCoralsAlarm = false; // 默认关闭

    //NC更新检测器
    @Rule(
            categories = {"29", CREATIVE, FEATURE, EXPERIMENTAL}
         )
    public static boolean NCUpdateDetector = false; // 默认关闭

    //NC更新检测器播报半径
    @Rule(
            categories = {"29", CREATIVE, FEATURE, EXPERIMENTAL},
            validators = {NCUpdateDetectorBroadcastRadiusValidator.class}
         )
    public static int NCUpdateDetectorBroadcastRadius = 64; // 默认半径64,为1表示不启用

    //输入间隔遍历器
    @Rule(
            categories = {"29", CREATIVE, FEATURE, STORAGE_TECH}
         )
    public static boolean inputIntervalIterator = false; // 默认关闭

    //雪傀儡免疫融化
    @Rule(
            categories = {"29", FEATURE}
         )
    public static boolean snowGolemImmuneMelting = false; // 默认关闭

    //容器容量计算器
    @Rule(
            categories = {"29", STORAGE_TECH, CALCULATOR}
         )
    public static boolean containerCapacityCalculator = true; // 默认开启

    //TNT不会被其他TNT引燃
    @Rule(
            categories = {"29", FEATURE}
         )
    public static boolean tntImmuneToOtherTntIgnition = false; // 默认关闭

    //幻翼忽略玩家
    @Rule(
            categories = {"29", FEATURE}
         )
    public static boolean phantomIgnorePlayer = false; // 默认关闭

    //漏斗计数器统计潜影盒类型
    @Rule(
            categories = {"29", FEATURE, STORAGE_TECH}
         )
    public static boolean hopperCounterParseBoxType = false; // 默认关闭

    //安全的TNT硫方怪
    //? if >=26.2{
    @Rule(
            categories = {"29", FEATURE}
         )
    public static boolean safeTntSulfurCube = false; // 默认关闭
    //?}
    //诸葛连弩
    @Rule(
            categories = {"29", FEATURE}
         )
    public static boolean ZhugeCrossbow = false; // 默认关闭

    //宝库无冷却
    @Rule(
            categories = {"29", FEATURE}
         )
    public static boolean vaultNoCooldown = false; // 默认关闭

    //开启宝库不消耗钥匙
    @Rule(
            categories = {"29", FEATURE}
         )
    public static boolean noTrialKeyConsumption = false; // 默认关闭

    //无害的掠夺者
    @Rule(
            categories = {"29", FEATURE}
         )
    public static boolean harmlessPillagers = false; // 默认关闭

    //假人默认游戏模式
    @Rule(
            categories = {"29", FEATURE},
            options ={"false","survival","creative","adventure","spectator"}
            //默认严格模式，strict = false时才是建议项
         )
    public static String botGameMode = "false"; // 默认关闭

    //大宗物品计数器
    @Rule(
            categories = {"29", STORAGE_TECH}
         )
    public static boolean bulkItemCounter = true; // 默认开启

    //漏斗速测速器
    @Rule(
            categories = {"29", STORAGE_TECH}
         )
    public static boolean hopperSpeedSpeedometer = true; // 默认开启

    //斧头告示牌去蜡
    @Rule(
            categories = {"29", FEATURE}
         )
    public static boolean axeRemoveWaxFromSign = false; // 默认关闭

    //斧头告示牌去蜡消耗耐久
    @Rule(
            categories = {"29", FEATURE}
         )
    public static boolean axeRemoveWaxFromSignConsumesDurability = false; // 默认关闭
}