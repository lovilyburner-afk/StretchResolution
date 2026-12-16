package com.example.mystretch.mixin;

import com.example.mystretch.MyStretch;
// AUTO-IMPORTS
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Stretches the 3D view by changing the camera's horizontal scale. The game still
 * renders at your full screen resolution, so nothing gets blurry.
 */
@Mixin(Camera.class)
public class CameraMixin {
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void mystretch$apply(CameraRenderState state, float partialTick, CallbackInfo ci) {
        MyStretch.Config c = MyStretch.config;
        var window = Minecraft.getInstance().getWindow();
        if (!c.enabled || c.width <= 0 || c.height <= 0 || window.getHeight() <= 0) return;
        float screen = (float) window.getWidth() / window.getHeight();
        float wanted = (float) c.width / c.height;
        float factor = Math.max(0.25f, Math.min(4f, screen / wanted));
        state.projectionMatrix.m00(state.projectionMatrix.m00() * factor);
    }
}
