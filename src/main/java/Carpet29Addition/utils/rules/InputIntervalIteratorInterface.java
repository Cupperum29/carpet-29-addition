package Carpet29Addition.utils.rules;

import net.minecraft.commands.CommandSourceStack;

public interface InputIntervalIteratorInterface
{
    void carpet_29_addition$startIntervalLoop(int n, int m, int p, int t, CommandSourceStack starter, String fakePlayerName);
    void carpet_29_addition$stopIterator(CommandSourceStack viewer, boolean notify);
    double broadcast_29_addition$progress(CommandSourceStack viewer, boolean broadcast);
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    boolean carpet_29_addition$isIterating();//是否正在遍历
    double carpet_29_addition$getProgress();//只查询进度不播报，供列表汇总使用，范围[0,1]
}