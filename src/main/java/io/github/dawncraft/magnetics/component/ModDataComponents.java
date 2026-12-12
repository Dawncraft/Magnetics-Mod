package io.github.dawncraft.magnetics.component;

import com.mojang.serialization.Codec;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Register custom ItemStack / BlockEntity data components.
 */
public final class ModDataComponents
{
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MagneticsMod.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> POWERED =
            DATA_COMPONENTS.registerComponentType("powered", builder -> builder
                    .persistent(Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> DOOR_LOCK_UUID =
            DATA_COMPONENTS.registerComponentType("door_lock_uuid", builder -> builder
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MagnetCardData>> CARD_DATA =
            DATA_COMPONENTS.registerComponentType("card_data", builder -> builder
                    .persistent(MagnetCardData.CODEC)
                    .networkSynchronized(MagnetCardData.STREAM_CODEC));
}
