package cn.nukkit.block;

import cn.nukkit.item.Item;
import cn.nukkit.item.ItemTool;

/**
 * Created by CreeperFace on 2.6.2017.
 */
public class BlockConcrete extends BlockSolid {
    private static final String[] CONCRETE_NAMES = {
            "White Concrete",       // 0
            "Orange Concrete",      // 1
            "Magenta Concrete",     // 2
            "Light Blue Concrete",  // 3
            "Yellow Concrete",      // 4
            "Lime Concrete",        // 5
            "Pink Concrete",        // 6
            "Gray Concrete",        // 7
            "Silver Concrete",      // 8
            "Cyan Concrete",        // 9
            "Purple Concrete",      // 10
            "Blue Concrete",        // 11
            "Brown Concrete",       // 12
            "Green Concrete",       // 13
            "Red Concrete",         // 14
            "Black Concrete"        // 15
    };

    public BlockConcrete() {
        this(0);
    }

    public BlockConcrete(int meta) {
        super(meta);
    }

    @Override
    public int getId() {
        return CONCRETE;
    }

    @Override
    public double getResistance() {
        return 9;
    }

    @Override
    public double getHardness() {
        return 1.8;
    }

    @Override
    public String getName() {
        return CONCRETE_NAMES[getDamage() & 0x0f];
    }

    @Override
    public int getToolType() {
        return ItemTool.TYPE_PICKAXE;
    }

    /*@Override
    public Item[] getDrops(Item item) {
        return item.getTier() >= ItemTool.TIER_WOODEN ? new Item[]{toItem()} : new Item[0];
    }*/
}
