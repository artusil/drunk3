package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.client.ClientModelManager;
import com.elfmcys.yesstevemodel.model.ServerModelManager;
import com.elfmcys.yesstevemodel.util.Md5Utils;
import net.minecraft.network.FriendlyByteBuf;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;

public class SendModelFile implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SendModelFile> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "send_model_file"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SendModelFile> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, SendModelFile message) {
            SendModelFile.encode(message, buffer);
        }

        @Override
        public SendModelFile decode(RegistryFriendlyByteBuf buffer) {
            return SendModelFile.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<SendModelFile> type() {
        return TYPE;
    }

    private final byte[] data;

    public SendModelFile(byte[] data) {
        this.data = data;
    }

    public static void encode(SendModelFile message, FriendlyByteBuf buf) {
        buf.writeByteArray(message.data);
    }

    public static SendModelFile decode(FriendlyByteBuf buf) {
        return new SendModelFile(buf.readByteArray());
    }

    public static void handle(SendModelFile message, IPayloadContext context) {
            context.enqueueWork(() -> {
                if (message.data.length == 48) {
                    ClientModelManager.PASSWORD = message.data;
                } else {
                    String fileName = Md5Utils.md5Hex(message.data).toUpperCase(Locale.US);
                    File file = ServerModelManager.CACHE_CLIENT.resolve(fileName).toFile();
                    try {
                        FileUtils.writeByteArrayToFile(file, message.data);
                        RequestLoadModel.loadModel(fileName);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            });
    }
}
