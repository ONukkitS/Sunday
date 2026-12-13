package cn.nukkit.block;

import cn.nukkit.item.ItemTool;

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
}
