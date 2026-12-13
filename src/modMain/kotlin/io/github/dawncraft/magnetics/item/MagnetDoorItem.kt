package io.github.dawncraft.magnetics.item

import io.github.dawncraft.magnetics.block.ModBlocks
import io.github.dawncraft.magnetics.component.ModDataComponents
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.item.DoubleHighBlockItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.TooltipDisplay
import java.util.function.Consumer

class MagnetDoorItem(properties: Properties) : DoubleHighBlockItem(ModBlocks.MAGNET_DOOR.get(), properties) {

    @Suppress("OVERRIDE_DEPRECATION")
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipDisplay: TooltipDisplay,
        tooltipAdder: Consumer<Component>,
        flag: TooltipFlag,
    ) {
        val lockUuid = stack.get(ModDataComponents.DOOR_LOCK_UUID.get())
        if (!lockUuid.isNullOrEmpty()) {
            tooltipAdder.accept(
                Component.translatable("$descriptionId.desc", lockUuid).withStyle(ChatFormatting.GRAY),
            )
        }
    }
}
