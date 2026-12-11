package com.github.elwood612.gufyblocks.blocks.blockUtil;

import com.google.common.base.Suppliers;
import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

import static com.github.elwood612.gufyblocks.util.GufyUtil.getGufyBlock;

public interface GufyFrameable {
    Supplier<BiMap<Block, Block>> FRAMEABLES = Suppliers.memoize(() -> {

        ImmutableBiMap.Builder<Block, Block> builder = ImmutableBiMap.builder();

        // FRAMED TERRACOTTA
        for (GufyWoods woodType : GufyWoods.values()) {
            String block = woodType + "_framed_terracotta";

            builder.put(getGufyBlock(block), getGufyBlock(block + "_left"));
            builder.put(getGufyBlock(block + "_left"), getGufyBlock(block + "_right"));
            builder.put(getGufyBlock(block + "_right"), getGufyBlock(block + "_cross"));
            builder.put(getGufyBlock(block + "_cross"), getGufyBlock(block));

            for (GufyColors color : GufyColors.values()) {
                String colorBlock = woodType + "_framed_" + color.toString() + "_terracotta";

                builder.put(getGufyBlock(colorBlock), getGufyBlock(colorBlock + "_left"));
                builder.put(getGufyBlock(colorBlock + "_left"), getGufyBlock(colorBlock + "_right"));
                builder.put(getGufyBlock(colorBlock + "_right"), getGufyBlock(colorBlock + "_cross"));
                builder.put(getGufyBlock(colorBlock + "_cross"), getGufyBlock(colorBlock));
            }
        }

        return builder.build();
    });
}
