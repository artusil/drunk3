package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.client.gui.ModelManageScreen;
import com.elfmcys.yesstevemodel.model.format.Type;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import com.google.common.collect.Lists;

import java.util.List;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

public class RequestServerModelInfo implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RequestServerModelInfo> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "request_server_model_info"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RequestServerModelInfo> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, RequestServerModelInfo message) {
            RequestServerModelInfo.encode(message, buffer);
        }

        @Override
        public RequestServerModelInfo decode(RegistryFriendlyByteBuf buffer) {
            return RequestServerModelInfo.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<RequestServerModelInfo> type() {
        return TYPE;
    }

    private final List<Info> customModels;
    private final List<Info> authModels;

    public RequestServerModelInfo(List<Info> customModels, List<Info> authModels) {
        this.customModels = customModels;
        this.authModels = authModels;
    }

    public static void encode(RequestServerModelInfo message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.customModels.size());
        for (Info info : message.customModels) {
            infoToBuffer(buf, info);
        }
        buf.writeVarInt(message.authModels.size());
        for (Info info : message.authModels) {
            infoToBuffer(buf, info);
        }
    }

    public static RequestServerModelInfo decode(FriendlyByteBuf buf) {
        List<Info> outCustomModels = Lists.newArrayList();
        List<Info> outAuthModels = Lists.newArrayList();
        int customModelsSize = buf.readVarInt();
        for (int i = 0; i < customModelsSize; i++) {
            outCustomModels.add(bufferToInfo(buf));
        }
        int authModelsSize = buf.readVarInt();
        for (int i = 0; i < authModelsSize; i++) {
            outAuthModels.add(bufferToInfo(buf));
        }
        return new RequestServerModelInfo(outCustomModels, outAuthModels);
    }

    public static void handle(RequestServerModelInfo message, IPayloadContext context) {
            context.enqueueWork(() -> openGui(message));
    }

    @OnlyIn(Dist.CLIENT)
    private static void openGui(RequestServerModelInfo message) {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new ModelManageScreen(message.customModels, message.authModels));
    }

    private static void infoToBuffer(FriendlyByteBuf buf, Info info) {
        buf.writeUtf(info.fileName);
        buf.writeEnum(info.type);
        buf.writeLong(info.size);
    }

    private static Info bufferToInfo(FriendlyByteBuf buf) {
        return new Info(buf.readUtf(), buf.readEnum(com.elfmcys.yesstevemodel.model.format.Type.class), buf.readLong());
    }

    public static class Info {
        private String fileName;
        private com.elfmcys.yesstevemodel.model.format.Type type;
        private long size;

        public Info(String fileName, com.elfmcys.yesstevemodel.model.format.Type type, long size) {
            this.fileName = fileName;
            this.type = type;
            this.size = size;
        }

        public String getFileName() {
            return fileName;
        }

        public void setFileName(String fileName) {
            this.fileName = fileName;
        }

        public com.elfmcys.yesstevemodel.model.format.Type getType() {
            return type;
        }

        public void setType(com.elfmcys.yesstevemodel.model.format.Type type) {
            this.type = type;
        }

        public long getSize() {
            return size;
        }

        public void setSize(long size) {
            this.size = size;
        }
    }
}
