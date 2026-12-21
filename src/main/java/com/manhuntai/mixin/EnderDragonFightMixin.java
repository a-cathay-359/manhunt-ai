package com.manhuntai.mixin;

import com.manhuntai.game.ManhuntManager;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.EnderDragonFight;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragonFight.class)
public abstract class EnderDragonFightMixin {
    @Shadow @Final private ServerWorld world;

    @Inject(method = "dragonKilled", at = @At("TAIL"))
    private void manhuntai$onDragonKilled(EnderDragonEntity dragon, CallbackInfo ci) {
        if (this.world != null && this.world.getServer() != null) {
            ManhuntManager.getInstance().onEnderDragonDefeated(this.world.getServer());
        }
    }
}
