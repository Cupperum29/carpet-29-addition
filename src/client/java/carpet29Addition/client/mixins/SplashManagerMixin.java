package carpet29Addition.client.mixins;


import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

//标题彩蛋
@Mixin(SplashManager.class)
public class SplashManagerMixin
{
    @Unique
    private static final List<Component> CUSTOM_SPLASHES = List.of
    (
            Component.literal("子曰：“唯女子与小人为难养也，近之则不逊，远之则怨。”").withStyle(ChatFormatting.YELLOW),
            Component.literal("犹豫就会败北！").withStyle(ChatFormatting.YELLOW ),
            Component.literal("子日：“有教无类。”").withStyle(ChatFormatting.YELLOW ),
            Component.literal("好收集。。。").withStyle(ChatFormatting.YELLOW),
            Component.literal("29是搬屎大王！").withStyle(ChatFormatting.YELLOW ),
            Component.literal("↑↑↓↓←→←→BABA").withStyle(ChatFormatting.YELLOW),
            Component.literal("前线的将士只要全身心投入到战场中，听命行事，奋力杀敌就可以，可是后方人员要考虑的事情就很多了。").withStyle(ChatFormatting.YELLOW ),
            Component.literal("敌羞吾去脱他衣").withStyle(ChatFormatting.YELLOW ),
            Component.literal("卑鄙的两格高人！").withStyle(ChatFormatting.YELLOW ),
            Component.literal("新闻三要素：安东·尤丁采夫、维亚切斯拉夫·巴兰尼科夫、尼基塔·布亚诺夫").withStyle(ChatFormatting.YELLOW),
            Component.literal("蚁钳是蚁钳，蟹崽是蟹崽").withStyle(ChatFormatting.YELLOW),
            Component.literal("17张牌你能秒我？").withStyle(ChatFormatting.YELLOW),
            Component.literal("不是，哥么").withStyle(ChatFormatting.YELLOW),
            Component.literal("奇变偶不变，符号看象限").withStyle(ChatFormatting.YELLOW),
            Component.literal("让我们说中文").withStyle(ChatFormatting.YELLOW),
            Component.literal("是铁驭，这个情况对我们有利了").withStyle(ChatFormatting.YELLOW),
            Component.literal("伐伐伐伐伐木工").withStyle(ChatFormatting.YELLOW),
            Component.literal("我能讲100个宫崎英高的童年故事").withStyle(ChatFormatting.YELLOW),
            Component.literal("来局昆特牌吧").withStyle(ChatFormatting.YELLOW),
            Component.literal("赞美太阳！").withStyle(ChatFormatting.YELLOW),
            Component.literal("人不能，至少不应该").withStyle(ChatFormatting.YELLOW),
            Component.literal("我能在百度中找到Steam官网！").withStyle(ChatFormatting.YELLOW),
            Component.literal("快去请风灵月影老祖！").withStyle(ChatFormatting.YELLOW),
            Component.literal("我们的游戏蒸蒸日上！").withStyle(ChatFormatting.YELLOW),
            Component.literal("浮熔游响红").withStyle(ChatFormatting.YELLOW),
            Component.literal("母病子必病").withStyle(ChatFormatting.YELLOW),
            Component.literal("我也要死吗").withStyle(ChatFormatting.YELLOW),
            Component.literal("你指尖跃动的电光，是我此生不变的信仰，唯我超电磁炮永世长存").withStyle(ChatFormatting.YELLOW),
            Component.literal("他只是少锁了一个漏斗，就被管家活活打断了双腿").withStyle(ChatFormatting.YELLOW),
            Component.literal("2333333").withStyle(ChatFormatting.YELLOW),
            Component.literal("awsl").withStyle(ChatFormatting.YELLOW),
            Component.literal("tmd，是一辆虎式！").withStyle(ChatFormatting.YELLOW),
            Component.literal("嘴硬扎嘴，敢跑扎腿").withStyle(ChatFormatting.YELLOW),
            Component.literal("Are you winning,son?").withStyle(ChatFormatting.YELLOW),
            Component.literal("Do not player Overwatch!").withStyle(ChatFormatting.YELLOW),
            Component.literal("老实赚钱，很枯燥吧").withStyle(ChatFormatting.YELLOW),
            Component.literal("计划通！").withStyle(ChatFormatting.YELLOW),
            Component.literal("吔屎啦，梁非凡!").withStyle(ChatFormatting.YELLOW),
            Component.literal("识时务者为俊杰").withStyle(ChatFormatting.YELLOW),
            Component.literal("声音这么小还想开军舰！").withStyle(ChatFormatting.YELLOW),
            Component.literal("That's why I 悲愤！").withStyle(ChatFormatting.YELLOW),
            Component.literal("搞比利").withStyle(ChatFormatting.YELLOW),
            Component.literal("打完这场仗我就回老家结婚").withStyle(ChatFormatting.YELLOW),
            Component.literal("我的王之力啊！！！！").withStyle(ChatFormatting.YELLOW),
            Component.literal("男人是变态有什么不对……").withStyle(ChatFormatting.YELLOW),
            Component.literal("才不是为了你才做的拓展呢").withStyle(ChatFormatting.YELLOW),
            Component.literal("又到了白色相簿的季节").withStyle(ChatFormatting.YELLOW),
            Component.literal("错的不是我，是这个世界").withStyle(ChatFormatting.YELLOW),
            Component.literal("毕竟老夫也不是什么恶魔").withStyle(ChatFormatting.YELLOW),
            Component.literal("I am atomic！").withStyle(ChatFormatting.YELLOW),
            Component.literal("搭嘎，口头哇路").withStyle(ChatFormatting.YELLOW),
            Component.literal("师傅你是做什么工作的").withStyle(ChatFormatting.YELLOW),
            Component.literal("连我爸爸都没打过我").withStyle(ChatFormatting.YELLOW),
            Component.literal("从来没觉得玩储电开心过").withStyle(ChatFormatting.YELLOW),
            Component.literal("在虚构的故事中寻找真实感的人脑子一定有问题").withStyle(ChatFormatting.YELLOW),
            Component.literal("Nico nico ni~").withStyle(ChatFormatting.YELLOW),
            Component.literal("ko no 29 da!").withStyle(ChatFormatting.YELLOW),
            Component.literal("今天的风儿甚是喧嚣啊").withStyle(ChatFormatting.YELLOW),
            Component.literal("都是时辰的错").withStyle(ChatFormatting.YELLOW),
            Component.literal("要用魔法打败魔法").withStyle(ChatFormatting.YELLOW),
            Component.literal("不要停下来啊").withStyle(ChatFormatting.YELLOW),
            Component.literal("你劈我瓜是吧").withStyle(ChatFormatting.YELLOW),
            Component.literal("改革春风吹满地").withStyle(ChatFormatting.YELLOW),
            Component.literal("来杯好茶摇一摇").withStyle(ChatFormatting.YELLOW),
            Component.literal("张雪峰老师，我还记得你").withStyle(ChatFormatting.YELLOW),
            Component.literal("你可曾在雪山上救过一只狐狸").withStyle(ChatFormatting.YELLOW),
            Component.literal("刘亦菲的戴安娜！").withStyle(ChatFormatting.YELLOW),
            Component.literal("大狗大狗叫叫叫").withStyle(ChatFormatting.YELLOW),
            Component.literal("这得写不少彩蛋先生").withStyle(ChatFormatting.YELLOW),
            Component.literal("胆子真是肥嘟嘟！").withStyle(ChatFormatting.YELLOW),
            Component.literal("kskbl，zdjd").withStyle(ChatFormatting.YELLOW),
            Component.literal("氢氦锂铍硼，碳氮氧氟氖").withStyle(ChatFormatting.YELLOW),
            Component.literal("我能打10个！").withStyle(ChatFormatting.YELLOW),
            Component.literal("压力马斯内！").withStyle(ChatFormatting.YELLOW),
            Component.literal("哦对了").withStyle(ChatFormatting.YELLOW),
            Component.literal("这是一个滚木彩蛋").withStyle(ChatFormatting.YELLOW),
            Component.literal("脑袋尖尖的").withStyle(ChatFormatting.YELLOW),
            Component.literal("67").withStyle(ChatFormatting.YELLOW),
            Component.literal("我有150个彩蛋！").withStyle(ChatFormatting.YELLOW),
            Component.literal("114514").withStyle(ChatFormatting.YELLOW),
            Component.literal("1919810").withStyle(ChatFormatting.YELLOW),
            Component.literal("1145141919810").withStyle(ChatFormatting.YELLOW),
            Component.literal("We are Falcon").withStyle(ChatFormatting.YELLOW),
            Component.literal("我只是想写彩蛋").withStyle(ChatFormatting.YELLOW),
            Component.literal("你的战术是现代的，构思却相当古老，你究竟是什么人").withStyle(ChatFormatting.YELLOW),
            Component.literal("av170001").withStyle(ChatFormatting.YELLOW),
            Component.literal("dame dane~").withStyle(ChatFormatting.YELLOW),
            Component.literal("达拉崩吧斑得贝迪卜多比鲁翁").withStyle(ChatFormatting.YELLOW),
            Component.literal("某大佬曰：“储电是一切生产装置的附庸。”").withStyle(ChatFormatting.YELLOW),
            Component.literal("大炮做好了不在这放珍珠是什么意思啊").withStyle(ChatFormatting.YELLOW),
            Component.literal("Oh shit，here we go again").withStyle(ChatFormatting.YELLOW),
            Component.literal("校园写生大赛").withStyle(ChatFormatting.YELLOW),
            Component.literal("还是PVP大佬").withStyle(ChatFormatting.YELLOW),
            Component.literal("我不搬你们看什么").withStyle(ChatFormatting.YELLOW),
            Component.literal("Creeper?Awww man!").withStyle(ChatFormatting.YELLOW),
            Component.literal("为高考静音！").withStyle(ChatFormatting.YELLOW),
            Component.literal("SBI detected！").withStyle(ChatFormatting.YELLOW),
            Component.literal("DEI detected！").withStyle(ChatFormatting.YELLOW),
            Component.literal("又不是类魂").withStyle(ChatFormatting.YELLOW),
            Component.literal("这一次，是我们人类赢了").withStyle(ChatFormatting.YELLOW),
            Component.literal("你只是馋她身子，你下贱").withStyle(ChatFormatting.YELLOW),
            Component.literal("十六——摸不着头脑").withStyle(ChatFormatting.YELLOW),
            Component.literal("台下观众欣喜若狂！").withStyle(ChatFormatting.YELLOW),
            Component.literal("大东北我的家乡").withStyle(ChatFormatting.YELLOW),
            Component.literal("东方是什么动漫").withStyle(ChatFormatting.YELLOW),
            Component.literal("寿来！寿回！").withStyle(ChatFormatting.YELLOW),
            Component.literal("快来水~快来水~").withStyle(ChatFormatting.YELLOW),
            Component.literal("是，首相！").withStyle(ChatFormatting.YELLOW),
            Component.literal("江南皮革厂倒闭了").withStyle(ChatFormatting.YELLOW),
            Component.literal("是，首相！").withStyle(ChatFormatting.YELLOW),
            Component.literal("never gonna give you up~").withStyle(ChatFormatting.YELLOW),
            Component.literal("本来应该从从容容游刃有余，现在是匆匆忙忙连滚带爬").withStyle(ChatFormatting.YELLOW),
            Component.literal("辛巴巴八鲁比拉~").withStyle(ChatFormatting.YELLOW),
            Component.literal("再装逼我让你飞起来").withStyle(ChatFormatting.YELLOW),
            Component.literal("真拿你没办法，坐好喽。那是CS职业赛场上，一记足以载入CNCS记忆的冷枪。").withStyle(ChatFormatting.YELLOW),
            Component.literal("先过中门，再谈未来").withStyle(ChatFormatting.YELLOW),
            Component.literal("350234").withStyle(ChatFormatting.YELLOW),
            Component.literal("别笑 你试也过不了第二关").withStyle(ChatFormatting.YELLOW),
            Component.literal("这收集有力气").withStyle(ChatFormatting.YELLOW),
            Component.literal("煤炭素有黑金”之称，是可再生资源，收获来自煤矿石以及击杀凋灵骷髅获得13个").withStyle(ChatFormatting.YELLOW),
            Component.literal("fbfqgfm").withStyle(ChatFormatting.YELLOW),
            Component.literal("蓝蓝路~").withStyle(ChatFormatting.YELLOW),
            Component.literal("生电还是太城市化了").withStyle(ChatFormatting.YELLOW),
            Component.literal("我从未见过有如此厚颜无耻之人！").withStyle(ChatFormatting.YELLOW),
            Component.literal("Ciallo～(∠・ω< )⌒★").withStyle(ChatFormatting.YELLOW),
            Component.literal("好像串了").withStyle(ChatFormatting.YELLOW),
            Component.literal("Daisuke~").withStyle(ChatFormatting.YELLOW),
            Component.literal("I'm so happy").withStyle(ChatFormatting.YELLOW),
            Component.literal("逮虾户！").withStyle(ChatFormatting.YELLOW),
            Component.literal("这真是个杯伤的故事").withStyle(ChatFormatting.YELLOW),
            Component.literal("不买力省百分百！").withStyle(ChatFormatting.YELLOW),
            Component.literal("这么强！？").withStyle(ChatFormatting.YELLOW),
            Component.literal("我的审稿！").withStyle(ChatFormatting.YELLOW),
            Component.literal("先生来买朵花吧~").withStyle(ChatFormatting.YELLOW),
            Component.literal("我练功发自内心！！！").withStyle(ChatFormatting.YELLOW),
            Component.literal("得得得得得得得得得得得得得得得得得得得得得得得得得").withStyle(ChatFormatting.YELLOW),
            Component.literal("老马啊~").withStyle(ChatFormatting.YELLOW),
            Component.literal("在山的那边海的那边有一只蓝精灵~").withStyle(ChatFormatting.YELLOW),
            Component.literal("一把十手").withStyle(ChatFormatting.YELLOW),
            Component.literal("Deep Dark Fantasy~").withStyle(ChatFormatting.YELLOW),
            Component.literal("你打音游像东方").withStyle(ChatFormatting.YELLOW),
            Component.literal("我们修复了10！个bug").withStyle(ChatFormatting.YELLOW),
            Component.literal("是故意的还是不小心的").withStyle(ChatFormatting.YELLOW),
            Component.literal("我保留了一部分大肠的味道，这样你才知道你吃的是大肠").withStyle(ChatFormatting.YELLOW),
            Component.literal("我大意了没有闪").withStyle(ChatFormatting.YELLOW),
            Component.literal("金坷垃的好处都有啥，谁说对了就给他~").withStyle(ChatFormatting.YELLOW),
            Component.literal("难道这就是你分手的借口~").withStyle(ChatFormatting.YELLOW),
            Component.literal("我个人认为意大利面就应该拌42号混凝土！").withStyle(ChatFormatting.YELLOW),
            Component.literal("加油！奥利给！").withStyle(ChatFormatting.YELLOW),
            Component.literal("关掉！关掉！一定要关掉！").withStyle(ChatFormatting.YELLOW)
    );

    @Inject(
            method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Ljava/util/List;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void appendCustomSplashes(CallbackInfoReturnable<List<Component>> cir)
    {
        List<Component> original = cir.getReturnValue();
        if (original == null) {return;}
        List<Component> merged = new ArrayList<>(original);
        merged.addAll(CUSTOM_SPLASHES);
        cir.setReturnValue(merged);
    }
}
