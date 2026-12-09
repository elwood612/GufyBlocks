package com.github.elwood612.gufyblocks;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(value = GufyBlocks.MODID, dist = Dist.CLIENT)
public class GufyBlocksClient {
    public GufyBlocksClient(IEventBus modEventBus) {
        GufyRegistry.CONDITIONAL_ITEM_MODELS.register(modEventBus);
    }
}
