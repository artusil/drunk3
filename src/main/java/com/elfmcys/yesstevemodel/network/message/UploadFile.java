package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.network.NetworkHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import org.apache.commons.io.FileUtils;

import java.io.IOException;
import java.nio.file.Path;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;

public class UploadFile implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<UploadFile> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "upload_file"));

    public static final StreamCodec<RegistryFriendlyByteBuf, UploadFile> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, UploadFile message) {
            UploadFile.encode(buffer, message);
        }

        @Override
        public UploadFile decode(RegistryFriendlyByteBuf buffer) {
            return UploadFile.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<UploadFile> type() {
        return TYPE;
    }

    private final String name;
    private final byte[] fileBytes;
    private final Dir dir;

    public UploadFile(String name, byte[] fileBytes, Dir dir) {
        this.name = name;
        this.fileBytes = fileBytes;
        this.dir = dir;
    }

    public static void encode(UploadFile message, FriendlyByteBuf buf) {
        buf.writeUtf(message.name);
        buf.writeByteArray(message.fileBytes);
        buf.writeEnum(message.dir);
    }

    public static UploadFile decode(FriendlyByteBuf buf) {
        String name = buf.readUtf();
        byte[] bytes = buf.readByteArray();
        Dir dirOut = buf.readEnum(Dir.class);
        return new UploadFile(name, bytes, dirOut);
    }

    public static void handle(UploadFile message, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sender) || !sender.hasPermissions(4)) {
                return;
            }
            writeFile(message, sender);
        });
    }

    private static void writeFile(UploadFile message, ServerPlayer player) {
        Path filePath;
        if (message.dir == Dir.CUSTOM) {
            filePath = ServerModelManager.CUSTOM.resolve(message.name);
        } else {
            filePath = ServerModelManager.AUTH.resolve(message.name);
        }
        try {
            FileUtils.writeByteArrayToFile(filePath.toFile(), message.fileBytes);
            NetworkHandler.sendToClientPlayer(new CompleteFeedback(), player);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public enum Dir {
        CUSTOM,
        AUTH
    }
}
