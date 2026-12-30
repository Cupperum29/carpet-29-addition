//? if <26.1{
/*package Carpet29Addition.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
//? if >= 1.21.11
import org.jspecify.annotations.NonNull;
//? else
//import org.jetbrains.annotations.NotNull;
//? if >=1.21.2{
import net.minecraft.world.item.crafting.PlacementInfo;
 //?}

//一条"被规则把门的合成表"：gate写哪个规则名，就归哪条规则管
//1.21.11 写法：直接实现 CraftingRecipe 接口（1.21.11 没有 NormalCraftingRecipe/ItemStackTemplate/Recipe.CommonInfo）
public class GatedShapelessRecipe implements CraftingRecipe
{
    private final String gate;                  //JSON的"gate"字段：存规则名，空串 = 不受控
    private final boolean showNotification;     //要不要在配方书弹通知
    private final CraftingBookCategory category; //配方书分栏
    private final String group;                 //分组
    private final ItemStack result;             //产物（1.21.11 配方结果直接是 ItemStack）
    private final List<Ingredient> ingredients; //材料列表

    //给JSON codec用的构造器
    public GatedShapelessRecipe(String gate, boolean showNotification, CraftingBookCategory category, String group, ItemStack result, List<Ingredient> ingredients)
    {
        this.gate = gate;
        this.showNotification = showNotification;
        this.category = category;
        this.group = group;
        this.result = result;
        this.ingredients = ingredients;
    }

    // ========== 通道一：JSON -> Java ==========
    public static final MapCodec<GatedShapelessRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    //可以不写，默认空串 = 永远放行的普通配方
                    Codec.STRING.optionalFieldOf("gate", "").forGetter(r -> r.gate),
                    //可以不写，默认true
                    Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(r -> r.showNotification),
                    //必填："building"/"redstone"/"equipment"/"misc"
                    CraftingBookCategory.CODEC.fieldOf("category").forGetter(r -> r.category),
                    //可以不写，默认空串
                    Codec.STRING.optionalFieldOf("group", "").forGetter(r -> r.group),
                    //产物 {"id": "...", "count": 9}
                    ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.result),
                    //材料列表
                    Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(r -> r.ingredients)
            ).apply(instance, GatedShapelessRecipe::new)
    );

    // ========== 通道二：网络包 <-> Java 对象（同步给客户端配方书用） ==========
    public static final StreamCodec<RegistryFriendlyByteBuf, GatedShapelessRecipe> STREAM_CODEC = StreamCodec.of(
            GatedShapelessRecipe::write,
            GatedShapelessRecipe::read
    );

    //写入顺序：gate、showNotification、category、group、产物、材料数量、每个材料
    private static void write(RegistryFriendlyByteBuf buf, GatedShapelessRecipe recipe)
    {
        buf.writeUtf(recipe.gate);
        buf.writeBoolean(recipe.showNotification);
        CraftingBookCategory.STREAM_CODEC.encode(buf, recipe.category);
        buf.writeUtf(recipe.group);
        ItemStack.STREAM_CODEC.encode(buf, recipe.result);
        buf.writeVarInt(recipe.ingredients.size());
        for (Ingredient ingredient : recipe.ingredients)
        {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
        }
    }

    //读取顺序和 write 严格一致
    private static GatedShapelessRecipe read(RegistryFriendlyByteBuf buf)
    {
        String gate = buf.readUtf();
        boolean showNotification = buf.readBoolean();
        CraftingBookCategory category = CraftingBookCategory.STREAM_CODEC.decode(buf);
        String group = buf.readUtf();
        ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
        int count = buf.readVarInt();
        List<Ingredient> ingredients = new ArrayList<>(count);
        for (int i = 0; i < count; i++)
        {
            ingredients.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
        }
        return new GatedShapelessRecipe(gate, showNotification, category, group, result, ingredients);
    }

    //1.21.11 的 RecipeSerializer 是接口，用匿名类实现 codec()/streamCodec()
    public static final RecipeSerializer<GatedShapelessRecipe> SERIALIZER = new RecipeSerializer<>()
    {
        @Override
        //? if < 1.21.11
        //@NotNull
        public
        //? if >= 1.21.11
        @NonNull
        MapCodec<GatedShapelessRecipe> codec() {return MAP_CODEC;}

        @Override
        //? if < 1.21.11
        //@NotNull
        public
        //? if >= 1.21.11
        @NonNull
        StreamCodec<RegistryFriendlyByteBuf, GatedShapelessRecipe> streamCodec() {return STREAM_CODEC;}
    };

    //服务端每次合成格变动都调这里：先查规则开关，再配材料
    @Override
    public boolean matches(
            //? if >= 1.21.11
            @NonNull
            CraftingInput input,
            //? if >= 1.21.11
            @NonNull
            Level level)
    {
        if (!RecipeGate.isOpen(gate)) return false;
        return matchesIngredients(input);
    }

    //无序合成匹配：格子里的物品和配方材料两两配对
    private boolean matchesIngredients(CraftingInput input)
    {
        List<ItemStack> placed = new ArrayList<>();
        for (int slot = 0; slot < input.size(); slot++)
        {
            ItemStack stack = input.getItem(slot);
            if (!stack.isEmpty()) placed.add(stack);
        }
        if (placed.size() != ingredients.size()) return false;
        boolean[] claimed = new boolean[placed.size()];
        for (Ingredient ingredient : ingredients)
        {
            boolean found = false;
            for (int i = 0; i < placed.size(); i++)
            {
                if (!claimed[i] && ingredient.test(placed.get(i)))
                {
                    claimed[i] = true;
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    //拿走产物时生成物品：直接复制 ItemStack 模板
    @Override
    //? if < 1.21.11
    //@NotNull
    public
    //? if >= 1.21.11
    @NonNull
            ItemStack assemble(
            //? if >= 1.21.11
            @NonNull
            CraftingInput input,
            HolderLookup.
            //? if >= 1.21.11
            @NonNull
             Provider registries)
    {
        return result.copy();
    }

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
    //? if >= 1.21.11
    @NonNull
    String group() {return group;}
    //?}

    @Override
    //? if < 1.21.11
    //@NotNull
    public
    //? if >= 1.21.11
    @NonNull
    CraftingBookCategory category() {return category;}

    //告诉框架"翻译官"是谁
    @Override
    //? if < 1.21.11
    //@NotNull
    public
    //? if >= 1.21.11
    @NonNull
    RecipeSerializer<GatedShapelessRecipe> getSerializer() {return SERIALIZER;}

    //告诉配方书"材料该怎么摆进格子"，无序配方直接把材料列表丢给它
    //? if <1.21.2{
    /^// ===== 1.21.1 及更早的接口要求（1.21.2 起被 PlacementInfo 取代） =====
    @Override
    @NotNull
    public ItemStack getResultItem(HolderLookup.Provider registries) {return result.copy();}

    @Override
    @NotNull
    public NonNullList<Ingredient> getIngredients()
    {
        NonNullList<Ingredient> list = NonNullList.create();
        list.addAll(ingredients);
        return list;
    }

    //合成格格子数要装得下所有材料
    @Override
    public boolean canCraftInDimensions(int width, int height) {return width * height >= ingredients.size();}
    ^///?}else{
    @Override
    //? if < 1.21.11
    //@NotNull
    public
    //? if >= 1.21.11
    @NonNull
    PlacementInfo placementInfo() {return PlacementInfo.create(ingredients);}
    //?}
}
*///?}else{
package Carpet29Addition.recipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.NormalCraftingRecipe;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

//一条"被规则把门的合成表"：gate写哪个规则名，就归哪条规则管
//继承NormalCraftingRecipe（26.x 新基类）：group/category/showNotification/placementInfo它全包了
public class GatedShapelessRecipe extends NormalCraftingRecipe
{
    private final String gate;                  //JSON的"gate"字段：存规则名，空串 = 不受控
    private final ItemStackTemplate result;     //产物模板（26.x产物都是模板，合成时才create()成真物品）
    private final List<Ingredient> ingredients; //材料列表

    //给JSON codec用的构造器：字段还是散的，进来先组装成基类要的两个"信息盒"
    public GatedShapelessRecipe(String gate, boolean showNotification, CraftingBookCategory category, String group, ItemStackTemplate result, List<Ingredient> ingredients)
    {
        //CommonInfo装"要不要在配方书弹通知"；CraftingBookInfo装"分栏 + 分组"
        this(gate, new Recipe.CommonInfo(showNotification), new CraftingRecipe.CraftingBookInfo(category, group), result, ingredients);
    }

    //给网络通道用的构造器：信息盒已组装好，直接递给基类
    public GatedShapelessRecipe(String gate, Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo, ItemStackTemplate result, List<Ingredient> ingredients)
    {
        super(commonInfo, bookInfo);
        this.gate = gate;
        this.result = result;
        this.ingredients = ingredients;
    }

    // ========== 通道一：JSON -> Java ==========
    public static final MapCodec<GatedShapelessRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    //可以不写，默认空串 = 永远放行的普通配方
                    Codec.STRING.optionalFieldOf("gate", "").forGetter(r -> r.gate),
                    //可以不写，默认true
                    Codec.BOOL.optionalFieldOf("show_notification", true).forGetter(r -> r.commonInfo.showNotification()),
                    //必填："building"/"redstone"/"equipment"/"misc"
                    CraftingBookCategory.CODEC.fieldOf("category").forGetter(NormalCraftingRecipe::category),
                    //可以不写，默认空串
                    Codec.STRING.optionalFieldOf("group", "").forGetter(NormalCraftingRecipe::group),
                    //产物 {"id": "...", "count": 9}
                    ItemStackTemplate.MAP_CODEC.fieldOf("result").forGetter(r -> r.result),
                    //材料列表
                    Ingredient.CODEC.listOf().fieldOf("ingredients").forGetter(r -> r.ingredients)
            ).apply(instance, GatedShapelessRecipe::new)  //对应上面 6 参数的构造器
    );

    // ========== 通道二：网络包 <-> Java 对象（同步给客户端配方书用） ==========
    public static final StreamCodec<RegistryFriendlyByteBuf, GatedShapelessRecipe> STREAM_CODEC = StreamCodec.of(
            GatedShapelessRecipe::write,
            GatedShapelessRecipe::read
    );

    //写入顺序：gate、公共信息、配方书信息、产物、材料数量、每个材料
    //category/group 藏在现成的 bookInfo STREAM_CODEC 里，writeEnum 弃用问题自动消失
    private static void write(RegistryFriendlyByteBuf buf, GatedShapelessRecipe recipe)
    {
        buf.writeUtf(recipe.gate);
        Recipe.CommonInfo.STREAM_CODEC.encode(buf, recipe.commonInfo);
        CraftingRecipe.CraftingBookInfo.STREAM_CODEC.encode(buf, recipe.bookInfo);
        ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result);
        buf.writeVarInt(recipe.ingredients.size());
        for (Ingredient ingredient : recipe.ingredients)
        {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
        }
    }

    //读取顺序和 write 严格一致
    private static GatedShapelessRecipe read(RegistryFriendlyByteBuf buf)
    {
        String gate = buf.readUtf();
        Recipe.CommonInfo commonInfo = Recipe.CommonInfo.STREAM_CODEC.decode(buf);
        CraftingRecipe.CraftingBookInfo bookInfo = CraftingRecipe.CraftingBookInfo.STREAM_CODEC.decode(buf);
        ItemStackTemplate result = ItemStackTemplate.STREAM_CODEC.decode(buf);
        int count = buf.readVarInt();
        List<Ingredient> ingredients = new ArrayList<>(count);
        for (int i = 0; i < count; i++)
        {
            ingredients.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
        }
        return new GatedShapelessRecipe(gate, commonInfo, bookInfo, result, ingredients);
    }

    //26.x 的"翻译官"是 record：两个 codec 塞进打包盒，一行搞定（这就是被删掉的那个类的工作）
    public static final RecipeSerializer<GatedShapelessRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    //服务端每次合成格变动都调这里：先查规则开关，再配材料
    @Override
    public boolean matches(@NonNull CraftingInput input, @NonNull Level level)
    {
        if (!RecipeGate.isOpen(gate)) return false;
        return matchesIngredients(input);
    }

    //无序合成匹配：格子里的物品和配方材料两两配对
    private boolean matchesIngredients(CraftingInput input)
    {
        List<ItemStack> placed = new ArrayList<>();
        for (int slot = 0; slot < input.size(); slot++)
        {
            ItemStack stack = input.getItem(slot);
            if (!stack.isEmpty()) placed.add(stack);
        }
        if (placed.size() != ingredients.size()) return false;
        boolean[] claimed = new boolean[placed.size()];
        for (Ingredient ingredient : ingredients)
        {
            boolean found = false;
            for (int i = 0; i < placed.size(); i++)
            {
                if (!claimed[i] && ingredient.test(placed.get(i)))
                {
                    claimed[i] = true;
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    //拿走产物时生成物品：模板.create() 每次生成全新的栈（26.x 单参数！）
    @Override
    public @NonNull ItemStack assemble(@NonNull CraftingInput input){return result.create();}

    //告诉框架"翻译官"是谁（返回类型必须带泛型约束，这是之前冲突报错的原因）
    @Override
    public @NonNull RecipeSerializer<GatedShapelessRecipe> getSerializer(){return SERIALIZER;}

    //26.x 新增的抽象方法：告诉配方书"材料该怎么摆进格子"，无序配方直接把材料列表丢给它
    @Override
    protected @NonNull PlacementInfo createPlacementInfo(){return PlacementInfo.create(ingredients);}

    //注意：getType() 不用写（CraftingRecipe 接口已给默认实现）；
    //canCraftInDimensions/getResultItem 也不用写（接口里已经没有这两个方法了）
}
//?}
