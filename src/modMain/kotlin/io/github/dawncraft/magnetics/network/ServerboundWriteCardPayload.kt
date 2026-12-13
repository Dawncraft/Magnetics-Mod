package io.github.dawncraft.magnetics.network

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.api.item.MagneticCard
import io.github.dawncraft.magnetics.container.PosTerminalMenu
import io.github.dawncraft.magnetics.blockentity.PosTerminalBlockEntity
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.server.level.ServerPlayer

data class ServerboundWriteCardPayload(
    val action: Action,
    val key: String,
    val value: String,
) : CustomPacketPayload {

    override fun type(): CustomPacketPayload.Type<out CustomPacketPayload> = TYPE

    enum class Action {
        WRITE,
        CONNECT,
    }

    companion object {
        private const val MAX_KEY_LENGTH = 32
        private const val MAX_VALUE_LENGTH = 32767

        @JvmField
        val TYPE = CustomPacketPayload.Type<ServerboundWriteCardPayload>(MagneticsMod.id("write_card"))

        @JvmField
        val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, ServerboundWriteCardPayload> = StreamCodec.composite(
            ByteBufCodecs.enumCodec(Action::class.java, Action::ordinal),
            ServerboundWriteCardPayload::action,
            ByteBufCodecs.stringUtf8(MAX_KEY_LENGTH),
            ServerboundWriteCardPayload::key,
            ByteBufCodecs.stringUtf8(MAX_VALUE_LENGTH),
            ServerboundWriteCardPayload::value,
            ::ServerboundWriteCardPayload,
        )

        fun createWrite(key: String, value: String): ServerboundWriteCardPayload =
            ServerboundWriteCardPayload(Action.WRITE, key, value)

        fun createConnect(computerId: String): ServerboundWriteCardPayload =
            ServerboundWriteCardPayload(Action.CONNECT, computerId, "")

        fun readFromTerminal(terminal: PosTerminalBlockEntity, key: String): String {
            if (key.isEmpty()) return ""
            val stack = terminal.getInsertedCard()
            val card = stack.item as? MagneticCard ?: return ""
            return card.getCardData(stack, key).orEmpty()
        }

        fun writeToTerminal(terminal: PosTerminalBlockEntity, key: String, value: String): Boolean =
            terminal.writeCardData(key, value)

        fun connectTerminal(terminal: PosTerminalBlockEntity, computerId: String): Boolean {
            if (terminal.getComputerIds().contains(computerId)) {
                terminal.setLinkedComputerId(computerId)
                return true
            }
            return false
        }

        fun handle(payload: ServerboundWriteCardPayload, player: ServerPlayer) {
            val menu = player.containerMenu as? PosTerminalMenu ?: return
            if (!menu.stillValid(player)) return
            val terminal = menu.blockEntity ?: return

            when (payload.action) {
                Action.WRITE -> {
                    try {
                        writeToTerminal(terminal, payload.key, payload.value)
                    } catch (e: MagneticCard.WriteException) {
                        if (e.reason == "read-only") {
                            player.sendSystemMessage(Component.literal("磁卡无法写入: 该键值只读! "))
                        }
                    }
                }
                Action.CONNECT -> {
                    if (connectTerminal(terminal, payload.key)) {
                        player.sendSystemMessage(Component.literal("已连接至: " + terminal.getLinkedComputerId()))
                    } else {
                        player.sendSystemMessage(Component.literal("连接失败! "))
                    }
                }
            }
            menu.broadcastChanges()
        }
    }
}
