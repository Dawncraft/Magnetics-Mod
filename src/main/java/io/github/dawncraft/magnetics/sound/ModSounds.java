package io.github.dawncraft.magnetics.sound;

import io.github.dawncraft.magnetics.MagneticsMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Register mod sounds.
 *
 * @author QingChenW
 */
public class ModSounds
{
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MagneticsMod.MODID);

    public static final RegistryObject<SoundEvent> BLOCK_POS_TERMINAL_SWIPE = SOUNDS.register("block.pos_terminal.swipe",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MagneticsMod.MODID, "block.pos_terminal.swipe")));
}
