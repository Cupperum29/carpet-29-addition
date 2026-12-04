package Carpet29Addition.helpers;

import net.minecraft.core.BlockPos;

import java.lang.reflect.Method;

/*   通过反射读取 Litematica 当前投影选区
*    目的：Litematica 是可选模组，本模组不能在编译期依赖它，更不能在运行期直接引用它的类。
*         直接写 import 的话，玩家没装 Litematica 时 JVM 会在解析类引用时报“类缺失”（NoClassDefFoundError），
*         玩家只能看到一个莫名其妙的报错。这里把全部调用都包进反射，
*         类不存在时只返回 NOT_LOADED，交给上层决定“不注册指令/给出提示”。
*    调用的链路（Litematica 0.29.x）：
*        DataManager.getSelectionManager() -> SelectionManager
*        selectionManager.getCurrentSelection() -> AreaSelection
*        areaSelection.getSelectedSubRegionBox() -> Box
*        box.getPos1() / box.getPos2() -> BlockPos
* */
public final class LitematicaSelectionHelper
{
    /** 读取结果的状态码，OK 之外的情况都由调用方翻译成提示 */
    public enum Status
    {
        OK,          //读取成功
        NOT_LOADED,  //客户端没有安装 Litematica
        NO_SELECTION,//投影里没有选区
        INVALID_BOX, //选区存在但角点不完整
        ERROR        //反射调用过程中抛出异常
    }

    /** 读取结果：状态码 + 两个角点（只有 OK 时两个角点才有效） */
    public record SelectionArea(Status status, BlockPos pos1, BlockPos pos2)
    {
        private static SelectionArea of(Status status)
        {
            return new SelectionArea(status, null, null);
        }
    }

    private static final String DATA_MANAGER_CLASS = "fi.dy.masa.litematica.data.DataManager";

    /** Litematica 是否可用，类路径在运行期不会变，判一次就够了 */
    private static Boolean available;
    /** 反射得到的 Method 句柄，首次使用时解析，之后复用 */
    private static Method getSelectionManager;
    private static Method getCurrentSelection;
    private static Method getSelectedSubRegionBox;
    private static Method getPos1;
    private static Method getPos2;

    private LitematicaSelectionHelper() {}

    //客户端是否装了 Litematica（严格说是“当前 JVM 的类路径里有没有它”）
    public static synchronized boolean isAvailable()
    {
        if (available == null)
        {
            try
            {
                Class.forName(DATA_MANAGER_CLASS, false, LitematicaSelectionHelper.class.getClassLoader());
                available = true;
            }
            catch (ClassNotFoundException | LinkageError e)
            {
                available = false;
            }
        }
        return available;
    }

    //读取 Litematica 当前选区，任何异常都收敛成状态码，绝不向外抛类缺失错误
    public static SelectionArea getCurrentSelectionArea()
    {
        if (!isAvailable())
        {
            return SelectionArea.of(Status.NOT_LOADED);
        }

        try
        {
            resolveMethods();

            Object selectionManager = getSelectionManager.invoke(null);
            if (selectionManager == null)
            {
                return SelectionArea.of(Status.NO_SELECTION);
            }

            Object selection = getCurrentSelection.invoke(selectionManager);
            if (selection == null)
            {
                return SelectionArea.of(Status.NO_SELECTION);//投影无选区
            }

            Object box = getSelectedSubRegionBox.invoke(selection);
            if (box == null)
            {
                return SelectionArea.of(Status.INVALID_BOX);//选区无效
            }

            BlockPos pos1 = (BlockPos) getPos1.invoke(box);
            BlockPos pos2 = (BlockPos) getPos2.invoke(box);
            if (pos1 == null || pos2 == null)
            {
                return SelectionArea.of(Status.INVALID_BOX);//选区无效
            }

            return new SelectionArea(Status.OK, pos1, pos2);
        }
        catch (ReflectiveOperationException | LinkageError | RuntimeException e)
        {
            return SelectionArea.of(Status.ERROR);
        }
    }

    //解析并缓存反射句柄，方法签名在 Litematica 各版本间是稳定的
    //先解析到局部变量再统一赋值，避免中途抛异常留下只初始化一半的句柄
    private static void resolveMethods() throws NoSuchMethodException, ClassNotFoundException
    {
        if (getSelectionManager != null)
        {
            return;
        }

        ClassLoader loader = LitematicaSelectionHelper.class.getClassLoader();
        Class<?> dataManager = Class.forName(DATA_MANAGER_CLASS, false, loader);
        Class<?> selectionManager = Class.forName("fi.dy.masa.litematica.selection.SelectionManager", false, loader);
        Class<?> areaSelection = Class.forName("fi.dy.masa.litematica.selection.AreaSelection", false, loader);
        Class<?> box = Class.forName("fi.dy.masa.litematica.selection.Box", false, loader);

        Method selectionManagerGetter = dataManager.getMethod("getSelectionManager");
        Method currentSelectionGetter = selectionManager.getMethod("getCurrentSelection");
        Method subRegionBoxGetter = areaSelection.getMethod("getSelectedSubRegionBox");
        Method pos1Getter = box.getMethod("getPos1");
        Method pos2Getter = box.getMethod("getPos2");

        getSelectionManager = selectionManagerGetter;
        getCurrentSelection = currentSelectionGetter;
        getSelectedSubRegionBox = subRegionBoxGetter;
        getPos1 = pos1Getter;
        getPos2 = pos2Getter;
    }
}