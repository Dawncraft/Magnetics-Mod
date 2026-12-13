package io.github.dawncraft.magnetics.stats

import io.github.dawncraft.magnetics.MagneticsMod
import io.github.dawncraft.magnetics.registry.RegistryEntry
import io.github.dawncraft.magnetics.registry.RegistryGroup
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.stats.StatFormatter
import net.minecraft.stats.Stats

object ModStats {
    val CUSTOM_STATS = RegistryGroup(Registries.CUSTOM_STAT)

    val INTERACT_WITH_LIGHTNING_ARRESTER: Identifier = MagneticsMod.id("lightning_arrester_interaction")
    val INTERACT_WITH_POS_TERMINAL: Identifier = MagneticsMod.id("pos_terminal_interaction")
    val SWIPE_CARD: Identifier = MagneticsMod.id("card_swipe")

    val INTERACT_WITH_LIGHTNING_ARRESTER_ENTRY: RegistryEntry<Identifier, Identifier> =
        CUSTOM_STATS.register("lightning_arrester_interaction") { INTERACT_WITH_LIGHTNING_ARRESTER }

    val INTERACT_WITH_POS_TERMINAL_ENTRY: RegistryEntry<Identifier, Identifier> =
        CUSTOM_STATS.register("pos_terminal_interaction") { INTERACT_WITH_POS_TERMINAL }

    val SWIPE_CARD_ENTRY: RegistryEntry<Identifier, Identifier> =
        CUSTOM_STATS.register("card_swipe") { SWIPE_CARD }

    fun bootstrap() {
        Stats.CUSTOM.get(INTERACT_WITH_LIGHTNING_ARRESTER, StatFormatter.DEFAULT)
        Stats.CUSTOM.get(INTERACT_WITH_POS_TERMINAL, StatFormatter.DEFAULT)
        Stats.CUSTOM.get(SWIPE_CARD, StatFormatter.DEFAULT)
    }
}
