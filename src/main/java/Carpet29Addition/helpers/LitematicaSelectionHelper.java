package Carpet29Addition.helpers;

public final class LitematicaSelectionHelper
{
    private static final String DATA_MANAGER_CLASS = "fi.dy.masa.litematica.data.DataManager";
    /** Litematica 是否可用，类路径在运行期不会变，判一次就够了 */
    private static Boolean available;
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
}