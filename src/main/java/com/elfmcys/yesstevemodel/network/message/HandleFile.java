package com.elfmcys.yesstevemodel.network.message;

import com.elfmcys.yesstevemodel.model.ServerModelManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.IOException;
import com.elfmcys.yesstevemodel.YesSteveModel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.minecraft.network.codec.StreamCodec;

public class HandleFile implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<HandleFile> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID, "handle_file"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HandleFile> CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buffer, HandleFile message) {
            HandleFile.encode(buffer, message);
        }

        @Override
        public HandleFile decode(RegistryFriendlyByteBuf buffer) {
            return HandleFile.decode(buffer);
        }
    };

    @Override
    public CustomPacketPayload.Type<HandleFile> type() {
        return TYPE;
    }

    private final String name;
    private final UploadFile.Dir dir;
    private final String action;
    private final String rename;

    public HandleFile(String name, UploadFile.Dir dir, String action, String rename) {
        this.name = name;
        this.dir = dir;
        this.action = action;
        this.rename = rename;
    }

    public static void encode(HandleFile message, FriendlyByteBuf buf) {
        buf.writeUtf(message.name);
        buf.writeEnum(message.dir);
        buf.writeUtf(message.action);
        buf.writeUtf(message.rename);
    }

    public static HandleFile decode(FriendlyByteBuf buf) {
        return new HandleFile(buf.readUtf(), buf.readEnum(UploadFile.Dir.class), buf.readUtf(), buf.readUtf());
    }

    public static void handle(HandleFile message, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer sender) || !sender.hasPermissions(4)) {
                return;
            }
                if (message.dir == UploadFile.Dir.CUSTOM) {
                    String actionIn = message.action;
                    File file = ServerModelManager.CUSTOM.resolve(message.name).toFile();
                    if (FileUtils.isRegularFile(file) || FileUtils.isDirectory(file)) {
                        if (actionIn.equals("delete")) {
                            FileUtils.deleteQuietly(file);
                        }
                        if (actionIn.equals("move")) {
                            File destFile = ServerModelManager.AUTH.resolve(message.name).toFile();
                            try {
                                if (FileUtils.isRegularFile(file)) {
                                    FileUtils.moveFile(file, destFile);
                                }
                                if (FileUtils.isDirectory(file)) {
                                    FileUtils.moveDirectory(file, destFile);
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                        if (actionIn.equals("rename") && StringUtils.isNotBlank(message.rename)) {
                            File destFile = ServerModelManager.CUSTOM.resolve(message.rename).toFile();
                            try {
                                if (FileUtils.isRegularFile(file)) {
                                    FileUtils.moveFile(file, destFile);
                                }
                                if (FileUtils.isDirectory(file)) {
                                    FileUtils.moveDirectory(file, destFile);
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }

                if (message.dir == UploadFile.Dir.AUTH) {
                    String actionIn = message.action;
                    File file = ServerModelManager.AUTH.resolve(message.name).toFile();
                    if (FileUtils.isRegularFile(file) || FileUtils.isDirectory(file)) {
                        if (actionIn.equals("delete")) {
                            FileUtils.deleteQuietly(file);
                        }
                        if (actionIn.equals("move")) {
                            File destFile = ServerModelManager.CUSTOM.resolve(message.name).toFile();
                            try {
                                if (FileUtils.isRegularFile(file)) {
                                    FileUtils.moveFile(file, destFile);
                                }
                                if (FileUtils.isDirectory(file)) {
                                    FileUtils.moveDirectory(file, destFile);
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                        if (actionIn.equals("rename") && StringUtils.isNotBlank(message.rename)) {
                            File destFile = ServerModelManager.AUTH.resolve(message.rename).toFile();
                            try {
                                if (FileUtils.isRegularFile(file)) {
                                    FileUtils.moveFile(file, destFile);
                                }
                                if (FileUtils.isDirectory(file)) {
                                    FileUtils.moveDirectory(file, destFile);
                                }
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }
        });
    }
}
