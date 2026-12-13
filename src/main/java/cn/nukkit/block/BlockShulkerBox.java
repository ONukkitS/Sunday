package cn.nukkit.block;

import cn.nukkit.item.ItemTool;

public class BlockShulkerBox extends BlockTransparent {

    public BlockShulkerBox() {
        this(0);
    }

    @Override
    public int getId() {
        return SHULKER_BOX;
    }

    public BlockShulkerBox(int meta) {
        super(meta);
    }

    @Override
    public String getName() {
        return "Shulker Box";
    }

    @Override
    public int getToolType() {
        return ItemTool.TYPE_PICKAXE;
    }

    @Override
    public double getHardness() {
        return 0.6;
    }

    @Override
    public double getResistance() {
        return 2;
    }

}
