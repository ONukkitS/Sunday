package cn.nukkit.block;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemTool;
import cn.nukkit.level.Level;
import cn.nukkit.math.BlockFace;

/**
 * Created by CreeperFace on 2.6.2017.
 */
public class BlockConcretePowder extends BlockFallable {
    private static final String[] CONCRETE_POWDER_NAMES = {
            "White Concrete Powder",       // 0
            "Orange Concrete Powder",      // 1
            "Magenta Concrete Powder",     // 2
            "Light Blue Concrete Powder",  // 3
            "Yellow Concrete Powder",      // 4
            "Lime Concrete Powder",        // 5
            "Pink Concrete Powder",        // 6
            "Gray Concrete Powder",        // 7
            "Silver Concrete Powder",      // 8
            "Cyan Concrete Powder",        // 9
            "Purple Concrete Powder",      // 10
            "Blue Concrete Powder",        // 11
            "Brown Concrete Powder",       // 12
            "Green Concrete Powder",       // 13
            "Red Concrete Powder",         // 14
            "Black Concrete Powder"        // 15
    };

    public BlockConcretePowder() {
        this(0);
    }

    public BlockConcretePowder(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return CONCRETE_POWDER;
    }

    @Override
    public String getName() {
        return CONCRETE_POWDER_NAMES[getDamage() & 0x0f];
    }

    @Override
    public double getResistance() {
        return 2.5;
    }

    @Override
    public double getHardness() {
        return 0.5;
    }

    @Override
    public int getToolType() {
        return ItemTool.TYPE_SHOVEL;
    }

    // 实现混凝土粉末遇水变混凝土
    @Override
    public int onUpdate(int type) {
        if (type == Level.BLOCK_UPDATE_NORMAL) {
            super.onUpdate(Level.BLOCK_UPDATE_NORMAL);

            for (int side = 1; side <= 5; side++) {
                Block block = this.getSide(BlockFace.fromIndex(side));
                if (block.getId() == Block.WATER || block.getId() == Block.STILL_WATER) {
                    this.level.setBlock(this, Block.get(Block.CONCRETE, this.getDamage()), true, true);
                }
            }

            return Level.BLOCK_UPDATE_NORMAL;
        }
        return 0;
    }

    @Override
    public boolean place(Item item, Block block, Block target, BlockFace face, double fx, double fy, double fz, Player player) {
        boolean concrete = false;

        for (int side = 1; side <= 5; side++) {
            block = this.getSide(BlockFace.fromIndex(side));
            if (block.getId() == Block.WATER || block.getId() == Block.STILL_WATER) {
                concrete = true;
                break;
            }
        }

        if (concrete) {
            this.level.setBlock(this, Block.get(Block.CONCRETE, this.getDamage()), true, true);
        } else {
            this.level.setBlock(this, this, true, true);
        }

        return true;
    }

}
