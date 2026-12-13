package dev.tr7zw.firstperson.api;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

@FunctionalInterface
public interface PlayerOffsetHandler {
    Vec3 onRender(Player entity, float delta, Vec3 original, Vec3 current);
}
