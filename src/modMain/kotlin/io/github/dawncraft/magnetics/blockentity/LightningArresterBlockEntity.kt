package io.github.dawncraft.magnetics.blockentity

import io.github.dawncraft.magnetics.container.LightningArresterMenu
import io.github.dawncraft.magnetics.platform.MagneticsPlatform
import io.github.dawncraft.magnetics.recipe.LightningStrikeRecipes
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.NonNullList
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.ContainerHelper
import net.minecraft.world.WorldlyContainer
import net.minecraft.world.entity.LightningBolt
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.gameevent.BlockPositionSource
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.level.gameevent.GameEventListener
import net.minecraft.world.level.gameevent.PositionSource
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.minecraft.world.phys.Vec3

class LightningArresterBlockEntity(
    pos: BlockPos,
    state: BlockState,
) : BaseContainerBlockEntity(ModBlockEntities.LIGHTNING_ARRESTER.get(), pos, state),
    WorldlyContainer,
    GameEventListener.Provider<GameEventListener> {

    private var items: NonNullList<ItemStack> = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY)

    private val lightningListener: GameEventListener = object : GameEventListener {
        private val positionSource: PositionSource = BlockPositionSource(worldPosition)

        override fun getListenerSource(): PositionSource = positionSource

        override fun getListenerRadius(): Int = LIGHTNING_LISTENER_RADIUS

        override fun handleGameEvent(
            level: ServerLevel,
            event: Holder<GameEvent>,
            context: GameEvent.Context,
            pos: Vec3,
        ): Boolean {
            if (!event.`is`(GameEvent.LIGHTNING_STRIKE.key()) || context.sourceEntity() !is LightningBolt) {
                return false
            }
            val strikePos = BlockPos.containing(pos.x, pos.y - 1.0E-6, pos.z)
            if (strikePos != worldPosition) {
                return false
            }
            onLightningStrike()
            return true
        }
    }

    override fun getListener(): GameEventListener = lightningListener

    fun onLightningStrike() {
        val serverLevel = level as? ServerLevel ?: return
        val stack = items[SLOT_TARGET]
        if (!stack.isEmpty) {
            val crafted = LightningStrikeRecipes.assemble(serverLevel, stack)
            if (!crafted.isEmpty) {
                items[SLOT_TARGET] = crafted
                setChanged()
                return
            }
        }

        val strikeEnergy = MagneticsPlatform.lightningStrikeEnergy()
        if (strikeEnergy <= 0) {
            return
        }

        var remainingEnergy = strikeEnergy

        if (!stack.isEmpty) {
            val itemCharged = MagneticsPlatform.chargeContainerSlotItem(this, SLOT_TARGET, remainingEnergy)
            if (itemCharged > 0) {
                remainingEnergy -= itemCharged
                setChanged()
            }
        }

        if (remainingEnergy > 0) {
            for (direction in Direction.entries) {
                if (remainingEnergy <= 0) break
                val neighborPos = worldPosition.relative(direction)
                val pushed = MagneticsPlatform.pushEnergyToNeighbor(
                    serverLevel,
                    neighborPos,
                    direction.opposite,
                    remainingEnergy,
                )
                if (pushed > 0) {
                    remainingEnergy -= pushed
                }
            }
        }
    }

    override fun getDefaultName(): Component =
        Component.translatable("container.magnetics.lightning_arrester")

    override fun getItems(): NonNullList<ItemStack> = items

    override fun setItems(items: NonNullList<ItemStack>) {
        this.items = items
    }

    override fun getContainerSize(): Int = CONTAINER_SIZE

    override fun getMaxStackSize(): Int = 1

    override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean =
        slot == SLOT_TARGET && canAcceptStack(level, stack)

    override fun getSlotsForFace(side: Direction): IntArray = ACCESSIBLE_SLOTS

    override fun canPlaceItemThroughFace(slot: Int, stack: ItemStack, direction: Direction?): Boolean =
        canPlaceItem(slot, stack)

    override fun canTakeItemThroughFace(slot: Int, stack: ItemStack, direction: Direction): Boolean =
        slot == SLOT_TARGET

    override fun createMenu(containerId: Int, playerInventory: Inventory): AbstractContainerMenu =
        LightningArresterMenu(containerId, playerInventory, this)

    override fun loadAdditional(input: ValueInput) {
        super.loadAdditional(input)
        items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY)
        ContainerHelper.loadAllItems(input, items)
    }

    override fun saveAdditional(output: ValueOutput) {
        super.saveAdditional(output)
        ContainerHelper.saveAllItems(output, items)
    }

    companion object {
        const val SLOT_TARGET = 0
        const val CONTAINER_SIZE = 1
        private const val LIGHTNING_LISTENER_RADIUS = 2
        private val ACCESSIBLE_SLOTS = intArrayOf(SLOT_TARGET)

        fun canAcceptStack(level: Level?, stack: ItemStack): Boolean =
            !stack.isEmpty && (
                LightningStrikeRecipes.matches(level, stack) ||
                    MagneticsPlatform.canItemReceiveEnergy(stack)
                )
    }
}
