package com.github.elwood612.gufyblocks.mixins;

import com.github.elwood612.gufyblocks.GufyRegistry;
import com.github.elwood612.gufyblocks.util.GufyUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FireChargeItem.class, priority = 1001)
public abstract class FireChargeItemMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void injected_useOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> callback) {
        // Injects this at head of useOn method: if transformer FIRE_CHARGE returns a value, we exit here,
        // otherwise the vanilla method continues unimpeded
        Level mixinLevel = context.getLevel();
        Player mixinPlayer = context.getPlayer();
        BlockPos mixinPos = context.getClickedPos();
        BlockState mixinState = mixinLevel.getBlockState(mixinPos);

        Holder<BlockTransformer> transformer = context.getLevel()
                .registryAccess()
                .lookupOrThrow(Registries.BLOCK_TRANSFORMER)
                .getOrThrow(GufyRegistry.FIRE_CHARGE);

        InteractionResult result = transformer.value().transformBlock(context, transformer);
        if (result != InteractionResult.PASS) {
            if (mixinLevel.isClientSide()) {
                ParticleUtils.spawnParticlesOnBlockFaces(mixinLevel, mixinPos, ParticleTypes.LAVA, UniformInt.of(2, 3));
                ParticleUtils.spawnParticlesOnBlockFaces(mixinLevel, mixinPos, new BlockParticleOption(ParticleTypes.BLOCK, mixinState), UniformInt.of(3, 5));
            }
            if (mixinLevel instanceof ServerLevel serverLevel && mixinPlayer instanceof ServerPlayer serverPlayer) {
                GufyUtil.awardAdvancement(serverLevel, serverPlayer, "make_cracked");
            }
            callback.setReturnValue(result);
        }
    }
}
