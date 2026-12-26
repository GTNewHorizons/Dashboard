package com.gtnewhorizons.dashboard.mixins.early;

import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.gtnewhorizons.dashboard.server.StayAwake;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Mixin(WorldServer.class)
public class MixinWorldServer_StayAwake {

    // Counting sheep. Where the answer is used, since sleep percentage mods can answer without checking the players
    @ModifyExpressionValue(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;areAllPlayersAsleep()Z"))
    private boolean dashboard$stayAwake(boolean allAsleep) {
        return allAsleep && StayAwake.canSkipNight((WorldServer) (Object) this);
    }
}
