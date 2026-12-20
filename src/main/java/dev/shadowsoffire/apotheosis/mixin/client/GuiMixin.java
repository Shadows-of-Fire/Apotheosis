package dev.shadowsoffire.apotheosis.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.shadowsoffire.apotheosis.mobs.ApothMobEvents;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

@Mixin(value = Gui.class, remap = false)
public class GuiMixin {

    @Shadow
    private int overlayMessageTime;

    /**
     * Extends the time the invader spawn announcement stays on the action bar from 3 seconds to 8 seconds.
     * <p>
     * Every other action bar message keeps the vanilla duration.
     */
    @Inject(method = "setOverlayMessage", at = @At("TAIL"))
    private void apoth_extendBossSpawnMessage(Component component, boolean animateColor, CallbackInfo ci) {
        if (component != null && component.getContents() instanceof TranslatableContents contents && ApothMobEvents.BOSS_SPAWN_KEY.equals(contents.getKey())) {
            this.overlayMessageTime = 160;
        }
    }

}
