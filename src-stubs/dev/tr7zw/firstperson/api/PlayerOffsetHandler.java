package dev.tr7zw.firstperson.api;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;

public interface PlayerOffsetHandler {
    Vec3 applyOffset(AbstractClientPlayer entity, float delta, Vec3 original, Vec3 current);
}
