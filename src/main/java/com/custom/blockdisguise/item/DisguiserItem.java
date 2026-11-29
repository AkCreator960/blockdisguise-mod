package com.custom.blockdisguise.item;

import com.custom.blockdisguise.data.DisguiseSavedData;
import com.custom.blockdisguise.network.ModNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DisguiserItem extends Item {
    private static final String TAG_COPIED_STATE = "CopiedBlockState";

    public DisguiserItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();

        if (player == null) return InteractionResult.PASS;

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        DisguiseSavedData data = DisguiseSavedData.get(serverLevel);

        if (player.isShiftKeyDown()) {
            // If target already has a disguise, Shift+Right-Click clears it
            if (data.getDisguise(pos) != null) {
                data.removeDisguise(pos);
                ModNetworking.sendDisguiseUpdate(serverLevel, pos, null);
                level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0f, 0.8f);
                player.displayClientMessage(Component.translatable("message.blockdisguise.cleared").withStyle(ChatFormatting.YELLOW), true);
                return InteractionResult.SUCCESS;
            }

            // Otherwise copy the clicked block's BlockState
            BlockState clickedState = level.getBlockState(pos);
            if (clickedState.getRenderShape() != RenderShape.MODEL) {
                return InteractionResult.FAIL;
            }

            CompoundTag tag = stack.getOrCreateTag();
            tag.put(TAG_COPIED_STATE, NbtUtils.writeBlockState(clickedState));
            level.playSound(null, pos, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.8f, 1.2f);
            player.displayClientMessage(
                    Component.translatable("message.blockdisguise.copied", clickedState.getBlock().getName())
                            .withStyle(ChatFormatting.GREEN),
                    true
            );
            return InteractionResult.SUCCESS;
        } else {
            // Apply copied BlockState to target block
            CompoundTag tag = stack.getTag();
            if (tag == null || !tag.contains(TAG_COPIED_STATE)) {
                player.displayClientMessage(Component.translatable("message.blockdisguise.empty").withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }

            BlockState copiedState = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound(TAG_COPIED_STATE));
            if (copiedState.isAir()) {
                return InteractionResult.FAIL;
            }

            data.setDisguise(pos, copiedState);
            ModNetworking.sendDisguiseUpdate(serverLevel, pos, copiedState);
            level.playSound(null, pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 1.0f, 1.0f);
            player.displayClientMessage(Component.translatable("message.blockdisguise.applied").withStyle(ChatFormatting.AQUA), true);
            return InteractionResult.SUCCESS;
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.blockdisguise.instructions").withStyle(ChatFormatting.GRAY));
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains(TAG_COPIED_STATE)) {
            BlockState state = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound(TAG_COPIED_STATE));
            tooltip.add(Component.translatable("tooltip.blockdisguise.copied", state.getBlock().getName()).withStyle(ChatFormatting.GREEN));
        }
    }
}
