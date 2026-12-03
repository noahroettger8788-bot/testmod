package com.example.shadowman;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Kamera wackelt, je näher der Schattenmann kommt. */
@Mod.EventBusSubscriber(modid = ShadowmanMod.MODID, value = Dist.CLIENT)
public class ScreenShakeHandler {
    private static final double RANGE = 12.0D;

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }

        double best = RANGE * RANGE;
        boolean found = false;
        for (ShadowManEntity mob : player.level().getEntitiesOfClass(
                ShadowManEntity.class, player.getBoundingBox().inflate(RANGE))) {
            double d = mob.distanceToSqr(player);
            if (d < best) {
                best = d;
                found = true;
            }
        }
        if (!found) {
            return;
        }

        float intensity = (float) (1.0D - Math.sqrt(best) / RANGE) * 0.6F;
        double t = mc.level.getGameTime() + event.getPartialTick();
        event.setPitch(event.getPitch() + (float) Math.sin(t * 1.7D) * intensity);
        event.setYaw(event.getYaw() + (float) Math.cos(t * 2.3D) * intensity);
        event.setRoll(event.getRoll() + (float) Math.sin(t * 3.1D) * intensity);
    }
}
