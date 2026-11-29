package com.custom.blockdisguise.mixin;

import com.custom.blockdisguise.client.ClientDisguiseCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public abstract class BlockOcclusionMixin {

    @Unique
    private static final ThreadLocal<Boolean> blockdisguise$IN_FACE_CHECK = ThreadLocal.withInitial(() -> false);

    @Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
    private static void onShouldRenderFace(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction face,
            BlockPos neighborPos,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (blockdisguise$IN_FACE_CHECK.get() || neighborPos == null) {
            return;
        }

        // Check if the neighboring block blocking this face has a disguise
        BlockState neighborDisguise = ClientDisguiseCache.getDisguise(neighborPos);
        if (neighborDisguise != null) {
            // If the disguise is a non-full or custom 3D model (like a desk/computer), always render the touching face
            if (!neighborDisguise.canOcclude() || !neighborDisguise.isCollisionShapeFullBlock(level, neighborPos)) {
                cir.setReturnValue(true);
            }
        }
    }
}
