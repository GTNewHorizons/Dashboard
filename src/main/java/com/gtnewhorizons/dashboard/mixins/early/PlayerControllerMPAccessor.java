package com.gtnewhorizons.dashboard.mixins.early;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.world.WorldSettings.GameType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerControllerMP.class)
public interface PlayerControllerMPAccessor {

    /** Your current game mode, which Minecraft keeps private. Can be an additional one from another mod. */
    @Accessor("currentGameType")
    GameType dashboard$getGameMode();
}
