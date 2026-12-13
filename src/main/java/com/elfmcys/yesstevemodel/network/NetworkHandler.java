package com.elfmcys.yesstevemodel.network;

import com.elfmcys.yesstevemodel.network.message.CompleteFeedback;
import com.elfmcys.yesstevemodel.network.message.HandleFile;
import com.elfmcys.yesstevemodel.network.message.RefreshModelManage;
import com.elfmcys.yesstevemodel.network.message.RequestLoadModel;
import com.elfmcys.yesstevemodel.network.message.RequestServerModelInfo;
import com.elfmcys.yesstevemodel.network.message.RequestSyncModel;
import com.elfmcys.yesstevemodel.network.message.SendModelFile;
import com.elfmcys.yesstevemodel.network.message.SetModelAndTexture;
import com.elfmcys.yesstevemodel.network.message.SetPlayAnimation;
import com.elfmcys.yesstevemodel.network.message.SetStarModel;
import com.elfmcys.yesstevemodel.network.message.SyncAuthModels;
import com.elfmcys.yesstevemodel.network.message.SyncModelFiles;
import com.elfmcys.yesstevemodel.network.message.SyncModelInfo;
import com.elfmcys.yesstevemodel.network.message.SyncStarModels;
import com.elfmcys.yesstevemodel.network.message.UploadFile;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class NetworkHandler {
    private static final String VERSION = "1.0.0";

    public static void init(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(VERSION);
        registrar.playToServer(SyncModelFiles.TYPE, SyncModelFiles.CODEC, SyncModelFiles::handle);
        registrar.playToClient(SendModelFile.TYPE, SendModelFile.CODEC, SendModelFile::handle);
        registrar.playToServer(RequestSyncModel.TYPE, RequestSyncModel.CODEC, RequestSyncModel::handle);
        registrar.playToClient(RequestLoadModel.TYPE, RequestLoadModel.CODEC, RequestLoadModel::handle);
        registrar.playToClient(SyncModelInfo.TYPE, SyncModelInfo.CODEC, SyncModelInfo::handle);
        registrar.playToServer(SetModelAndTexture.TYPE, SetModelAndTexture.CODEC, SetModelAndTexture::handle);
        registrar.playToClient(SyncAuthModels.TYPE, SyncAuthModels.CODEC, SyncAuthModels::handle);
        registrar.playToServer(SetPlayAnimation.TYPE, SetPlayAnimation.CODEC, SetPlayAnimation::handle);
        registrar.playToClient(SyncStarModels.TYPE, SyncStarModels.CODEC, SyncStarModels::handle);
        registrar.playToServer(SetStarModel.TYPE, SetStarModel.CODEC, SetStarModel::handle);
        registrar.playToClient(RequestServerModelInfo.TYPE, RequestServerModelInfo.CODEC, RequestServerModelInfo::handle);
        registrar.playToServer(UploadFile.TYPE, UploadFile.CODEC, UploadFile::handle);
        registrar.playToClient(CompleteFeedback.TYPE, CompleteFeedback.CODEC, CompleteFeedback::handle);
        registrar.playToServer(RefreshModelManage.TYPE, RefreshModelManage.CODEC, RefreshModelManage::handle);
        registrar.playToServer(HandleFile.TYPE, HandleFile.CODEC, HandleFile::handle);
    }

    public static void sendToClientPlayer(CustomPacketPayload message, Player player) {
        PacketDistributor.sendToPlayer((ServerPlayer) player, message);
    }
}
