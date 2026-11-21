package carpet29Addition;

import carpet.api.settings.*;

import static carpet.api.settings.RuleCategory.*;

public class registeringRules
{
    public static final String STORAGE = "storage";// 储电分类
    public static final String CALCULATOR = "calculator";// 计算器分类

    @Rule(
            categories = {"29", STORAGE, CALCULATOR, SCARPET}
            //,appSource = "gold_amount_calculator_for_piglin"    // 这段先注释掉，因为还没写脚本，写完记得去Carpet29AdditionServer.java中注册
         )
    public static boolean goldAmountCalculatorForPiglin = true; // 猪林数量计算器,默认开启

    @Rule(
            categories = {"29", STORAGE, CALCULATOR, SCARPET},
            appSource = "piglin_trade_efficiency_calculator"
         )
    public static boolean piglinTradeEfficiencyCalculator = true; // 猪林交易效率计算器,默认开启

    @Rule(
            categories = {"29", STORAGE, CALCULATOR, SCARPET,CREATIVE},
            appSource = "item_alarm_for_container"
         )
    public static boolean itemAlarmForContainer = true; // 容器进脏报警,默认开启
}
