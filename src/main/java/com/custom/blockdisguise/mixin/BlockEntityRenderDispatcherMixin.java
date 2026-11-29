package com.custom.blockdisguise.mixin;

import com.custom.blockdisguise.client.ClientDisguiseCache;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityRenderDispatcherMixin {

    @Inject(
            method = "render",
            at = @At("HEAD"),
            cancellable = true
    )
    private <E extends BlockEntity> void blockdisguise$hideOriginalBlockEntityModel(
            E blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            CallbackInfo ci
    ) {
        // Note: For Armourer's Workshop Hologram Projector, if hiding the BlockEntityRenderer
        // also hides the projected hologram itself, remove this Mixin from blockdisguise.mixins.json
        // so only the base block mesh is replaced while the hologram continues rendering!
        if (ClientDisguiseCache.getDisguise(blockEntity.getBlockPos()) != null) {
            ci.cancel();
        }
    }
}
