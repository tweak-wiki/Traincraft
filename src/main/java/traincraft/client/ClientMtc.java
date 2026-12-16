/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import traincraft.blocks.mtc.BlockMtc;
import traincraft.gui.AtoTransmitterScreen;
import traincraft.gui.MtcDestinationScreen;
import traincraft.gui.MtcReceiverScreen;
import traincraft.gui.MtcTransmitterScreen;
import traincraft.gui.PdmRadioScreen;
import traincraft.gui.SpeedTransmitterScreen;

/** Client-side MTC screen dispatch (never loaded on the server). */
@OnlyIn(Dist.CLIENT)
public class ClientMtc {

    public static void open(BlockMtc.Kind kind, BlockPos pos) {
        java.util.Objects.requireNonNull(kind, "kind");
        Minecraft.getInstance().setScreen(switch (kind) {
            case SPEED -> new SpeedTransmitterScreen(pos);
            case MTC -> new MtcTransmitterScreen(pos);
            case ATO -> new AtoTransmitterScreen(pos);
            case RECEIVER -> new MtcReceiverScreen(pos);
            case DESTINATION -> new MtcDestinationScreen(pos);
            case RADIO -> new PdmRadioScreen(pos);
        });
    }
}
