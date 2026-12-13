package io.github.dawncraft.magnetics.component

import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec

data class MagnetCardData(
    val uuid: String = "",
    val owner: String = "",
    val text: String = "",
    val hideFlags: Int = 0,
    val entries: Map<String, String> = emptyMap(),
) {
    fun hasUuid(): Boolean = uuid.isNotEmpty()

    fun initialized(newUuid: String, newOwner: String): MagnetCardData =
        copy(uuid = newUuid, owner = newOwner)

    fun withUuid(newUuid: String): MagnetCardData =
        copy(uuid = newUuid)

    fun withText(newText: String): MagnetCardData =
        copy(text = newText)

    fun withHideFlags(newHideFlags: Int): MagnetCardData =
        copy(hideFlags = newHideFlags)

    fun withEntry(key: String, value: String?): MagnetCardData {
        val updated = LinkedHashMap(entries)
        updated[key] = value.orEmpty()
        return copy(entries = updated)
    }

    companion object {
        @JvmField
        val EMPTY = MagnetCardData()

        @JvmField
        val CODEC: Codec<MagnetCardData> = RecordCodecBuilder.create { instance ->
            instance.group(
                Codec.STRING.optionalFieldOf("UUID", "").forGetter(MagnetCardData::uuid),
                Codec.STRING.optionalFieldOf("Owner", "").forGetter(MagnetCardData::owner),
                Codec.STRING.optionalFieldOf("Text", "").forGetter(MagnetCardData::text),
                Codec.INT.optionalFieldOf("CardHideFlags", 0).forGetter(MagnetCardData::hideFlags),
                Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("Data", emptyMap())
                    .forGetter(MagnetCardData::entries),
            ).apply(instance, ::MagnetCardData)
        }

        @JvmField
        val STREAM_CODEC: StreamCodec<ByteBuf, MagnetCardData> = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, MagnetCardData::uuid,
            ByteBufCodecs.STRING_UTF8, MagnetCardData::owner,
            ByteBufCodecs.STRING_UTF8, MagnetCardData::text,
            ByteBufCodecs.VAR_INT, MagnetCardData::hideFlags,
            ByteBufCodecs.map(::HashMap, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8),
            { HashMap(it.entries) },
            { uuid, owner, text, hideFlags, map -> MagnetCardData(uuid, owner, text, hideFlags, map) },
        )
    }
}
