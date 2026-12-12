package io.github.dawncraft.magnetics.sound;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Register mod sounds.
 *
 * @author QingChenW
 */
public class ModSounds
{
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MagneticsMod.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> BLOCK_POS_TERMINAL_SWIPE = SOUNDS.register("block.pos_terminal.swipe",
            () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MagneticsMod.MODID, "block.pos_terminal.swipe")));
}
