package com.hardysaint.lifesteal.network;

import com.hardysaint.lifesteal.LifestealMod;
import com.hardysaint.lifesteal.config.LifestealConfig;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Network channel for the Lifesteal Effect mod (Forge 1.12.2).
 *
 * <p>The lifesteal heal runs on the logical server, but the HUD overlay
 * (bouncing heart + "+N" popup) is a client-side render. When the server decides
 * a heal happened it sends a {@link LifestealHealMessage} to the attacker's
 * client (and, with {@code onlySelf = false}, to nearby players too). No potion
 * effects are involved — the visual is purely a HUD draw.</p>
 */
public final class ModMessages {
    /** How far (in blocks) other players see a lifesteal popup when {@code onlySelf} is false. */
    private static final double BROADCAST_RADIUS = 32.0;

    public static final SimpleNetworkWrapper INSTANCE =
            NetworkRegistry.INSTANCE.newSimpleChannel(LifestealMod.MOD_ID);

    private ModMessages() {
    }

    public static void register() {
        INSTANCE.registerMessage(HealMessageHandler.class, LifestealHealMessage.class, 0, Side.CLIENT);
    }

    /**
     * Notifies the clients that should show a lifesteal heal.
     *
     * <p>With {@code onlySelf} (default) the message goes to the attacker only.
     * With it disabled the attacker plus any player within
     * {@value #BROADCAST_RADIUS} blocks in the same dimension receives it.</p>
     */
    public static void sendHealTo(EntityPlayerMP attacker, float healAmount) {
        LifestealHealMessage message = new LifestealHealMessage(healAmount);
        if (LifestealConfig.visualOnlySelf() || attacker.world == null) {
            INSTANCE.sendTo(message, attacker);
            return;
        }

        // 1.12.2 has one world per dimension, so broadcasting within this world
        // is exactly "same dimension, within 32 blocks".
        WorldServer world = (WorldServer) attacker.world;
        INSTANCE.sendToAllAround(message, new NetworkRegistry.TargetPoint(
                world.provider.getDimension(), attacker.posX, attacker.posY, attacker.posZ, BROADCAST_RADIUS));
    }
}
