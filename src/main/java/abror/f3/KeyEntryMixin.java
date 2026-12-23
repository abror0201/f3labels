package abror.f3;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.gui.screens.options.controls.KeyBindsList$KeyEntry")
public abstract class KeyEntryMixin {
    @Shadow @Final private KeyMapping key;
    @Shadow @Final private Button changeButton;
    @Shadow private boolean hasCollision;

    private static boolean f3combo(KeyMapping k) {
        String n = k.getName();
        return n.startsWith("key.debug.") && !n.equals("key.debug.overlay") && !n.equals("key.debug.modifier");
    }

    @Inject(method = "refreshEntry", at = @At("TAIL"))
    private void f3labels$refresh(CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof KeyBindsScreen s && s.selectedKey == key) return;

        boolean debug = f3combo(key);
        if (!debug) {
            if (!hasCollision) return;
            for (KeyMapping other : mc.options.keyMappings) {
                if (other != key && !f3combo(other) && key.same(other)) return;
            }
        }
        hasCollision = false;
        changeButton.setTooltip((Tooltip) null);
        Component name = key.getTranslatedKeyMessage();
        changeButton.setMessage(debug && !key.isUnbound() ? Component.literal("F3 + ").append(name) : name);
    }
}
