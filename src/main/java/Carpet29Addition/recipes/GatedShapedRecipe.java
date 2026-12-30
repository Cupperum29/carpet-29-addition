package Carpet29Addition.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
//? if <1.21.2{
/*import net.minecraft.core.NonNullList;
*///?}
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
//? if >=26.1{
import net.minecraft.world.item.ItemStackTemplate;
 //?}
//? if >=1.21.11
import org.jspecify.annotations.NonNull;

//一条"被规则把门的有序合成表"：材料必须按 pattern 的图案摆放（支持平移）
//1.21.11 写法：直接实现 CraftingRecipe 接口（1.21.11 没有 NormalCraftingRecipe/ItemStackTemplate/Recipe.CommonInfo）
//? if <26.1{
/*public class GatedShapedRecipe implements CraftingRecipe
*///?}else{
public class GatedShapedRecipe extends NormalCraftingRecipe
//?}
{
    private final String gate;                  //规则名，空串 = 不受控
    //? if <26.1{
    /*private final boolean showNotification;     //要不要在配方书弹通知
    private final CraftingBookCategory category; //配方书分栏
    private final String group;                 //分组
    *///?}
    //? if <26.1{
    /*private final ItemStack result;             //产物（1.21.11 配方结果直接是 ItemStack）
    *///?}else{
    private final ItemStackTemplate result;     //产物模板
    //?}
    private final ShapedRecipePattern pattern;  //图案（原版封装：存形状+符号表+平移匹配）

    //给 JSON codec 用的构造器
    //? if <26.1{
    /*public GatedShapedRecipe(String gate, boolean showNotification, CraftingBookCategory category, String group, ShapedRecipePattern pattern, ItemStack result)
    {
        this.gate = gate;
        this.showNotification = showNotification;
        this.category = category;
        this.group = group;
        this.pattern = pattern;
        this.result = result;
    }
    *///?}else{
    public GatedShapedRecipe(String gate, boolean showNotification, CraftingBookCategory category, String group, ShapedRecipePattern pattern, ItemStackTemplate result)
    {
        this(gate, new Recipe.CommonInfo(showNotification), new CraftingRecipe.CraftingBookInfo(category, group), pattern, result);
    }

    //给网络通道用的构造器：信息盒已组装好
    public GatedShapedRecipe(String gate, Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo, ShapedRecipePattern pattern, ItemStackTemplate result)
    {
        super(commonInfo, bookInfo);
        this.gate = gate;
        this.pattern = pattern;
        this.result = result;
    }
    //?}

    // ========== 通道一：JSON -> Java ==========
    //? if <26.1{
    /*public static final MapCodec<GatedShapedRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.optionalFieldOf("gate", "").forGetter(r -> r.gate),
                    Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(r -> r.showNotification),
                    CraftingBookCategory.CODEC.fieldOf("category").forGetter(r -> r.category),
                    Codec.STRING.optionalFieldOf("group", "").forGetter(r -> r.group),
                    //注意：ShapedRecipePattern.MAP_CODEC 不加 fieldOf ——它的 "pattern" 和 "key"
                    //两个字段直接平铺到配方 JSON 顶层，和原版 ShapedRecipe 的 JSON 长得一模一样
                    ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.result)
            ).apply(instance, GatedShapedRecipe::new)  //对应 6 参数构造器
    );
    *///?}else{
    public static final MapCodec<GatedShapedRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codec.STRING.optionalFieldOf("gate", "").forGetter(r -> r.gate),
                    Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(r -> r.commonInfo.showNotification()),
                    CraftingBookCategory.CODEC.fieldOf("category").forGetter(NormalCraftingRecipe::category),
                    Codec.STRING.optionalFieldOf("group", "").forGetter(NormalCraftingRecipe::group),
                    ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
                    ItemStackTemplate.MAP_CODEC.fieldOf("result").forGetter(r -> r.result)
            ).apply(instance, GatedShapedRecipe::new)  //对应 6 参数构造器
    );
    //?}

    // ========== 通道二：网络包 <-> Java ==========
    //? if <26.1{
    /*public static final StreamCodec<RegistryFriendlyByteBuf, GatedShapedRecipe> STREAM_CODEC = StreamCodec.of(
            GatedShapedRecipe::write,
            GatedShapedRecipe::read
    );

    private static void write(RegistryFriendlyByteBuf buf, GatedShapedRecipe recipe)
    {
        buf.writeUtf(recipe.gate);
        buf.writeBoolean(recipe.showNotification);
        CraftingBookCategory.STREAM_CODEC.encode(buf, recipe.category);
        buf.writeUtf(recipe.group);
        //图案也有现成的 STREAM_CODEC，宽高和材料序列它自己写
        ShapedRecipePattern.STREAM_CODEC.encode(buf, recipe.pattern);
        ItemStack.STREAM_CODEC.encode(buf, recipe.result);
    }

    private static GatedShapedRecipe read(RegistryFriendlyByteBuf buf)
    {
        String gate = buf.readUtf();
        boolean showNotification = buf.readBoolean();
        CraftingBookCategory category = CraftingBookCategory.STREAM_CODEC.decode(buf);
        String group = buf.readUtf();
        ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buf);
        ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
        return new GatedShapedRecipe(gate, showNotification, category, group, pattern, result);
    }
    *///?}else{
    public static final StreamCodec<RegistryFriendlyByteBuf, GatedShapedRecipe> STREAM_CODEC = StreamCodec.of(
            GatedShapedRecipe::write,
            GatedShapedRecipe::read
    );

    private static void write(RegistryFriendlyByteBuf buf, GatedShapedRecipe recipe)
    {
        buf.writeUtf(recipe.gate);
        Recipe.CommonInfo.STREAM_CODEC.encode(buf, recipe.commonInfo);
        CraftingRecipe.CraftingBookInfo.STREAM_CODEC.encode(buf, recipe.bookInfo);
        //图案也有现成的 STREAM_CODEC，宽高和材料序列它自己写
        ShapedRecipePattern.STREAM_CODEC.encode(buf, recipe.pattern);
        ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result);
    }

    private static GatedShapedRecipe read(RegistryFriendlyByteBuf buf)
    {
        String gate = buf.readUtf();
        Recipe.CommonInfo commonInfo = Recipe.CommonInfo.STREAM_CODEC.decode(buf);
        CraftingRecipe.CraftingBookInfo bookInfo = CraftingRecipe.CraftingBookInfo.STREAM_CODEC.decode(buf);
        ShapedRecipePattern pattern = ShapedRecipePattern.STREAM_CODEC.decode(buf);
        ItemStackTemplate result = ItemStackTemplate.STREAM_CODEC.decode(buf);
        return new GatedShapedRecipe(gate, commonInfo, bookInfo, pattern, result);
    }
    //?}

    //翻译官打包盒
    //? if <26.1{
    /*public static final RecipeSerializer<GatedShapedRecipe> SERIALIZER = new RecipeSerializer<>()
    {
        @Override
        //? if < 1.21.11
        //@NotNull
        public
        //? if >=1.21.11
        @NonNull
        MapCodec<GatedShapedRecipe> codec() {return MAP_CODEC;}

        @Override
        //? if < 1.21.11
        //@NotNull
        public
        //? if >=1.21.11
        @NonNull
        StreamCodec<RegistryFriendlyByteBuf, GatedShapedRecipe> streamCodec() {return STREAM_CODEC;}
    };
    *///?}else{
    public static final RecipeSerializer<GatedShapedRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);
    //?}

    //第一道门规则开关，第二道门图案平移匹配（原版实现，零自己写的匹配逻辑）
    @Override
    public boolean matches(
            //? if >=1.21.11
            @NonNull
            CraftingInput input,
            //? if >=1.21.11
            @NonNull
            Level level)
    {
        if (!RecipeGate.isOpen(gate)) return false;
        return pattern.matches(input);
    }

    //? if <26.1{
    /*@Override
    //? if < 1.21.11
    //@NotNull
    public
    //? if >=1.21.11
    @NonNull
    ItemStack assemble(
            //? if >=1.21.11
            @NonNull
            CraftingInput input, HolderLookup.
            //? if >=1.21.11
            @NonNull
            Provider registries) {return result.copy();}

    @Override
    public boolean showNotification() {return showNotification;}

    //1.21.1 的接口方法叫 getGroup()，1.21.2 起才改名为 group()
    //? if <1.21.2{
    /^@Override
    @NotNull
    public String getGroup() {return group;}
    ^///?}else{
    @Override
    //? if < 1.21.11
    //@NotNull
    public
    //? if >=1.21.11
    @NonNull
    String group() {return group;}
    //?}

    @Override
    //? if < 1.21.11
    //@NotNull
    public
    //? if >=1.21.11
    @NonNull
    CraftingBookCategory category() {return category;}
    *///?}else{
    @Override
    public @NonNull ItemStack assemble(@NonNull CraftingInput input) {return result.create();}
    //?}

    @Override
    //? if < 1.21.11
    //@NotNull
    public
    //? if >=1.21.11
    @NonNull
    RecipeSerializer<GatedShapedRecipe> getSerializer() {return SERIALIZER;}

    //图案摆放信息：pattern.ingredients()返回List<Optional<Ingredient>>，
    //图案里空格的位置正好是Optional.empty()，直接丢给createFromOptionals
    //? if <26.1{
    /*//? if <1.21.2{
    /^// ===== 1.21.1 及更早的接口要求（1.21.2 起被 PlacementInfo 取代） =====
    @Override
    @NotNull
    public ItemStack getResultItem(HolderLookup.Provider registries) {return result.copy();}

    //图案里的材料（空格位置是 Ingredient.EMPTY）
    @Override
    @NotNull
    public NonNullList<Ingredient> getIngredients() {return pattern.ingredients();}

    //合成格至少要有图案的宽高
    @Override
    public boolean canCraftInDimensions(int width, int height)
    {
        return width >= pattern.width() && height >= pattern.height();
    }
    ^///?}else{
    @Override
    //? if < 1.21.11
    //@NotNull
    public
    //? if >=1.21.11
    @NonNull
    PlacementInfo placementInfo() {return PlacementInfo.createFromOptionals(pattern.ingredients());}
    //?}
    *///?}else{
    @Override
    protected @NonNull PlacementInfo createPlacementInfo() {return PlacementInfo.createFromOptionals(pattern.ingredients());}
    //?}
}
