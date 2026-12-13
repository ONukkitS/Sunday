package cn.nukkit.level.format.anvil;

import cn.nukkit.level.format.FullChunk;
import cn.nukkit.level.format.LevelProvider;
import cn.nukkit.level.format.generic.BaseRegionLoader;
import cn.nukkit.utils.*;

import cn.nukkit.nbt.NBTIO;
import cn.nukkit.nbt.tag.CompoundTag;
import cn.nukkit.nbt.tag.ListTag;
import java.nio.ByteOrder;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

/**
 * 这是一个失败品
 *
 * @author XinYue Neko
 * Sunday Project
 */
public class PMRegionLoader extends BaseRegionLoader {
    public PMRegionLoader(LevelProvider level, int regionX, int regionZ) throws IOException {
        super(level, regionX, regionZ, "mcapm");
    }

    @Override
    protected boolean isChunkGenerated(int index) {
        Integer[] array = this.locationTable.get(index);
        return !(array[0] == 0 || array[1] == 0);
    }

    @Override
    public Chunk readChunk(int x, int z) throws IOException {
        int index = getChunkOffset(x, z);
        if (index < 0 || index >= 4096) {
            return null;
        }

        this.lastUsed = System.currentTimeMillis();

        if (!this.isChunkGenerated(index)) {
            return null;
        }

        Integer[] table = this.locationTable.get(index);
        this.randomAccessFile.seek((long) table[0] << 12);
        int length = this.randomAccessFile.readInt();
        byte compression = this.randomAccessFile.readByte();
        if (length <= 0 || length >= MAX_SECTOR_LENGTH) {
            if (length >= MAX_SECTOR_LENGTH) {
                table[0] = ++this.lastSector;
                table[1] = 1;
                this.locationTable.put(index, table);
                MainLogger.getLogger().error("Corrupted chunk header detected");
            }
            return null;
        }

        if (length > (table[1] << 12)) {
            MainLogger.getLogger().error("Corrupted bigger chunk detected");
            table[1] = length >> 12;
            this.locationTable.put(index, table);
            this.writeLocationIndex(index);
        } else if (compression != COMPRESSION_ZLIB && compression != COMPRESSION_GZIP) {
            MainLogger.getLogger().error("Invalid compression type");
            return null;
        }

        byte[] data = new byte[length - 1];
        this.randomAccessFile.read(data);
        Chunk chunk = this.unserializeChunk(data);
        if (chunk != null) {
            return chunk;
        } else {
            MainLogger.getLogger().error("Corrupted chunk detected");
            return null;
        }
    }

    @Override
    protected Chunk unserializeChunk(byte[] data) {
        try {
            // 1. 先解压出原始的 NBT 数据
            byte[] uncompressed = Zlib.inflate(data);
            CompoundTag root = NBTIO.read(uncompressed, ByteOrder.LITTLE_ENDIAN);

            if (root != null && root.contains("Level")) {
                CompoundTag level = root.getCompound("Level");
                ListTag<CompoundTag> sections = level.getList("Sections", CompoundTag.class);

                // 2. 遍历每一个 Section 进行 XZY -> YZX 转换
                for (CompoundTag section : sections.getAll()) {
                    if (section.contains("Blocks")) {
                        section.putByteArray("Blocks", convertBlockArray(section.getByteArray("Blocks"), true));
                        section.putByteArray("Data", convertNibbleArray(section.getByteArray("Data"), true));
                        section.putByteArray("SkyLight", convertNibbleArray(section.getByteArray("SkyLight"), true));
                        section.putByteArray("BlockLight", convertNibbleArray(section.getByteArray("BlockLight"), true));
                    }
                }

                // 3. 转换完后重新压缩
                byte[] convertedData = Zlib.deflate(NBTIO.write(root, ByteOrder.LITTLE_ENDIAN), 9);
                return Chunk.fromBinary(convertedData, this.levelProvider);
            }
        } catch (Exception e) {
            MainLogger.getLogger().error("Failed to unserialize PMAnvil chunk", e);
        }
        return null;
    }

    @Override
    public boolean chunkExists(int x, int z) {
        return this.isChunkGenerated(getChunkOffset(x, z));
    }

    @Override
    protected void saveChunk(int x, int z, byte[] chunkData) throws IOException {
        int length = chunkData.length + 1;
        if (length + 4 > MAX_SECTOR_LENGTH) {
            throw new ChunkException("Chunk is too big! " + (length + 4) + " > " + MAX_SECTOR_LENGTH);
        }
        int sectors = (int) Math.ceil((length + 4) / 4096d);
        int index = getChunkOffset(x, z);
        boolean indexChanged = false;
        Integer[] table = this.locationTable.get(index);

        if (table[1] < sectors) {
            table[0] = this.lastSector + 1;
            this.locationTable.put(index, table);
            this.lastSector += sectors;
            indexChanged = true;
        } else if (table[1] != sectors) {
            indexChanged = true;
        }

        table[1] = sectors;
        table[2] = (int) (System.currentTimeMillis() / 1000d);

        this.locationTable.put(index, table);
        this.randomAccessFile.seek((long) table[0] << 12);

        BinaryStream stream = new BinaryStream();
        stream.put(Binary.writeInt(length));
        stream.putByte(COMPRESSION_ZLIB);
        stream.put(chunkData);
        byte[] data = stream.getBuffer();
        if (data.length < sectors << 12) {
            byte[] newData = new byte[sectors << 12];
            System.arraycopy(data, 0, newData, 0, data.length);
            data = newData;
        }

        this.randomAccessFile.write(data);

        if (indexChanged) {
            this.writeLocationIndex(index);
        }
    }

    @Override
    public void removeChunk(int x, int z) {
        int index = getChunkOffset(x, z);
        Integer[] table = this.locationTable.get(0);
        table[0] = 0;
        table[1] = 0;
        this.locationTable.put(index, table);
    }

    @Override
    public void writeChunk(FullChunk chunk) throws Exception {
        this.lastUsed = System.currentTimeMillis();
        byte[] chunkData = chunk.toBinary();
        this.saveChunk(chunk.getX() & 0x1f, chunk.getZ() & 0x1f, chunkData);
    }

    protected static int getChunkOffset(int x, int z) {
        return x | (z << 5);
    }

    @Override
    public void close() throws IOException {
        this.writeLocationTable();
        this.randomAccessFile.close();
        this.levelProvider = null;
    }

    @Override
    public int doSlowCleanUp() throws Exception {
        for (int i = 0; i < 1024; i++) {
            Integer[] table = this.locationTable.get(i);
            if (table[0] == 0 || table[1] == 0) {
                continue;
            }
            this.randomAccessFile.seek((long) table[0] << 12);
            byte[] chunk = new byte[table[1] << 12];
            this.randomAccessFile.read(chunk);
            int length = Binary.readInt(Arrays.copyOfRange(chunk, 0, 3));
            if (length <= 1) {
                this.locationTable.put(i, (table = new Integer[]{0, 0, 0}));
            }
            try {
                chunk = Zlib.inflate(Arrays.copyOf(chunk, 5));
            } catch (Exception e) {
                this.locationTable.put(i, new Integer[]{0, 0, 0});
                continue;
            }
            chunk = Zlib.deflate(chunk, 9);
            ByteBuffer buffer = ByteBuffer.allocate(4 + 1 + chunk.length);
            buffer.put(Binary.writeInt(chunk.length + 1));
            buffer.put(COMPRESSION_ZLIB);
            buffer.put(chunk);
            chunk = buffer.array();
            int sectors = (int) Math.ceil(chunk.length / 4096d);
            if (sectors > table[1]) {
                table[0] = this.lastSector + 1;
                this.lastSector += sectors;
                this.locationTable.put(i, table);
            }
            this.randomAccessFile.seek((long) table[0] << 12);
            byte[] bytes = new byte[sectors << 12];
            ByteBuffer buffer1 = ByteBuffer.wrap(bytes);
            buffer1.put(chunk);
            this.randomAccessFile.write(buffer1.array());
        }
        this.writeLocationTable();
        int n = this.cleanGarbage();
        this.writeLocationTable();
        return n;
    }

    @Override
    protected void loadLocationTable() throws IOException {
        this.randomAccessFile.seek(0);
        this.lastSector = 1;
        int[] data = new int[1024 * 2]; //1024 records * 2 times
        for (int i = 0; i < 1024 * 2; i++) {
            data[i] = this.randomAccessFile.readInt();
        }
        for (int i = 0; i < 1024; ++i) {
            int index = data[i];
            this.locationTable.put(i, new Integer[]{index >> 8, index & 0xff, data[1024 + i]});
            int value = this.locationTable.get(i)[0] + this.locationTable.get(i)[1] - 1;
            if (value > this.lastSector) {
                this.lastSector = value;
            }
        }
    }

    private void writeLocationTable() throws IOException {
        this.randomAccessFile.seek(0);
        for (int i = 0; i < 1024; ++i) {
            Integer[] array = this.locationTable.get(i);
            this.randomAccessFile.writeInt((array[0] << 8) | array[1]);
        }
        for (int i = 0; i < 1024; ++i) {
            Integer[] array = this.locationTable.get(i);
            this.randomAccessFile.writeInt(array[2]);
        }
    }

    private int cleanGarbage() throws IOException {
        Map<Integer, Integer> sectors = new TreeMap<>();
        for (Map.Entry entry : this.locationTable.entrySet()) {
            Integer index = (Integer) entry.getKey();
            Integer[] data = (Integer[]) entry.getValue();
            if (data[0] == 0 || data[1] == 0) {
                this.locationTable.put(index, new Integer[]{0, 0, 0});
                continue;
            }
            sectors.put(data[0], index);
        }

        if (sectors.size() == (this.lastSector - 2)) {
            return 0;
        }
        int shift = 0;
        int lastSector = 1;

        this.randomAccessFile.seek(8192);
        int s = 2;
        for (int sector : sectors.keySet()) {
            s = sector;
            int index = sectors.get(sector);
            if ((sector - lastSector) > 1) {
                shift += sector - lastSector - 1;
            }
            if (shift > 0) {
                this.randomAccessFile.seek((long) sector << 12);
                byte[] old = new byte[4096];
                this.randomAccessFile.read(old);
                this.randomAccessFile.seek(((long) sector - shift) << 12);
                this.randomAccessFile.write(old);
            }
            Integer[] v = this.locationTable.get(index);
            v[0] -= shift;
            this.locationTable.put(index, v);
            this.lastSector = sector;
        }
        this.randomAccessFile.setLength((long) (s + 1) << 12);
        return shift;
    }

    @Override
    protected void writeLocationIndex(int index) throws IOException {
        Integer[] array = this.locationTable.get(index);
        this.randomAccessFile.seek((long) index << 2);
        this.randomAccessFile.writeInt((array[0] << 8) | array[1]);
        this.randomAccessFile.seek(4096 + ((long) index << 2));
        this.randomAccessFile.writeInt(array[2]);
    }

    @Override
    protected void createBlank() throws IOException {
        this.randomAccessFile.seek(0);
        this.randomAccessFile.setLength(0);
        this.lastSector = 1;
        int time = (int) (System.currentTimeMillis() / 1000d);
        for (int i = 0; i < 1024; ++i) {
            this.locationTable.put(i, new Integer[]{0, 0, time});
            this.randomAccessFile.writeInt(0);
        }
        for (int i = 0; i < 1024; ++i) {
            this.randomAccessFile.writeInt(time);
        }
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public int getZ() {
        return z;
    }

    /**
     * 转换 4096 长度的方块数组 (Blocks)
     */
    private static byte[] convertBlockArray(byte[] src, boolean xzyToYzx) {
        if (src == null || src.length != 4096) return src;
        byte[] dst = new byte[4096];
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 16; y++) {
                    int xzyIndex = (x << 8) | (z << 4) | y;
                    int yzxIndex = (y << 8) | (z << 4) | x;
                    if (xzyToYzx) {
                        dst[yzxIndex] = src[xzyIndex];
                    } else {
                        dst[xzyIndex] = src[yzxIndex];
                    }
                }
            }
        }
        return dst;
    }

    /**
     * 转换 2048 长度的半字节数组 (Data, SkyLight, BlockLight)
     */
    private static byte[] convertNibbleArray(byte[] src, boolean xzyToYzx) {
        if (src == null || src.length != 2048) return src;
        byte[] dst = new byte[2048];
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 0; y < 16; y++) {
                    int xzyBlockIndex = (x << 8) | (z << 4) | y;
                    int yzxBlockIndex = (y << 8) | (z << 4) | x;

                    int srcBlockIndex = xzyToYzx ? xzyBlockIndex : yzxBlockIndex;
                    int dstBlockIndex = xzyToYzx ? yzxBlockIndex : xzyBlockIndex;

                    int srcByteIndex = srcBlockIndex >> 1;
                    int dstByteIndex = dstBlockIndex >> 1;

                    boolean srcHigh = (srcBlockIndex & 1) != 0;
                    boolean dstHigh = (dstBlockIndex & 1) != 0;

                    int val = (src[srcByteIndex] >> (srcHigh ? 4 : 0)) & 0x0F;

                    if (dstHigh) {
                        dst[dstByteIndex] = (byte) ((dst[dstByteIndex] & 0x0F) | (val << 4));
                    } else {
                        dst[dstByteIndex] = (byte) ((dst[dstByteIndex] & 0xF0) | val);
                    }
                }
            }
        }
        return dst;
    }
}
