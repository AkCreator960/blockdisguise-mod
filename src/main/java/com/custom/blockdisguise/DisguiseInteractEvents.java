package com.example.blockdisguise;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class DisguiseInteractEvents {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof DisguiserItem)) {
            return;
        }

        Level level = event.getLevel();
        BlockPos pos = event.getPos();

        // Let normal Shift+Right-Click logic handle copying or clearing disguises
        if (event.getEntity().isShiftKeyDown()) {
            return;
        }

        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("CopiedState")) {
            if (!level.isClientSide) {
                event.getEntity().displayClientMessage(
                    Component.literal("Shift + Right-Click a block first to copy its texture!"), true
                );
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            return;
        }

        if (!level.isClientSide && level instanceof ServerLevel serverLevel) {
            BlockState copiedState = NbtUtils.readBlockState(
                level.holderLookup(net.minecraft.core.registries.Registries.BLOCK),
                tag.getCompound("CopiedState")
            );
            DisguiseSavedData data = DisguiseSavedData.get(serverLevel);
            data.setDisguise(pos, copiedState);
            ModNetworking.sendDisguiseUpdate(serverLevel, pos, copiedState);
            event.getEntity().displayClientMessage(Component.literal("Applied block disguise!"), true);
        }

        // Cancel the event so Crafting Tables, Chests, and Projectors don't open their GUI
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }
}
