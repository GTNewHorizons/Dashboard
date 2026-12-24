package com.gtnewhorizons.dashboard.mixins.late.thaumcraft;

import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import thaumcraft.common.lib.WarpEvents;

/** Calls Thaumcraft's private sum of warp from held item, armor and Baubles, for the warp_equipped tag. */
@Mixin(value = WarpEvents.class, remap = false)
public interface WarpEventsInvoker {

    @Invoker("getWarpFromGear")
    static int dashboard$getWarpFromGear(EntityPlayer player) {
        throw new AssertionError();
    }
}
