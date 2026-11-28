package com.gtnewhorizons.dashboard.mixins.early;

import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.gtnewhorizons.dashboard.client.StatusEffects;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Tells the status effects about each effect the server gives the player, to spot the ones kept topped up. */
@Mixin(NetHandlerPlayClient.class)
public class MixinNetHandlerPlayClient_StatusEffects {

    /** Before it is added, so the effect still has its old time left. */
    @WrapOperation(
        method = "handleEntityEffect",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;addPotionEffect(Lnet/minecraft/potion/PotionEffect;)V"))
    private void dashboard$countTopUps(EntityLivingBase entity, PotionEffect effect, Operation<Void> original) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (entity == player) {
            StatusEffects.onEffectReceived(player, effect);
        }
        original.call(entity, effect);
    }
}
