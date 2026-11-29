package com.custom.blockdisguise.network;

import com.custom.blockdisguise.BlockDisguiseMod;
import com.custom.blockdisguise.client.ClientDisguiseCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class ModNetworking {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(BlockDisguiseMod.MOD_ID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, SingleDisguisePacket.class,
                SingleDisguisePacket::encode, SingleDisguisePacket::decode, SingleDisguisePacket::handle);
        CHANNEL.registerMessage(id++, FullSyncDisguisePacket.class,
                FullSyncDisguisePacket::encode, FullSyncDisguisePacket::decode, FullSyncDisguisePacket::handle);
    }

    public static void sendDisguiseUpdate(ServerLevel level, BlockPos pos, BlockState state) {
        CHANNEL.send(PacketDistributor.DIMENSION.with(level::dimension), new SingleDisguisePacket(pos, state));
    }

    public static void sendFullSyncToPlayer(ServerPlayer player, Map<BlockPos, BlockState> map) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new FullSyncDisguisePacket(map));
    }

    public static class SingleDisguisePacket {
        private final BlockPos pos;
        private final BlockState state;

        public SingleDisguisePacket(BlockPos pos, BlockState state) {
            this.pos = pos;
            this.state = state;
        }

        public static void encode(SingleDisguisePacket msg, FriendlyByteBuf buf) {
            buf.writeBlockPos(msg.pos);
            buf.writeBoolean(msg.state != null);
            if (msg.state != null) {
                buf.writeNbt(NbtUtils.writeBlockState(msg.state));
            }
        }

        public static SingleDisguisePacket decode(FriendlyByteBuf buf) {
            BlockPos pos = buf.readBlockPos();
            BlockState state = null;
            if (buf.readBoolean()) {
                CompoundTag tag = buf.readNbt();
                if (tag != null) {
                    state = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag);
                }
            }
            return new SingleDisguisePacket(pos, state);
        }

        public static void handle(SingleDisguisePacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientDisguiseCache.updateDisguise(msg.pos, msg.state))
            );
            ctx.get().setPacketHandled(true);
        }
    }

    public static class FullSyncDisguisePacket {
        private final Map<BlockPos, BlockState> map;

        public FullSyncDisguisePacket(Map<BlockPos, BlockState> map) {
            this.map = map;
        }

        public static void encode(FullSyncDisguisePacket msg, FriendlyByteBuf buf) {
            CompoundTag root = new CompoundTag();
            ListTag list = new ListTag();
            for (Map.Entry<BlockPos, BlockState> entry : msg.map.entrySet()) {
                CompoundTag tag = new CompoundTag();
                tag.put("Pos", NbtUtils.writeBlockPos(entry.getKey()));
                tag.put("State", NbtUtils.writeBlockState(entry.getValue()));
                list.add(tag);
            }
            root.put("List", list);
            buf.writeNbt(root);
        }

        public static FullSyncDisguisePacket decode(FriendlyByteBuf buf) {
            Map<BlockPos, BlockState> map = new HashMap<>();
            CompoundTag root = buf.readNbt();
            if (root != null) {
                ListTag list = root.getList("List", Tag.TAG_COMPOUND);
                for (int i = 0; i < list.size(); i++) {
                    CompoundTag entry = list.getCompound(i);
                    BlockPos pos = NbtUtils.readBlockPos(entry.getCompound("Pos"));
                    BlockState state = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), entry.getCompound("State"));
                    if (!state.isAir()) {
                        map.put(pos, state);
                    }
                }
            }
            return new FullSyncDisguisePacket(map);
        }

        public static void handle(FullSyncDisguisePacket msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientDisguiseCache.setAll(msg.map))
            );
            ctx.get().setPacketHandled(true);
        }
    }
}
