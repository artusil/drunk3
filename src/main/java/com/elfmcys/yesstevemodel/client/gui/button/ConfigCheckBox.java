package com.elfmcys.yesstevemodel.client.gui.button;

import com.elfmcys.yesstevemodel.util.Keep;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.ModConfigSpec;

public class ConfigCheckBox extends Checkbox {
    private final ModConfigSpec.BooleanValue configSpec;

    public ConfigCheckBox(int pX, int pY, String key, ModConfigSpec.BooleanValue configSpec) {
        super(pX, pY, 400, 20, Component.translatable("gui.yes_steve_model.config." + key), Minecraft.getInstance().font, configSpec.get(), (box, value) -> configSpec.set(value));
        this.configSpec = configSpec;
    }

}
