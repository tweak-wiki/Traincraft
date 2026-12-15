/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import traincraft.Traincraft;
import traincraft.entity.digger.EntityRotativeDigger;
import traincraft.entity.zeppelin.EntityZeppelinOneBalloon;
import traincraft.entity.zeppelin.EntityZeppelinTwoBalloons;
import traincraft.renderer.TmtEntityRenderer;

/**
 * Non-stock renderer factories. Instantiation lives here (client-only) so
 * the registration sites stay lazy method refs that never load client
 * classes on the server.
 */
@OnlyIn(Dist.CLIENT)
public class ClientRenderers {

    public static TmtEntityRenderer<EntityZeppelinOneBalloon> zeppelinOne(
            EntityRendererProvider.Context context) {
        return new TmtEntityRenderer<>(context,
                e -> ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID,
                        "tmt/zeppelin_one_balloon.json"),
                e -> ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID,
                        "textures/zeppelin/zeppelin_one_balloon.png"));
    }

    public static TmtEntityRenderer<EntityZeppelinTwoBalloons> zeppelinTwo(
            EntityRendererProvider.Context context) {
        return new TmtEntityRenderer<>(context,
                e -> ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID,
                        "tmt/zeppelin_two_balloons.json"),
                e -> ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID,
                        "textures/zeppelin/zeppelin_two_balloons.png"));
    }

    public static TmtEntityRenderer<EntityRotativeDigger> digger(
            EntityRendererProvider.Context context) {
        return new TmtEntityRenderer<>(context,
                e -> ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID,
                        "tmt/rotative_digger.json"),
                e -> ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID,
                        "textures/zeppelin/rotativeexcavatorwheel.png"));
    }
}
