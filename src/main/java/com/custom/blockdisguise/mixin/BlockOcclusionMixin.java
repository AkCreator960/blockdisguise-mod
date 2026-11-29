package com.custom.blockdisguise.mixin;

import com.custom.blockdisguise.client.ClientDisguiseCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockOcclusionMixin {

    private static BlockState blockdisguise$getClientDisguise(BlockPos pos) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            return ClientDisguiseCache.getDisguise(pos);
        }
        return null;
    }

    @Inject(method = "isSolidRender", at = @At("HEAD"), cancellable = true)
    private void onIsSolidRender(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockState disguise = blockdisguise$getClientDisguise(pos);
        if (disguise != null) {
            cir.setReturnValue(disguise.isSolidRender(level, pos));
        }
    }

    @Inject(method = "getOcclusionShape", at = @At("HEAD"), cancellable = true)
    private void onGetOcclusionShape(BlockGetter level, BlockPos pos, CallbackInfoReturnable<VoxelShape> cir) {
        BlockState disguise = blockdisguise$getClientDisguise(pos);
        if (disguise != null) {
            cir.setReturnValue(disguise.getOcclusionShape(level, pos));
        }
    }

    @Inject(method = "getFaceOcclusionShape", at = @At("HEAD"), cancellable = true)
    private void onGetFaceOcclusionShape(BlockGetter level, BlockPos pos, Direction direction, CallbackInfoReturnable<VoxelShape> cir) {
        BlockState disguise = blockdisguise$getClientDisguise(pos);
        if (disguise != null) {
            cir.setReturnValue(disguise.getFaceOcclusionShape(level, pos, direction));
        }
    }

    @Inject(method = "propagatesSkylightDown", at = @At("HEAD"), cancellable = true)
    private void onPropagatesSkylightDown(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        BlockState disguise = blockdisguise$getClientDisguise(pos);
        if (disguise != null) {
            cir.setReturnValue(disguise.propagatesSkylightDown(level, pos));
        }
    }
}
