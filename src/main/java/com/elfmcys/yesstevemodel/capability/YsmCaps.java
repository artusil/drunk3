package com.elfmcys.yesstevemodel.capability;

import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public final class YsmCaps {
    private YsmCaps() {
    }

    public static Optional<ModelInfoCapability> modelInfo(Player player) {
        return Optional.ofNullable(player.getData(YsmAttachments.MODEL_INFO));
    }

    public static Optional<AuthModelsCapability> authModels(Player player) {
        return Optional.ofNullable(player.getData(YsmAttachments.AUTH_MODELS));
    }

    public static Optional<StarModelsCapability> starModels(Player player) {
        return Optional.ofNullable(player.getData(YsmAttachments.STAR_MODELS));
    }
}
