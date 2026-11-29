package com.custom.blockdisguise.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientDisguiseCache {
    private static final Map<BlockPos, BlockState> CLIENT_DISGUISES = new ConcurrentHashMap<>();

    public static BlockState getDisguise(BlockPos pos) {
        return CLIENT_DISGUISES.get(pos);
    }

    public static void updateDisguise(BlockPos pos, BlockState state) {
        if (state == null || state.isAir()) {
            CLIENT_DISGUISES.remove(pos);
        } else {
            CLIENT_DISGUISES.put(pos.immutable(), state);
        }
        triggerChunkRerender(pos);
    }

    public static void setAll(Map<BlockPos, BlockState> map) {
        CLIENT_DISGUISES.clear();
        CLIENT_DISGUISES.putAll(map);
        Minecraft mc = Minecraft.getInstance();
        if (mc.levelRenderer != null) {
            mc.levelRenderer.allChanged();
        }
    }

    private static void triggerChunkRerender(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.levelRenderer != null) {
            mc.level.sendBlockUpdated(pos, mc.level.getBlockState(pos), mc.level.getBlockState(pos), 8);
            mc.levelRenderer.setBlocksDirty(
                    pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1,
                    pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1
            );
        }
    }
}
