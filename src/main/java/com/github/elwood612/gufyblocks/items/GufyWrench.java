package com.github.elwood612.gufyblocks.items;

import com.github.elwood612.gufyblocks.util.GufyScheduler;
import com.github.elwood612.gufyblocks.util.GufyUtil;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class GufyWrench extends Item {
    public GufyWrench(Item.Properties properties) { super(properties); }

    @NotNull
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack itemstack = context.getItemInHand();
        BlockPos blockpos = context.getClickedPos();
        BlockState blockstate = level.getBlockState(blockpos);
        Optional<BlockState> framedVersion = GufyUtil.getFramed(blockstate);
        Optional<BlockState> rotatedVersion = GufyUtil.getRotated(blockstate);
        Optional<BlockState> relevantVersion = null;
        BlockSoundSet soundType = level.getBlockState(blockpos).getSounds(level, blockpos, player);
        SoundEvent blockBreak = soundType.breakSound().get().value();

        if (playerHasShieldUseIntent(context)) {
            return InteractionResult.PASS;
        }
        if (framedVersion.isEmpty() && rotatedVersion.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer serverPlayer && level instanceof ServerLevel serverLevel) {
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, blockpos, itemstack);
            itemstack.hurtAndBreak(1, player, context.getHand().asEquipmentSlot());

            if (framedVersion.isPresent()) {
                relevantVersion = framedVersion;
                GufyUtil.awardAdvancement(serverLevel, serverPlayer, "change_framed");
                level.playSound(null, blockpos, SoundEvents.VILLAGER_WORK_TOOLSMITH, SoundSource.BLOCKS, 0.4F, 1.5f);
            }
            if (rotatedVersion.isPresent()) {
                relevantVersion = rotatedVersion;
                GufyUtil.awardAdvancement(serverLevel, serverPlayer, "rotate_block");
                for (int i = 0; i < 8; i++) {
                    final int tick = i;
                    GufyScheduler.schedule(serverLevel, tick, serverPlayer.getUUID(), () -> {
                        double progress = tick * (Math.PI / 8);
                        spawnRotationParticles(serverLevel, Vec3.atCenterOf(blockpos), progress);
                    });
                }
                level.playSound(null, blockpos, SoundEvents.SPYGLASS_USE, SoundSource.BLOCKS, 1.0F, 1f);
            }

            BlockState newBlock = Block.updateFromNeighbourShapes(relevantVersion.get(), level, blockpos);

            level.setBlock(blockpos, newBlock, Block.UPDATE_ALL_IMMEDIATE);
            level.gameEvent(GameEvent.BLOCK_CHANGE, blockpos, GameEvent.Context.of(player, newBlock));
            level.playSound(null, blockpos, blockBreak, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
            level.levelEvent(player, 2001, blockpos, Block.BLOCK_STATE_REGISTRY.getId(blockstate));
        }

        if (level.isClientSide() && framedVersion.isPresent())
            ParticleUtils.spawnParticlesOnBlockFaces(level, blockpos,
                    new BlockParticleOption(ParticleTypes.BLOCK, blockstate), UniformInt.of(3, 5));

        return InteractionResult.SUCCESS;
    }

    private boolean playerHasShieldUseIntent(UseOnContext context) {
        Player player = context.getPlayer();
        return context.getHand().equals(InteractionHand.MAIN_HAND)
                && player.getOffhandItem().is(Items.SHIELD) && !player.isSecondaryUseActive();
    }

    private static void spawnRotationParticles(ServerLevel level, Vec3 center, double progress) {
        double radius = 0.8;

        for (int i = 0; i < 2; i++) {
            double angle = (Math.PI * i) + progress;

            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;

            level.sendParticles(
                    ParticleTypes.CRIT,
                    x, center.y, z,
                    1,
                    0, 0, 0,
                    0
            );
        }
    }
}
