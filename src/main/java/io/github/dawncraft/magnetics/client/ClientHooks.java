package io.github.dawncraft.magnetics.client;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/**
 * Client-only helpers isolated from common classes to keep dedicated server classloading safe.
 */
public final class ClientHooks
{
    private ClientHooks() {}

    @Nullable
    public static Player getClientPlayer()
    {
        return Minecraft.getInstance().player;
    }
}
