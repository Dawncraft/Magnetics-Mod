package io.github.dawncraft.magnetics.blockentity

import com.mojang.serialization.Codec
import io.github.dawncraft.magnetics.api.item.MagneticCard
import io.github.dawncraft.magnetics.container.PosTerminalMenu
import io.github.dawncraft.magnetics.sound.ModSoundEvents
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderGetter
import net.minecraft.core.NonNullList
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.ListTag
import net.minecraft.nbt.StringTag
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.sounds.SoundSource
import net.minecraft.world.ContainerHelper
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class PosTerminalBlockEntity(
    pos: BlockPos,
    state: BlockState,
) : BaseContainerBlockEntity(ModBlockEntities.POS_TERMINAL.get(), pos, state) {

    private var items: NonNullList<ItemStack> = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY)

    var lastSwipedCard: ItemStack = ItemStack.EMPTY
        private set

    private val availableComputers = LinkedHashSet<String>()
    private var linkedComputerId: String = ""

    fun onCardSwiped(player: Player, cardStack: ItemStack) {
        player.level().playSound(
            null,
            blockPos,
            ModSoundEvents.POS_TERMINAL_SWIPE.get(),
            SoundSource.BLOCKS,
            1.0f,
            1.0f,
        )
        lastSwipedCard = cardStack.copy()
        setChanged()
        syncToClients()
    }

    fun getInsertedCard(): ItemStack = items[SLOT_CARD]

    fun hasCard(): Boolean = items[SLOT_CARD].item is MagneticCard

    fun readCardData(key: String): String? {
        val stack = items[SLOT_CARD]
        val card = stack.item as? MagneticCard ?: return null
        return card.getCardData(stack, key)
    }

    fun writeCardData(key: String, value: String): Boolean {
        val stack = items[SLOT_CARD]
        val card = stack.item as? MagneticCard ?: return false
        card.setCardData(stack, key, value)
        setChanged()
        return true
    }

    override fun getDefaultName(): Component =
        Component.translatable("container.magnetics.pos_terminal")

    override fun getItems(): NonNullList<ItemStack> = items

    override fun setItems(items: NonNullList<ItemStack>) {
        this.items = items
    }

    override fun getContainerSize(): Int = CONTAINER_SIZE

    override fun getMaxStackSize(): Int = 1

    override fun canPlaceItem(slot: Int, stack: ItemStack): Boolean =
        slot == SLOT_CARD && stack.item is MagneticCard

    override fun createMenu(containerId: Int, playerInventory: Inventory): AbstractContainerMenu =
        PosTerminalMenu(containerId, playerInventory, this)

    override fun getUpdateTag(registries: HolderGetter.Provider): CompoundTag =
        saveCustomOnly(registries).apply {
            if (availableComputers.isNotEmpty()) {
                val listTag = ListTag()
                availableComputers.forEach { listTag.add(StringTag.valueOf(it)) }
                put(TAG_COMPUTER_LIST, listTag)
            }
        }

    override fun getUpdatePacket(): Packet<ClientGamePacketListener> =
        ClientboundBlockEntityDataPacket.create(this)

    fun syncToClients() {
        val currentLevel = level
        if (currentLevel != null && !currentLevel.isClientSide) {
            val state = blockState
            currentLevel.sendBlockUpdated(blockPos, state, state, Block.UPDATE_CLIENTS)
        }
    }

    override fun loadAdditional(input: ValueInput) {
        super.loadAdditional(input)
        items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY)
        ContainerHelper.loadAllItems(input, items)
        lastSwipedCard = input.read(TAG_LAST_CARD, ItemStack.CODEC).orElse(ItemStack.EMPTY)
        linkedComputerId = input.getStringOr(TAG_CONNECTED_ID, "")
        availableComputers.clear()
        input.list(TAG_COMPUTER_LIST, Codec.STRING).ifPresent { list ->
            list.forEach(availableComputers::add)
        }
    }

    override fun saveAdditional(output: ValueOutput) {
        super.saveAdditional(output)
        ContainerHelper.saveAllItems(output, items)
        if (!lastSwipedCard.isEmpty) {
            output.store(TAG_LAST_CARD, ItemStack.CODEC, lastSwipedCard)
        }
        output.putString(TAG_CONNECTED_ID, linkedComputerId)
    }

    fun getComputerIds(): List<String> = ArrayList(availableComputers)

    fun addComputer(computerId: String) {
        val server = level?.server
        if (server != null && !server.isSameThread) {
            server.execute { addComputer(computerId) }
            return
        }
        if (availableComputers.add(computerId)) {
            syncToClients()
        }
    }

    fun removeComputer(computerId: String) {
        val server = level?.server
        if (server != null && !server.isSameThread) {
            server.execute { removeComputer(computerId) }
            return
        }
        if (availableComputers.remove(computerId)) {
            syncToClients()
        }
    }

    fun getLinkedComputerId(): String = linkedComputerId

    fun setLinkedComputerId(computerId: String) {
        linkedComputerId = computerId
        setChanged()
        syncToClients()
    }

    fun invokePeripheralMethod(methodName: String, vararg args: Any?): Array<Any?> =
        when (methodName) {
            "hasCard" -> {
                require(args.isEmpty()) { "bad argument (no args expected)" }
                arrayOf(hasCard())
            }
            "readCard" -> {
                val key = args.singleOrNull() as? String
                    ?: throw IllegalArgumentException("bad argument (string expected)")
                arrayOf(readCardData(key))
            }
            "writeCard" -> {
                if (args.size == 2 && args[0] is String && args[1] is String) {
                    arrayOf(writeCardData(args[0] as String, args[1] as String))
                } else {
                    throw IllegalArgumentException("bad argument (string, string expected)")
                }
            }
            else -> throw NoSuchMethodError(methodName)
        }

    companion object {
        const val SLOT_CARD = 0
        const val PERIPHERAL_TYPE: String = "pos_terminal"

        @JvmField
        val PERIPHERAL_METHODS: Array<String> = arrayOf("hasCard", "readCard", "writeCard")

        private const val CONTAINER_SIZE = 1
        private const val TAG_LAST_CARD = "Last"
        private const val TAG_CONNECTED_ID = "Connect"
        private const val TAG_COMPUTER_LIST = "List"
    }
}
