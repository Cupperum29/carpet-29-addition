package Carpet29Addition.recipes;

import Carpet29Addition.RegistrationRules;

public final class RecipeGate
{
    //工具类不需要被 new，把构造器设为 private 防止误用
    private RecipeGate() {}

    //返回 true = 规则开着（或 gate 没有对应规则），配方可以正常匹配；
    //返回 false = 规则关着，配方失效，合成格不认这个配方
    public static boolean isOpen(String gate)
    {
        //noinspection SwitchStatementWithTooFewBranches
        return switch (gate)
        {
            case "iceBreakdown" -> RegistrationRules.iceBreakdown;
            //? if>=1.21.4{
            case "usefulResinClump" -> RegistrationRules.usefulResinClump;
            //? }
            //? if>=26.4{
            /*case "iciclesCraftIntoIce" -> RegistrationRules.iciclesCraftIntoIce;
            case "iciclesCraftIntoIceCrystal" -> RegistrationRules.iciclesCraftIntoIceCrystal;
            *///? }
            default -> true;
        };
    }
}
/*
        //无序配方
        //? if>=1.21.4
        //if ("usefulResinClump".equals(gate))return RegistrationRules.usefulResinClump;
        //if ("iceBreakdown".equals(gate))return RegistrationRules.iceBreakdown;
        //有序配方
        ////? if >=26.4{
        /*if ("iciclesCraftIntoIce".equals(gate))return RegistrationRules.iciclesCraftIntoIce;
        if ("iciclesCraftIntoIceCrystal".equals(gate))return RegistrationRules.iciclesCraftIntoIceCrystal;
        */
////?}
//空串或者没登记过的名字：不受控，永远放行（和原来 gateOpen 的兜底行为一致）
//return true;