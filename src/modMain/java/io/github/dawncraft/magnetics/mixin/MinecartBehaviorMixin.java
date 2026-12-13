package io.github.dawncraft.magnetics.mixin;

import io.github.dawncraft.magnetics.block.MagnetRailBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.OldMinecartBehavior;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({OldMinecartBehavior.class, NewMinecartBehavior.class})
public abstract class MinecartBehaviorMixin extends MinecartBehavior {
    protected MinecartBehaviorMixin(AbstractMinecart minecart) {
        super(minecart);
    }

    @Inject(method = "getMaxSpeed(Lnet/minecraft/server/level/ServerLevel;)D", at = @At("HEAD"), cancellable = true)
    private void magnetics$getMaxSpeed(ServerLevel level, CallbackInfoReturnable<Double> cir) {
        BlockPos railPos = this.minecart.getCurrentBlockPosOrRailBelow();
        if (level.getBlockState(railPos).getBlock() instanceof MagnetRailBlock) {
            cir.setReturnValue(MagnetRailBlock.MAX_SPEED * (this.minecart.isInWater() ? 0.5 : 1.0));
        }
    }

    @Inject(method = "moveAlongTrack(Lnet/minecraft/server/level/ServerLevel;)V", at = @At("TAIL"))
    private void magnetics$boostOnMagnetRail(ServerLevel level, CallbackInfo ci) {
        BlockPos railPos = this.minecart.getCurrentBlockPosOrRailBelow();
        if (level.getBlockState(railPos).getBlock() instanceof MagnetRailBlock) {
            MagnetRailBlock.boostMinecart(this.minecart);
        }
    }
}
