package Carpet29Addition.client.mixins;

import Carpet29Addition.client.helpers.DateHelper;

import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.resources.SplashManager;
import net.minecraft.util.RandomSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static Carpet29Addition.client.helpers.DateHelper.isFestival;
//? if >=1.21.11{
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
//? }else{
/*import org.spongepowered.asm.mixin.Final;
*///? }

//标题彩蛋
@Mixin(SplashManager.class)
public class SplashManagerMixin
{
    @Unique
    private static final List<String> CUSTOM_SPLASH_TEXTS = List.of
    (
            "子曰：“唯女子与小人为难养也，近之则不逊，远之则怨。",
            "犹豫就会败北！",
            "子曰：“有教无类。”",
            "好收集。。。",
            "↑↑↓↓←→←→BABA",
            "前线的将士只要全身心投入到战场中，听命行事，奋力杀敌就可以，可是后方人员要考虑的事情就很多了。",
            "敌羞吾去脱他衣",
            "卑鄙的两格高人！",
            "新闻三要素：安东·尤丁采夫、维亚切斯拉夫·巴兰尼科夫、尼基塔·布亚诺夫",
            "17张牌你能秒我？",
            "不是，哥么",
            "奇变偶不变，符号看象限",
            "让我们说中文",
            "是铁驭，这个情况对我们有利了",
            "伐伐伐伐伐木工",
            "我能讲100个宫崎英高的童年故事",
            "来局昆特牌吧",
            "赞美太阳！",
            "人不能，至少不应该",
            "我能在百度中找到Steam官网！",
            "快去请风灵月影老祖！",
            "我们的游戏蒸蒸日上！",
            "浮熔游响红",
            "母病子必病",
            "我也要死吗",
            "你指尖跃动的电光，是我此生不变的信仰，唯我超电磁炮永世长存",
            "他只是少锁了一个漏斗，就被管家活活打断了双腿",
            "2333333",
            "awsl",
            "是一辆虎式！",
            "嘴硬扎嘴，敢跑扎腿",
            "Are you winning,son?",
            "Do not player Overwatch!",
            "老实赚钱，很枯燥吧",
            "计划通！",
            "world.execute(me)",
            "声音这么小还想开军舰！",
            "That's why I 悲愤！",
            "打完这场仗我就回老家结婚",
            "我的王之力啊！！！！",
            "才不是为了你才做的拓展呢",
            "又到了白色相簿的季节",
            "错的不是我，是这个世界",
            "毕竟老夫也不是什么恶魔",
            "I am atomic！",
            "搭嘎，口头哇路",
            "师傅你是做什么工作的",
            "连我爸爸都没打过我",
            "从来没觉得玩储电开心过",
            "Nico nico ni~",
            "ko no 29 da!",
            "今天的风儿甚是喧嚣啊",
            "都是时辰的错",
            "要用魔法打败魔法",
            "不要停下来啊",
            "你劈我瓜是吧",
            "改革春风吹满地",
            "来杯好茶摇一摇",
            "张雪峰老师，我还记得你",
            "你可曾在雪山上救过一只狐狸",
            "刘亦菲的戴安娜！",
            "大狗大狗叫叫叫",
            "这得写不少彩蛋先生",
            "胆子真是肥嘟嘟！",
            "kskbl，zdjd",
            "氢氦锂铍硼，碳氮氧氟氖",
            "我能打10个！",
            "压力马斯内！",
            "哦对了",
            "这是一个滚木彩蛋",
            "脑袋尖尖的",
            "67",
            "我有150个彩蛋！",
            "114514",
            "1919810",
            "1145141919810",
            "We are Falcon",
            "我只是想写彩蛋",
            "你的战术是现代的，构思却相当古老，你究竟是什么人",
            "av170001",
            "dame dane~",
            "达拉崩吧斑得贝迪卜多比鲁翁",
            "某大佬曰：“储电是一切生产装置的附庸。”",
            "大炮做好了不在这放珍珠是什么意思啊",
            "校园写生大赛",
            "还是PVP大佬",
            "我不搬你们看什么",
            "Creeper?Awww man!",
            "为高考静音！",
            "SBI. detected！",
            "DEI detected！",
            "又不是类魂",
            "这一次，是我们人类赢了",
            "你只是馋她身子，你下贱",
            "十六——摸不着头脑",
            "台下观众欣喜若狂！",
            "大东北我的家乡",
            "东方是什么动漫",
            "寿来！寿回！",
            "快来水~快来水~",
            "是，首相！",
            "江南皮革厂倒闭了",
            "never gonna give you up~",
            "本来应该从从容容游刃有余，现在是匆匆忙忙连滚带爬",
            "辛巴巴八鲁比拉~",
            "真拿你没办法，坐好喽。那是CS职业赛场上，一记足以载入CNCS记忆的冷枪。",
            "先过中门，再谈未来",
            "别笑 你试也过不了第二关",
            "这收集有力气",
            "煤炭素有“黑金”之称，是可再生资源，收获来自煤矿石以及击杀凋灵骷髅获得13个",
            "蓝蓝路~",
            "生电还是太城市化了",
            "Ciallo～(∠・ω< )⌒★",
            "好像串了",
            "Daisuke~",
            "I'm so happy",
            "逮虾户！",
            "这真是个杯伤的故事",
            "不买力省百分百！",
            "这么强！？",
            "我的审稿！",
            "我练功发自内心！！！",
            "得得得得得得得得得得得得得得得",
            "老马啊~",
            "在山的那边海的那边有一只蓝精灵~",
            "一把十手",
            "Deep Dark Fantasy~",
            "你打音游像东方",
            "我们修复了10！个bug",
            "是故意的还是不小心的",
            "我保留了一部分大肠的味道，这样你才知道你吃的是大肠",
            "我大意了没有闪",
            "金坷垃的好处都有啥，谁说对了就给他~",
            "难道这就是你分手的借口~",
            "我个人认为意大利面就应该拌42号混凝土！",
            "加油！奥利给！",
            "关掉！关掉！一定要关掉！",
            "听见你说 外战看滔博~",
            "张万森，下雪了",
            "宫廷玉液酒，一百八一杯",
            "数风流人物，还看今朝！",
            "叮咚鸡",
            "一直烦，串不串"
    );
    @Unique
    private static final Map<String, List<String>> CUSTOM_FESTIVAL_SPLASH_TEXTS = Map.ofEntries
            (
                    Map.entry("元旦",List.of("元旦快乐！","新年新气象")),
                    Map.entry("春节",List.of("春节快乐！","恭喜发财，红包拿来")),
                    Map.entry("清明",List.of("清明节安康！","踏青，吃清明果")),
                    Map.entry("劳动",List.of("劳动节快乐！","劳动最光荣")),
                    Map.entry("端午",List.of("端午节安康！","划龙舟，吃粽子")),
                    Map.entry("中秋",List.of("中秋节快乐！","但愿人长久，千里共婵娟")),
                    Map.entry("国庆",List.of("国庆快乐！","1949年10月1日，中华人民共和国成立了！"))
            );

    //? if >= 1.21.11
    @Shadow public List<Component> splashes;
    //? else
    //@Final @Shadow public List<String> splashes;
    @Inject(method = "getSplash", at = @At("HEAD"), cancellable = true)
    private void appendCustomSplash(CallbackInfoReturnable<SplashRenderer> cir)
    {
        LocalDate now = LocalDate.now();
        if(!(isFestival(now)))return;
        cir.setReturnValue(new SplashRenderer(this.splashes.get(RandomSource.create().nextInt(this.splashes.size()))));
    }
    //? if >= 1.21.11{
    @Unique
    private static List<Component> yellowSplashes(List<String> texts)
    {
        return texts.stream().<Component>map(text -> Component.literal(text).withStyle(ChatFormatting.YELLOW)).toList();
    }
    @ModifyArg(method = "apply(Ljava/util/List;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At(value = "INVOKE", target = "Ljava/util/List;copyOf(Ljava/util/Collection;)Ljava/util/List;"), index = 0)
    private Collection<Component> appendCustomSplashes(Collection<Component> preparations)
    {
        List<Component> merged = new ArrayList<>(preparations);
        merged.addAll(yellowSplashes(CUSTOM_SPLASH_TEXTS));
        merged.addAll(yellowSplashes(DateHelper.getFestivalSplashText(CUSTOM_FESTIVAL_SPLASH_TEXTS)));
        return merged;
    }
    //? }else{
    /*@ModifyArg(method = "apply(Ljava/util/List;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At(value = "INVOKE", target = "Ljava/util/List;addAll(Ljava/util/Collection;)Z"), index = 0)
    private Collection<String> appendCustomSplashes(Collection<String> preparations)
    {
        List<String> merged = new ArrayList<>(preparations);
        merged.addAll(CUSTOM_SPLASH_TEXTS);
        merged.addAll(DateHelper.getFestivalSplashText(CUSTOM_FESTIVAL_SPLASH_TEXTS));
        return merged;
    }
    *///? }
}
