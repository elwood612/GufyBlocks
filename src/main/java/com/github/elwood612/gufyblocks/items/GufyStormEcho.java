package com.github.elwood612.gufyblocks.items;

import com.github.elwood612.gufyblocks.util.GufyUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.predicates.entity.EntityTypePredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class GufyStormEcho extends Item
{
    public GufyStormEcho(Item.Properties properties) { super(properties); }

    @NotNull
    @Override
    public InteractionResult use(Level level, Player player, @NotNull InteractionHand handIn) {
        BlockPos position = player.getOnPos();
        ItemStack itemstack = player.getItemInHand(handIn);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            player.swing(handIn, SwingAnimation.DEFAULT, true);

            if (level.dimension() != Level.OVERWORLD) {
                serverPlayer.sendSystemMessage(Component.translatable("message.gufyblocks.weather_dimension"));
                level.playSound((Player) null, position, SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.5f, 0.4f);
                return InteractionResult.FAIL;
            }
            if (!level.canSeeSky(position.above())) {
                serverPlayer.sendSystemMessage(Component.translatable("message.gufyblocks.weather_outdoors"));
                level.playSound((Player) null, position, SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.5f, 0.4f);
                return InteractionResult.FAIL;
            }

            if (!player.getAbilities().instabuild) {
                itemstack.consume(1, player);
                GufyUtil.awardAdvancement(serverLevel, serverPlayer, "use_echo");
            }

            GufyUtil.execute("weather thunder 6000", serverLevel, position, player);
            level.getServer().getPlayerList().broadcastSystemMessage(Component.translatable("message.gufyblocks.server_thunder"), true);

            level.explode(null, // no entity source
                    position.getX() + 0.5,
                    position.getY() + 2,
                    position.getZ() + 0.5,
                    0.8f,
                    false,
                    Level.ExplosionInteraction.NONE
            );

//            LightningBolt lightning = EntityTypes.LIGHTNING_BOLT.create(serverLevel, EntitySpawnReason.COMMAND);
//            if (lightning != null) {
//                lightning.moveOrInterpolateTo(PositionPath.of(player.position()));
//                serverLevel.addFreshEntity(lightning);
//            }

            level.playSound((Player) null, position, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.NEUTRAL);
            level.playSound((Player) null, position, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.NEUTRAL);

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
