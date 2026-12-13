package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.data.EncryptTools;
import com.elfmcys.yesstevemodel.model.format.ServerModelInfo;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import com.elfmcys.yesstevemodel.util.ThreadTools;
import com.elfmcys.yesstevemodel.util.UuidUtils;
import com.google.common.collect.Lists;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.List;

import static com.elfmcys.yesstevemodel.model.ServerModelManager.*;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

public class SyncModelFiles implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncModelFiles> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "sync_model_files"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncModelFiles> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, SyncModelFiles message) {
            SyncModelFiles.encode(message, buffer);
        }

        @Override
        public SyncModelFiles decode(RegistryFriendlyByteBuf buffer) {
            return SyncModelFiles.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<SyncModelFiles> type() {
        return TYPE;
    }

    private final String[] md5Info;

    public SyncModelFiles(String[] md5Info) {
        this.md5Info = md5Info;
    }

    public static void encode(SyncModelFiles message, FriendlyByteBuf buf) {
        buf.writeVarInt(message.md5Info.length);
        for (String md5 : message.md5Info) {
            buf.writeUtf(md5);
        }
    }

    public static SyncModelFiles decode(FriendlyByteBuf buf) {
        int count = buf.readVarInt();
        String[] output = new String[count];
        for (int i = 0; i < count; i++) {
            output[i] = buf.readUtf();
        }
        return new SyncModelFiles(output);
    }

    public static void handle(SyncModelFiles message, IPayloadContext context) {
            context.enqueueWork(() -> {
                ServerPlayer sender = (ServerPlayer) context.player();
                if (sender == null) {
                    return;
                }
                sendPassword(sender);
                sendModelFiles(message.md5Info, sender);
            });
    }

    private static void sendModelFiles(String[] md5Info, ServerPlayer sender) {
        Collection<String> cache = CACHE_NAME_INFO.values().stream().map(ServerModelInfo::getMd5).toList();
        List<String> output = Lists.newArrayList(cache);
        for (String md5 : md5Info) {
            if (cache.contains(md5)) {
                output.remove(md5);
                NetworkHandler.sendToClientPlayer(new RequestLoadModel(md5), sender);
            }
        }
        for (String md5 : output) {
            File modelFile = CACHE_SERVER.resolve(md5).toFile();
            try {
                byte[] modelBytes = FileUtils.readFileToByteArray(modelFile);
                ThreadTools.THREAD_POOL.submit(() -> NetworkHandler.sendToClientPlayer(new SendModelFile(modelBytes), sender));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static void sendPassword(ServerPlayer sender) {
        try {
            byte[] password = FileUtils.readFileToByteArray(PASSWORD_FILE.toFile());
            byte[] uuid = UuidUtils.asBytes(sender.getUUID());
            byte[] output = EncryptTools.encryptPassword(uuid, password);
            ThreadTools.THREAD_POOL.submit(() -> NetworkHandler.sendToClientPlayer(new SendModelFile(output), sender));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
