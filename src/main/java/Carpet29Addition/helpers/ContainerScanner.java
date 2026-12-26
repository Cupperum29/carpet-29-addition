package Carpet29Addition.helpers;

import carpet.utils.Messenger;

import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.LevelChunk;

import static net.minecraft.ChatFormatting.*;
import static Carpet29Addition.utils.Translator.get29StyledTranslationComponent;

/**
 * 按“区块”遍历一个长方体区域里的容器（方块实体），代替逐方块 Level#getBlockEntity(pos) 的写法。

 * 为什么不能逐方块遍历：
 *   Level#getBlockEntity(pos) 内部会先拿这个坐标所在的区块（getChunkAt），
 *   区块没加载时会**同步加载/生成**它。一个 256×256×256 的范围就是 4096 个区块，
 *   直接卡死服务器主线程；坐标再大一点就是卡服 + 内存炸弹。

 * 这里改成两步：
 *   1. 先遍历选区覆盖到的区块坐标，用 ChunkSource#getChunkNow(x, z) 取**已经加载**的区块。
 *      看字节码可知它内部调的是 getChunk(x, z, false)，第三个参数 load=false → 绝不会加载区块，
 *      没加载就直接返回 null，我们跳过并记一笔。
 *   2. 再遍历 LevelChunk#getBlockEntities() 里的方块实体，按坐标过滤出选区内的。
 *      16×16 的一列只需要 1 次区块查找，而不是 256 次方块查询。

 * 注意：未加载区块里的容器统计不到，所以 Result 里要把 skippedChunks 报给玩家，
 *       让玩家知道这次结果是偏小的。
 */
public final class ContainerScanner
{
    //防御性上限：范围大到几千万格时，光遍历区块坐标本身就要跑很久（虽然不加载区块，但会长时间占着主线程）。
    //256个区块约等于就是16*16格，正常选区远达不到。
    public static final long MAX_CHUNKS = 256L;
    //范围超限时统一用这个异常，两个命令共用一份提示文案
    public static final SimpleCommandExceptionType AREA_TOO_LARGE =
            new SimpleCommandExceptionType(Messenger.c(get29StyledTranslationComponent("AREA_TOO_LARGE", WHITE, MAX_CHUNKS)));

    private ContainerScanner() {}

    @FunctionalInterface
    public interface ContainerVisitor
    {
        /**
         * @param container   容器本体（和 blockEntity 是同一个对象，方便直接读槽位）
         * @param blockEntity 这个容器对应的方块实体，需要按具体类型判断时用（比如是不是潜影盒）
         */
        void visit(Container container, BlockEntity blockEntity);
    }

    /**
     * @param containers    命中的容器数量
     * @param skippedChunks 因为未加载而跳过的区块数量（大于 0 说明结果偏小）
     * @param areaTooLarge  范围超过 {@link #MAX_CHUNKS}，此时不会做任何遍历
     */
    public record Result(int containers, int skippedChunks, boolean areaTooLarge) {}

    /**
     * 遍历选区内的所有容器。不会加载任何区块。
     */
    public static Result forEachContainer(Level level, BlockPos posFrom, BlockPos posTo, ContainerVisitor visitor)
    {
        //先把两个角点整理成顺序固定的一大一小，后面统一按 [min, max] 判断
        int minX = Math.min(posFrom.getX(), posTo.getX());
        int minY = Math.min(posFrom.getY(), posTo.getY());
        int minZ = Math.min(posFrom.getZ(), posTo.getZ());
        int maxX = Math.max(posFrom.getX(), posTo.getX());
        int maxY = Math.max(posFrom.getY(), posTo.getY());
        int maxZ = Math.max(posFrom.getZ(), posTo.getZ());

        //方块坐标 → 区块坐标：>> 4 等价于除以 16 向下取整（一个区块宽 16 格）
        int minChunkX = minX >> 4;
        int maxChunkX = maxX >> 4;
        int minChunkZ = minZ >> 4;
        int maxChunkZ = maxZ >> 4;

        //先算要查多少个区块，超限就别开始了（用 long 防止两个方向相乘溢出 int）
        long chunkCount = (long) (maxChunkX - minChunkX + 1) * (maxChunkZ - minChunkZ + 1);
        if (chunkCount > MAX_CHUNKS)
        {
            return new Result(0, 0, true);
        }

        ChunkSource chunkSource = level.getChunkSource();
        int containers = 0;
        int skippedChunks = 0;
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++)
        {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++)
            {
                //只取已加载的区块，没加载就是 null，不会触发加载
                LevelChunk chunk = chunkSource.getChunkNow(chunkX, chunkZ);
                if (chunk == null)
                {
                    skippedChunks++;
                    continue;
                }
                //区块里的方块实体是 (坐标 -> 方块实体) 的 Map，直接遍历比逐格查方块快几十倍
                for (BlockEntity blockEntity : chunk.getBlockEntities().values())
                {
                    //不是容器就跳过（牌子、告示牌、刷怪笼等也有方块实体）
                    if (!(blockEntity instanceof Container container)) continue;
                    //区块是整块 16×16 的，可能超出选区，逐个坐标过滤
                    BlockPos pos = blockEntity.getBlockPos();
                    if (pos.getX() < minX || pos.getX() > maxX) continue;
                    if (pos.getY() < minY || pos.getY() > maxY) continue;
                    if (pos.getZ() < minZ || pos.getZ() > maxZ) continue;

                    visitor.visit(container, blockEntity);
                    containers++;
                }
            }
        }
        return new Result(containers, skippedChunks, false);
    }
}
