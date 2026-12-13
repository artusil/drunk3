package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.capability.YsmCaps;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;


public class SetModelAndTexture implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SetModelAndTexture> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "set_model_and_texture"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetModelAndTexture> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, SetModelAndTexture message) {
            SetModelAndTexture.encode(message, buffer);
        }

        @Override
        public SetModelAndTexture decode(RegistryFriendlyByteBuf buffer) {
            return SetModelAndTexture.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<SetModelAndTexture> type() {
        return TYPE;
    }

    private final ResourceLocation modelId;
    private final ResourceLocation selectTexture;

    public SetModelAndTexture(ResourceLocation modelId, ResourceLocation selectTexture) {
        this.modelId = modelId;
        this.selectTexture = selectTexture;
    }

    public static void encode(SetModelAndTexture message, FriendlyByteBuf buf) {
        buf.writeResourceLocation(message.modelId);
        buf.writeResourceLocation(message.selectTexture);
    }

    public static SetModelAndTexture decode(FriendlyByteBuf buf) {
        return new SetModelAndTexture(buf.readResourceLocation(), buf.readResourceLocation());
    }

    public static void handle(SetModelAndTexture message, IPayloadContext context) {
            context.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) context.player();
                if (sender == null) {
                    return;
                }
                handleCapability(message, sender);
            });
    }

    private static void handleCapability(SetModelAndTexture message, ServerPlayer sender) {
        YsmCaps.modelInfo(sender).ifPresent(modelIdCap -> YsmCaps.authModels(sender).ifPresent(ownModelsCap -> {
            if (!ServerModelManager.AUTH_MODELS.contains(message.modelId.getPath()) || ownModelsCap.containModel(message.modelId)) {
                modelIdCap.setModelAndTexture(message.modelId, message.selectTexture);
            }
        }));
    }
}
