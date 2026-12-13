package com.elfmcys.yesstevemodel.capability;

import com.elfmcys.yesstevemodel.YesSteveModel;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class YsmAttachments {
    public static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, YesSteveModel.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ModelInfoCapability>> MODEL_INFO =
            TYPES.register("model_info", () -> AttachmentType.serializable(ModelInfoCapability::new).copyOnDeath().build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<AuthModelsCapability>> AUTH_MODELS =
            TYPES.register("auth_models", () -> AttachmentType.serializable(AuthModelsCapability::new).copyOnDeath().build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<StarModelsCapability>> STAR_MODELS =
            TYPES.register("star_models", () -> AttachmentType.serializable(StarModelsCapability::new).copyOnDeath().build());

    private YsmAttachments() {
    }
}
