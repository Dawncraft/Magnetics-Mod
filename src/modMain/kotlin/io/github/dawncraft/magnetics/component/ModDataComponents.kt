package io.github.dawncraft.magnetics.component

import com.mojang.serialization.Codec
import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.ByteBufCodecs

object ModDataComponents {
    val DATA_COMPONENT_TYPES = RegistryGroup(Registries.DATA_COMPONENT_TYPE)

    val POWERED: RegistryEntry<DataComponentType<*>, DataComponentType<Boolean>> =
        DATA_COMPONENT_TYPES.register("powered") {
            DataComponentType.builder<Boolean>()
                .persistent(Codec.BOOL)
                .networkSynchronized(ByteBufCodecs.BOOL)
                .build()
        }

    val DOOR_LOCK_UUID: RegistryEntry<DataComponentType<*>, DataComponentType<String>> =
        DATA_COMPONENT_TYPES.register("door_lock_uuid") {
            DataComponentType.builder<String>()
                .persistent(Codec.STRING)
                .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                .build()
        }

    val CARD_DATA: RegistryEntry<DataComponentType<*>, DataComponentType<MagnetCardData>> =
        DATA_COMPONENT_TYPES.register("card_data") {
            DataComponentType.builder<MagnetCardData>()
                .persistent(MagnetCardData.CODEC)
                .networkSynchronized(MagnetCardData.STREAM_CODEC)
                .build()
        }
}
