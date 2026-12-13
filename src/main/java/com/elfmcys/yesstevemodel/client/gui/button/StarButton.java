package com.elfmcys.yesstevemodel.client.gui.button;

import net.neoforged.neoforge.network.PacketDistributor;
import com.elfmcys.yesstevemodel.capability.YsmCaps;
import com.elfmcys.yesstevemodel.YesSteveModel;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.network.message.SetStarModel;
import com.elfmcys.yesstevemodel.util.Keep;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class StarButton extends FlatColorButton {
    private final static ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "texture/icon.png");

    public StarButton(int x, int y) {
        super(x, y, 20, 20, Component.empty(), (b) -> {
        });
    }

    @Override
    @Keep
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float pPartialTick) {
        super.renderWidget(graphics, mouseX, mouseY, pPartialTick);
        int startX = (this.width - 16) / 2;
        int startY = (this.height - 16) / 2;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            YsmCaps.modelInfo(player).ifPresent(modelInfoCap -> YsmCaps.starModels(player).ifPresent(starModelsCap -> {
                ResourceLocation modelId = modelInfoCap.getModelId();
                if (starModelsCap.containModel(modelId)) {
                    graphics.blit(ICON, this.getX() + startX, this.getY() + startY, 16, 16, 16, 0, 16, 16, 256, 256);
                } else {
                    graphics.blit(ICON, this.getX() + startX, this.getY() + startY, 16, 16, 0, 0, 16, 16, 256, 256);
                }
            }));
        }
    }

    @Override
    @Keep
    public void onPress() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            YsmCaps.modelInfo(player).ifPresent(modelInfoCap -> YsmCaps.starModels(player).ifPresent(starModelsCap -> {
                ResourceLocation modelId = modelInfoCap.getModelId();
                if (starModelsCap.containModel(modelId)) {
                    starModelsCap.removeModel(modelId);
                    PacketDistributor.sendToServer(SetStarModel.remove(modelId));
                } else {
                    starModelsCap.addModel(modelId);
                    PacketDistributor.sendToServer(SetStarModel.add(modelId));
                }
            }));
        }
    }
}
