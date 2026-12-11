package cn.nukkit.level.generator;

import cn.nukkit.block.Block;
import cn.nukkit.level.ChunkManager;
import cn.nukkit.level.format.generic.BaseFullChunk;
import cn.nukkit.math.NukkitRandom;
import cn.nukkit.math.Vector3;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
/**
 * 一个待测试的Old生成器
 *
 * @author XinYue Neko
 */
public class Old extends Generator {
    private ChunkManager level;

    // 使用标准 Java Random，避免老版本 NukkitRandom 缺少方法的问题
    private final Random random = new Random();

    private static final int MIN_CHUNK = -8;
    private static final int MAX_CHUNK = 7;
    private static final int SEA_LEVEL = 62;

    public Old() {
        this(new HashMap<>());
    }

    public Old(Map<String, Object> options) {
    }

    @Override
    public int getId() {
        return TYPE_OLD;
    }

    @Override
    public ChunkManager getChunkManager() {
        return level;
    }

    @Override
    public void init(ChunkManager level, NukkitRandom random) {
        this.level = level;
        this.random.setSeed(level.getSeed()); // 确保同一个种子生成的矿脉位置一致
    }

    @Override
    public void generateChunk(int chunkX, int chunkZ) {
        BaseFullChunk chunk = level.getChunk(chunkX, chunkZ);

        if (chunkX < MIN_CHUNK || chunkX > MAX_CHUNK || chunkZ < MIN_CHUNK || chunkZ > MAX_CHUNK) {
            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    chunk.setBlockId(x, 0, z, Block.BEDROCK);
                }
            }
            return;
        }

        int baseX = chunkX << 4;
        int baseZ = chunkZ << 4;

        // 1. 先生成基础地形
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int worldX = baseX + x;
                int worldZ = baseZ + z;

                if (worldX == -128 || worldX == 127 || worldZ == -128 || worldZ == 127) {
                    for (int y = 0; y < 128; y++) {
                        chunk.setBlockId(x, y, z, Block.BEDROCK);
                    }
                    continue;
                }

                double noiseValue = noise2D(worldX * 0.05, worldZ * 0.05) +
                        noise2D(worldX * 0.1, worldZ * 0.1) * 0.5;
                int height = (int) (65 + noiseValue * 12);

                if (height < 40) height = 40;
                if (height > 100) height = 100;

                for (int y = 0; y <= height; y++) {
                    if (y == 0) {
                        chunk.setBlockId(x, y, z, Block.BEDROCK);
                    } else if (y < height - 4) {
                        chunk.setBlockId(x, y, z, Block.STONE); // 纯石头
                    } else if (y < height) {
                        chunk.setBlockId(x, y, z, Block.DIRT);
                    } else {
                        chunk.setBlockId(x, y, z, height <= SEA_LEVEL + 1 ? Block.SAND : Block.GRASS);
                    }
                }

                if (height < SEA_LEVEL) {
                    for (int y = height + 1; y <= SEA_LEVEL; y++) {
                        chunk.setBlockId(x, y, z, Block.WATER);
                    }
                }
            }
        }

        // 2. 地形生成完毕后，开始“种”矿脉
        generateOres(chunk);
    }

    /**
     * 在原版 Minecraft 中，矿石是成簇（矿脉）生成的
     */
    private void generateOres(BaseFullChunk chunk) {
        // 煤炭：较多，高度不限
        for (int i = 0; i < 20; i++) {
            int x = random.nextInt(16);
            int y = 5 + random.nextInt(100);
            int z = random.nextInt(16);
            generateVein(chunk, x, y, z, Block.COAL_ORE, 6 + random.nextInt(10));
        }

        // 铁矿：中等，高度 5~60
        for (int i = 0; i < 15; i++) {
            int x = random.nextInt(16);
            int y = 5 + random.nextInt(55);
            int z = random.nextInt(16);
            generateVein(chunk, x, y, z, Block.IRON_ORE, 4 + random.nextInt(6));
        }

        // 金矿：较少，高度 5~30
        for (int i = 0; i < 3; i++) {
            int x = random.nextInt(16);
            int y = 5 + random.nextInt(25);
            int z = random.nextInt(16);
            generateVein(chunk, x, y, z, Block.GOLD_ORE, 3 + random.nextInt(4));
        }

        // 红石：较少，高度 5~16
        for (int i = 0; i < 4; i++) {
            int x = random.nextInt(16);
            int y = 5 + random.nextInt(11);
            int z = random.nextInt(16);
            generateVein(chunk, x, y, z, Block.REDSTONE_ORE, 4 + random.nextInt(4));
        }

        // 钻石：极稀有，高度 5~16
        for (int i = 0; i < 1; i++) {
            int x = random.nextInt(16);
            int y = 5 + random.nextInt(11);
            int z = random.nextInt(16);
            generateVein(chunk, x, y, z, Block.DIAMOND_ORE, 3 + random.nextInt(5));
        }
    }

    /**
     * 生成单个矿脉（随机游走算法）
     * @param chunk 区块
     * @param startX 起始点 X
     * @param startY 起始点 Y
     * @param startZ 起始点 Z
     * @param blockId 矿石 ID
     * @param size 矿脉包含的方块数量
     */
    private void generateVein(BaseFullChunk chunk, int startX, int startY, int startZ, int blockId, int size) {
        int x = startX;
        int y = startY;
        int z = startZ;

        for (int i = 0; i < size; i++) {
            // 确保不越出区块边界 (0-15)，且不能替换掉最底层的基岩
            if (x >= 0 && x < 16 && y > 1 && y < 128 && z >= 0 && z < 16) {
                // 只有原本是石头的地方，才替换成矿石（防止把地表的草方块变成矿）
                if (chunk.getBlockId(x, y, z) == Block.STONE) {
                    chunk.setBlockId(x, y, z, blockId);
                }
            }

            // 向随机方向移动一个方块
            int dir = random.nextInt(6);
            switch (dir) {
                case 0: x++; break;
                case 1: x--; break;
                case 2: y++; break;
                case 3: y--; break;
                case 4: z++; break;
                case 5: z--; break;
            }
        }
    }

    private double noise2D(double x, double z) {
        int intX = (int) Math.floor(x);
        int intZ = (int) Math.floor(z);
        double fracX = x - intX;
        double fracZ = z - intZ;

        double v1 = hash(intX, intZ);
        double v2 = hash(intX + 1, intZ);
        double v3 = hash(intX, intZ + 1);
        double v4 = hash(intX + 1, intZ + 1);

        double i1 = lerp(fracX, v1, v2);
        double i2 = lerp(fracX, v3, v4);
        return lerp(fracZ, i1, i2);
    }

    private double hash(int x, int z) {
        int h = x * 374761393 + z * 668265263;
        h = (h ^ (h >> 13)) * 1274126177;
        return ((h ^ (h >> 16)) & 0x7fffffff) / (double) 0x7fffffff * 2.0 - 1.0;
    }

    private double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    @Override
    public void populateChunk(int chunkX, int chunkZ) {
    }

    @Override
    public Map<String, Object> getSettings() {
        return new HashMap<>();
    }

    @Override
    public String getName() {
        return "old";
    }

    @Override
    public Vector3 getSpawn() {
        return new Vector3(0.5, 65, 0.5);
    }
}