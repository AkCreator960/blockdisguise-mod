package com.custom.blockdisguise.data;

import com.custom.blockdisguise.network.ModNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

public class DisguiseSavedData extends SavedData {
    private static final String DATA_NAME = "blockdisguise_data";
    private final Map<BlockPos, BlockState> disguises = new HashMap<>();

    public static DisguiseSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                DisguiseSavedData::load,
                DisguiseSavedData::new,
                DATA_NAME
        );
    }

    public void setDisguise(BlockPos pos, BlockState state) {
        disguises.put(pos.immutable(), state);
        setDirty();
    }

    public boolean removeDisguise(BlockPos pos) {
        if (disguises.remove(pos) != null) {
            setDirty();
            return true;
        }
        return false;
    }

    public BlockState getDisguise(BlockPos pos) {
        return disguises.get(pos);
    }

    public void syncAllToPlayer(ServerPlayer player) {
        ModNetworking.sendFullSyncToPlayer(player, disguises);
    }

    public static DisguiseSavedData load(CompoundTag tag) {
        DisguiseSavedData data = new DisguiseSavedData();
        ListTag list = tag.getList("Disguises", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            BlockPos pos = NbtUtils.readBlockPos(entry.getCompound("Pos"));
            BlockState state = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), entry.getCompound("State"));
            if (!state.isAir()) {
                data.disguises.put(pos, state);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<BlockPos, BlockState> entry : disguises.entrySet()) {
            CompoundTag item = new CompoundTag();
            item.put("Pos", NbtUtils.writeBlockPos(entry.getKey()));
            item.put("State", NbtUtils.writeBlockState(entry.getValue()));
            list.add(item);
        }
        tag.put("Disguises", list);
        return tag;
    }
}
