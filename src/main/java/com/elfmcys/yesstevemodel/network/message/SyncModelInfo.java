package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.capability.YsmCaps;
import com.elfmcys.yesstevemodel.capability.ModelInfoCapability;
import com.elfmcys.yesstevemodel.util.ThreadTools;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;


public class SyncModelInfo implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncModelInfo> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "sync_model_info"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncModelInfo> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, SyncModelInfo message) {
            SyncModelInfo.encode(message, buffer);
        }

        @Override
        public SyncModelInfo decode(RegistryFriendlyByteBuf buffer) {
            return SyncModelInfo.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<SyncModelInfo> type() {
        return TYPE;
    }

    private final int entityId;
    private final ModelInfoCapability capability;

    public SyncModelInfo(int entityId, ModelInfoCapability capability) {
        this.entityId = entityId;
        this.capability = capability;
    }

    public static void encode(SyncModelInfo message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.entityId);
        buf.writeNbt(message.capability.serializeNBT(((RegistryFriendlyByteBuf) buf).registryAccess()));
    }

    public static SyncModelInfo decode(FriendlyByteBuf buf) {
        int entityId = buf.readVarInt();
        CompoundTag compoundTag = buf.readNbt();
        ModelInfoCapability cap = new ModelInfoCapability();
        if (compoundTag != null) {
            cap.deserializeNBT(((RegistryFriendlyByteBuf) buf).registryAccess(), compoundTag);
        }
        return new SyncModelInfo(entityId, cap);
    }

    public static void handle(SyncModelInfo message, IPayloadContext context) {
            context.enqueueWork(() -> handleCapability(message));
    }

    @OnlyIn(Dist.CLIENT)
    private static void handleCapability(SyncModelInfo message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            ThreadTools.THREAD_POOL.submit(() -> {
                        try {
                            int time = 0;
                            while (mc.level.getEntity(message.entityId) == null && time < 5) {
                                Thread.sleep(500);
                                time++;
                            }
                            Entity entity = mc.level.getEntity(message.entityId);
                            if (entity instanceof Player player) {
                                YsmCaps.modelInfo(player).ifPresent(cap -> cap.copyFrom(message.capability));
                            }
                        } catch (InterruptedException e) {
                            throw new RuntimeException(e);
                        }
                    }
            );
        }
    }
}
