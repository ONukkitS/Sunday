package cn.nukkit.level.generator;

import cn.nukkit.block.Block;
import cn.nukkit.level.ChunkManager;
import cn.nukkit.math.NukkitRandom;
import cn.nukkit.math.Vector3;

import java.util.HashMap;
import java.util.Map;

public class VoidGenerator extends Generator {
    private ChunkManager level;

    public VoidGenerator() {
        this(new HashMap<>());
    }

    public VoidGenerator(Map<String, Object> options) {
    }

    @Override
    public int getId() {
        return TYPE_VOID;
    }

    @Override
    public ChunkManager getChunkManager() {
        return level;
    }

    @Override
    public void init(ChunkManager level, NukkitRandom random) {
        this.level = level;
    }

    @Override
    public void generateChunk(int chX, int chZ) {
        if (chX == 0 && chZ == 0) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <=1; z++) {
                    this.level.setBlockIdAt(x, 62, z, Block.STONE);
                }
            }
        }
    }

    @Override
    public void populateChunk(int i, int i1) {
    }

    @Override
    public Map<String, Object> getSettings() {
        return new HashMap<>();
    }

    @Override
    public String getName() {
        return "void";
    }

    @Override
    public Vector3 getSpawn() {
        return new Vector3(0.5, 64, 0.5);
    }
}
