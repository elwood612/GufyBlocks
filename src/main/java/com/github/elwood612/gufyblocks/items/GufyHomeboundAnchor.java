package com.github.elwood612.gufyblocks.items;

import com.github.elwood612.gufyblocks.util.GufyUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class GufyHomeboundAnchor extends Item
{
    public GufyHomeboundAnchor(Item.Properties properties) { super(properties); }

    @NotNull
    @Override
    public InteractionResult use(Level level, Player player, @NotNull InteractionHand handIn) {
        BlockPos position = player.blockPosition();
        ItemStack itemstack = player.getItemInHand(handIn);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            player.swing(handIn, SwingAnimation.DEFAULT, true);

            TeleportTransition spawnData = serverPlayer.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING);
            Vec3 spawnPos = spawnData.position();

            if (!spawnData.newLevel().dimension().equals(level.dimension())) {
                serverPlayer.sendSystemMessage(Component.translatable("message.gufyblocks.homebound_dimension"));
                player.level().playSound((Player) null, position, SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.5f, 0.4f);
                return InteractionResult.FAIL;
            }

            player.teleportTo(spawnPos.x + 0.5, spawnPos.y, spawnPos.z + 0.5);

            if (!player.getAbilities().instabuild) {
                itemstack.shrink(1);
                GufyUtil.awardAdvancement(serverLevel, serverPlayer, "use_homebound_crystal");
            }

            player.level().playSound((Player) null, player.blockPosition(), SoundEvents.AMETHYST_CLUSTER.breakSound().get(), SoundSource.NEUTRAL);
            player.level().playSound((Player) null, spawnPos.x, spawnPos.y, spawnPos.z, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.5F, 0.4F);

            ((ServerLevel) player.level()).sendParticles(
                    ParticleTypes.PORTAL,
                    spawnPos.x, spawnPos.y, spawnPos.z,
                    32,
                    0.5, 0.5, 0.5,
                    0.1
            );
           return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }

//    private TeleportTransition getPlayerSpawn(ServerPlayer player, ServerLevel level) {
//        ServerPlayer.RespawnConfig config = player.getRespawnConfig();
//
//        if (config != null) {
//            LevelData.RespawnData data = config.respawnData();
//            GlobalPos spawn = data.globalPos();
//
//            ServerLevel spawnLevel = level.getServer().getLevel(spawn.dimension());
//
//            if (spawnLevel != null) {
//                var playerSpawn = player.findRespawnPositionAndUseSpawnBlock(false, TeleportTransition.DO_NOTHING);
//                return playerSpawn;
//            }
//        }
//
//        return TeleportTransition.;
//    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

}
