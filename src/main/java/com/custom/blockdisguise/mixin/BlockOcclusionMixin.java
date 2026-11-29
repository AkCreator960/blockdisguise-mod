package com.custom.blockdisguise.mixin;

import com.custom.blockdisguise.client.ClientDisguiseCache;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockOcclusionMixin {

    @Unique
    private static final ThreadLocal<Boolean> blockdisguise$IN_QUERY = ThreadLocal.withInitial(() -> false);

    @Unique
    private static BlockState blockdisguise$getSafeDisguise(BlockPos pos) {
        if (pos == null || pos.equals(BlockPos.ZERO) || blockdisguise$IN_QUERY.get()) {
            return null;
        }
        if (FMLEnvironment.dist == Dist.CLIENT) {
            return ClientDisguiseCache.getDisguise(pos);
        }
        return null;
    }

    @Inject(method = "isSolidRender", at = @At("HEAD"), cancellable = true)
    private void onIsSolidRender(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockState disguise = blockdisguise$getSafeDisguise(pos);
        if (disguise != null) {
            blockdisguise$IN_QUERY.set(true);
            try {
                cir.setReturnValue(disguise.isSolidRender(level, pos));
            } finally {
                blockdisguise$IN_QUERY.set(false);
            }
        }
    }

    @Inject(method = "getOcclusionShape", at = @At("HEAD"), cancellable = true)
    private void onGetOcclusionShape(BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
        BlockState disguise = blockdisguise$getSafeDisguise(pos);
        if (disguise != null) {
            blockdisguise$IN_QUERY.set(true);
            try {
                cir.setReturnValue(disguise.getOcclusionShape(level, pos));
            } finally {
                blockdisguise$IN_QUERY.set(false);
            }
        }
    }
}
