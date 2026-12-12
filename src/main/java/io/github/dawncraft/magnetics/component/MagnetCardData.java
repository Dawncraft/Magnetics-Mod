package io.github.dawncraft.magnetics.component;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Immutable data component storing magnetic card fields and arbitrary custom key-value data.
 */
public record MagnetCardData(String uuid, String owner, String text, int hideFlags, Map<String, String> data)
{
    public static final MagnetCardData EMPTY = new MagnetCardData("", "", "", 0, Map.of());

    public static final Codec<MagnetCardData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("UUID", "").forGetter(MagnetCardData::uuid),
            Codec.STRING.optionalFieldOf("Owner", "").forGetter(MagnetCardData::owner),
            Codec.STRING.optionalFieldOf("Text", "").forGetter(MagnetCardData::text),
            Codec.INT.optionalFieldOf("CardHideFlags", 0).forGetter(MagnetCardData::hideFlags),
            Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("Data", Map.of()).forGetter(MagnetCardData::data)
    ).apply(instance, MagnetCardData::new));

    public static final StreamCodec<ByteBuf, MagnetCardData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, MagnetCardData::uuid,
            ByteBufCodecs.STRING_UTF8, MagnetCardData::owner,
            ByteBufCodecs.STRING_UTF8, MagnetCardData::text,
            ByteBufCodecs.VAR_INT, MagnetCardData::hideFlags,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.STRING_UTF8), MagnetCardData::data,
            MagnetCardData::new
    );

    public MagnetCardData
    {
        uuid = uuid == null ? "" : uuid;
        owner = owner == null ? "" : owner;
        text = text == null ? "" : text;
        data = data == null || data.isEmpty() ? Map.of() : Collections.unmodifiableMap(new HashMap<>(data));
    }

    public boolean hasUuid()
    {
        return !this.uuid.isEmpty();
    }

    public MagnetCardData initialized(String newUuid, String newOwner)
    {
        return new MagnetCardData(newUuid, newOwner, this.text, this.hideFlags, this.data);
    }

    public MagnetCardData withUuid(String newUuid)
    {
        return new MagnetCardData(newUuid, this.owner, this.text, this.hideFlags, this.data);
    }

    public MagnetCardData withText(String newText)
    {
        return new MagnetCardData(this.uuid, this.owner, newText, this.hideFlags, this.data);
    }

    public MagnetCardData withHideFlags(int newHideFlags)
    {
        return new MagnetCardData(this.uuid, this.owner, this.text, newHideFlags, this.data);
    }

    public MagnetCardData withCustomEntry(String key, String value)
    {
        Map<String, String> copy = new HashMap<>(this.data);
        copy.put(key, value == null ? "" : value);
        return new MagnetCardData(this.uuid, this.owner, this.text, this.hideFlags, copy);
    }
}
