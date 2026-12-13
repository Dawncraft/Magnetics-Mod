package io.github.dawncraft.magnetics.sound

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.registries.Registries
import net.minecraft.sounds.SoundEvent

object ModSoundEvents {
    val SOUND_EVENTS = RegistryGroup(Registries.SOUND_EVENT)

    val POS_TERMINAL_SWIPE: RegistryEntry<SoundEvent, SoundEvent> =
        SOUND_EVENTS.register("block.pos_terminal.swipe") {
            SoundEvent.createVariableRangeEvent(MagneticsMod.id("block.pos_terminal.swipe"))
        }
}
