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
        switch (kind) {
            case SPEED -> Minecraft.getInstance().setScreen(new SpeedTransmitterScreen(pos));
            case MTC -> Minecraft.getInstance().setScreen(new MtcTransmitterScreen(pos));
            case ATO -> Minecraft.getInstance().setScreen(new AtoTransmitterScreen(pos));
            case RECEIVER -> Minecraft.getInstance().setScreen(new MtcReceiverScreen(pos));
            case DESTINATION -> Minecraft.getInstance().setScreen(new MtcDestinationScreen(pos));
            case RADIO -> Minecraft.getInstance().setScreen(new PdmRadioScreen(pos));
        }
    }
}
