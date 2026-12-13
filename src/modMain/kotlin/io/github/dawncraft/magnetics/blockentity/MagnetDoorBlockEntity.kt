package io.github.dawncraft.magnetics.blockentity

import io.github.dawncraft.magnetics.component.ModDataComponents
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderGetter
import net.minecraft.core.component.DataComponentGetter
import net.minecraft.core.component.DataComponentMap
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput

class MagnetDoorBlockEntity(
    pos: BlockPos,
    state: BlockState,
) : BlockEntity(ModBlockEntities.MAGNET_DOOR.get(), pos, state) {

    private var storedLockUuid: String? = null

    var lockUuid: String?
        get() = storedLockUuid
        set(value) {
            storedLockUuid = value?.takeIf { it.isNotEmpty() }
            setChanged()
        }

    val isLocked: Boolean
        get() = !storedLockUuid.isNullOrEmpty()

    fun clearLockUuid() {
        lockUuid = null
    }

    override fun loadAdditional(input: ValueInput) {
        super.loadAdditional(input)
        storedLockUuid = input.getString(TAG_DOOR_UUID).orElse(null)?.takeIf { it.isNotEmpty() }
    }

    override fun saveAdditional(output: ValueOutput) {
        super.saveAdditional(output)
        val currentUuid = storedLockUuid
        if (!currentUuid.isNullOrEmpty()) {
            output.putString(TAG_DOOR_UUID, currentUuid)
        }
    }

    override fun getUpdateTag(registries: HolderGetter.Provider): CompoundTag =
        saveCustomOnly(registries)

    override fun getUpdatePacket(): Packet<ClientGamePacketListener> =
        ClientboundBlockEntityDataPacket.create(this)

    override fun applyImplicitComponents(componentInput: DataComponentGetter) {
        super.applyImplicitComponents(componentInput)
        val stackUuid = componentInput.get(ModDataComponents.DOOR_LOCK_UUID.get())
        if (!stackUuid.isNullOrEmpty()) {
            storedLockUuid = stackUuid
        }
    }

    override fun collectImplicitComponents(components: DataComponentMap.Builder) {
        super.collectImplicitComponents(components)
        val currentUuid = storedLockUuid
        if (!currentUuid.isNullOrEmpty()) {
            components.set(ModDataComponents.DOOR_LOCK_UUID.get(), currentUuid)
        }
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun removeComponentsFromTag(output: ValueOutput) {
        output.discard(TAG_DOOR_UUID)
    }

    companion object {
        private const val TAG_DOOR_UUID = "DoorUUID"
    }
}
