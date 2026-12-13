package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.command.sub.ManageCommand;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;

public class RefreshModelManage implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<RefreshModelManage> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "refresh_model_manage"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RefreshModelManage> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, RefreshModelManage message) {
            RefreshModelManage.encode(buffer, message);
        }

        @Override
        public RefreshModelManage decode(RegistryFriendlyByteBuf buffer) {
            return RefreshModelManage.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<RefreshModelManage> type() {
        return TYPE;
    }

    public RefreshModelManage() {
    }

    public static void encode(RefreshModelManage message, FriendlyByteBuf buf) {
    }

    public static RefreshModelManage decode(FriendlyByteBuf buf) {
        return new RefreshModelManage();
    }

    public static void handle(RefreshModelManage message, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sender) || !sender.hasPermissions(4)) {
                return;
            }
            List<RequestServerModelInfo.Info> customInfo = ManageCommand.getFilesInfo(ServerModelManager.CUSTOM);
            List<RequestServerModelInfo.Info> authInfo = ManageCommand.getFilesInfo(ServerModelManager.AUTH);
            NetworkHandler.sendToClientPlayer(new RequestServerModelInfo(customInfo, authInfo), sender);
        });
    }
}
