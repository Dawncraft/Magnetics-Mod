package io.github.dawncraft.magnetics.client

import net.minecraft.client.Minecraft
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level

object ClientHooks {
    fun getLocalPlayer(): Player? = Minecraft.getInstance().player

    fun getClientLevel(): Level? = Minecraft.getInstance().level
}
