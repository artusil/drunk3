package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.capability.YsmCaps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;


public class SetPlayAnimation implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SetPlayAnimation> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "set_play_animation"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SetPlayAnimation> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, SetPlayAnimation message) {
            SetPlayAnimation.encode(message, buffer);
        }

        @Override
        public SetPlayAnimation decode(RegistryFriendlyByteBuf buffer) {
            return SetPlayAnimation.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<SetPlayAnimation> type() {
        return TYPE;
    }

    private static final int STOP = -1;
    private final int extraAnimationId;

    public SetPlayAnimation(int extraAnimationId) {
        this.extraAnimationId = extraAnimationId;
    }

    public static SetPlayAnimation stop() {
        return new SetPlayAnimation(STOP);
    }

    public static void encode(SetPlayAnimation message, FriendlyByteBuf buf) {
        buf.writeInt(message.extraAnimationId);
    }

    public static SetPlayAnimation decode(FriendlyByteBuf buf) {
        return new SetPlayAnimation(buf.readInt());
    }

    public static void handle(SetPlayAnimation message, IPayloadContext context) {
            context.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) context.player();
                if (sender == null) {
                    return;
                }
                if (STOP <= message.extraAnimationId && message.extraAnimationId < 8) {
                    handleCapability(message, sender);
                }
            });
    }

    private static void handleCapability(SetPlayAnimation message, ServerPlayer sender) {
        YsmCaps.modelInfo(sender).ifPresent(modelIdCap -> {
            if (message.extraAnimationId == STOP) {
                modelIdCap.stopAnimation();
            } else {
                modelIdCap.playAnimation("extra" + message.extraAnimationId);
            }
        });
    }
}
