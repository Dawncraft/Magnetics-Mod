package io.github.dawncraft.magnetics.neoforge.compat

import dan200.computercraft.api.peripheral.PeripheralCapability
import io.github.dawncraft.magnetics.blockentity.ModBlockEntities
import io.github.dawncraft.magnetics.compat.PosTerminalPeripheral
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent

internal object MagneticsNeoForgeCcCompat {
    fun registerCapabilities(event: RegisterCapabilitiesEvent) {
        event.registerBlockEntity(
            PeripheralCapability.get(),
            ModBlockEntities.POS_TERMINAL.get(),
        ) { terminal, _ ->
            PosTerminalPeripheral(terminal)
        }
    }
}
