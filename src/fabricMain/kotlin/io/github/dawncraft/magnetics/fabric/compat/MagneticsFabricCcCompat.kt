package io.github.dawncraft.magnetics.fabric.compat

import dan200.computercraft.api.peripheral.PeripheralLookup
import io.github.dawncraft.magnetics.blockentity.ModBlockEntities
import io.github.dawncraft.magnetics.compat.PosTerminalPeripheral

internal object MagneticsFabricCcCompat {
    fun register() {
        PeripheralLookup.get().registerForBlockEntity(
            { terminal, _ -> PosTerminalPeripheral(terminal) },
            ModBlockEntities.POS_TERMINAL.get(),
        )
    }
}
