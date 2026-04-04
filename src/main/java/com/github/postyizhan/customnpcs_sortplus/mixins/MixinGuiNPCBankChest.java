package com.github.postyizhan.customnpcs_sortplus.mixins;

import net.minecraft.client.gui.GuiButton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.github.postyizhan.customnpcs_sortplus.SortPlusMod;
import com.github.postyizhan.customnpcs_sortplus.network.SortBankMessage;

import noppes.npcs.client.gui.player.GuiNPCBankChest;
import noppes.npcs.client.gui.util.GuiContainerNPCInterface;
import noppes.npcs.client.gui.util.GuiNpcButton;
import noppes.npcs.containers.ContainerNPCBankInterface;

@Mixin(value = GuiNPCBankChest.class, remap = false)
public abstract class MixinGuiNPCBankChest extends GuiContainerNPCInterface {

    private static final int SORT_BUTTON_ID = 100;

    @Shadow
    private ContainerNPCBankInterface container;

    // Mixin dummy constructor — never called at runtime
    protected MixinGuiNPCBankChest() {
        super(null, null);
    }

    // "initGui" and "actionPerformed" are MCP deobf names as found in the rfg.deobf()
    // processed CustomNPCs jar (verified via javap on the transformed deobf jar).
    @Inject(method = "initGui", at = @At("TAIL"))
    private void onInitGui(CallbackInfo ci) {
        // Only show Sort button when bank is available (not locked/upgrade screen)
        // and has at least one row of slots.
        if (!this.container.isAvailable()) return;
        if (this.container.getRowNumber() == 0) return;

        // Position: top-right inside the GUI content area.
        // xSize=176; the GUI frame border is ~7px on the right, so content ends at x+169.
        // Button: x = guiLeft + 128, width = 40 → right edge at guiLeft + 168, inside the border.
        // y = guiTop + 3, height = 12 → fits in the header strip above the first slot row (y=17).
        GuiNpcButton sortButton = new GuiNpcButton(SORT_BUTTON_ID, this.guiLeft + 128, this.guiTop + 3, 40, 12, "Sort");
        this.addButton(sortButton);
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    private void onButtonClick(GuiButton button, CallbackInfo ci) {
        if (button.id == SORT_BUTTON_ID) {
            SortPlusMod.getSnw()
                .sendToServer(new SortBankMessage());
            ci.cancel();
        }
    }
}
