package com.custom.blockdisguise;

import com.custom.blockdisguise.data.DisguiseSavedData;
import com.custom.blockdisguise.item.DisguiserItem;
import com.custom.blockdisguise.network.ModNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(BlockDisguiseMod.MOD_ID)
public class BlockDisguiseMod {
    public static final String MOD_ID = "blockdisguise";

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<Item> DISGUISER = ITEMS.register("disguiser",
            () -> new DisguiserItem(new Item.Properties().stacksTo(1)));

    public BlockDisguiseMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modEventBus);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::addCreative);

        MinecraftForge.EVENT_BUS.addListener(this::onBlockBreak);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerJoin);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerChangedDimension);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, this::onRightClickBlock);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetworking::register);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(DISGUISER);
        }
    }

    private void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof DisguiserItem)) {
            return;
        }

        // Let Shift+Right-Click handle copying or clearing disguises normally
        if (event.getEntity().isShiftKeyDown()) {
            return;
        }

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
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
                    level.holderLookup(Registries.BLOCK),
                    tag.getCompound("CopiedState")
            );
            DisguiseSavedData data = DisguiseSavedData.get(serverLevel);
            data.setDisguise(pos, copiedState);
            ModNetworking.sendDisguiseUpdate(serverLevel, pos, copiedState);
            event.getEntity().displayClientMessage(Component.literal("Applied block disguise!"), true);
        }

        // Cancel the interaction so Crafting Tables, Chests, and Hologram Projectors don't open their GUI
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            BlockPos pos = event.getPos();
            DisguiseSavedData data = DisguiseSavedData.get(serverLevel);
            if (data.removeDisguise(pos)) {
                ModNetworking.sendDisguiseUpdate(serverLevel, pos, null);
            }
        }
    }

    private void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.level() instanceof ServerLevel serverLevel) {
            DisguiseSavedData.get(serverLevel).syncAllToPlayer(player);
        }
    }

    private void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.level() instanceof ServerLevel serverLevel) {
            DisguiseSavedData.get(serverLevel).syncAllToPlayer(player);
        }
    }
}
