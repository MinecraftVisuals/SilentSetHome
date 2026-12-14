package com.example.silentsethome.mixin;

import com.example.silentsethome.SilentSethome;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ActionBarMixin {

    @Inject(method = "onOverlayMessage", at = @At("HEAD"), cancellable = true)
    private void silentsethome$hideHomeSet(OverlayMessageS2CPacket packet, CallbackInfo ci) {
        if (SilentSethome.shouldHide(packet.text())) {
            ci.cancel();
        }
    }
}
