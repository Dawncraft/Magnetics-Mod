package io.github.dawncraft.magnetics.compat

import dan200.computercraft.api.lua.IArguments
import dan200.computercraft.api.lua.ILuaContext
import dan200.computercraft.api.lua.LuaException
import dan200.computercraft.api.lua.MethodResult
import dan200.computercraft.api.peripheral.IComputerAccess
import dan200.computercraft.api.peripheral.IDynamicPeripheral
import dan200.computercraft.api.peripheral.IPeripheral
import io.github.dawncraft.magnetics.blockentity.PosTerminalBlockEntity

class PosTerminalPeripheral(
    private val terminal: PosTerminalBlockEntity,
) : IDynamicPeripheral {

    override fun getType(): String = PosTerminalBlockEntity.PERIPHERAL_TYPE

    override fun getMethodNames(): Array<String> = PosTerminalBlockEntity.PERIPHERAL_METHODS

    @Throws(LuaException::class)
    override fun callMethod(
        computer: IComputerAccess,
        context: ILuaContext,
        method: Int,
        arguments: IArguments,
    ): MethodResult {
        if (terminal.getLinkedComputerId() != computer.id.toString()) {
            throw LuaException("Not connect to this computer!")
        }
        val args = Array(arguments.count()) { index -> arguments.get(index) }
        val methodName = PosTerminalBlockEntity.PERIPHERAL_METHODS[method]
        return context.executeMainThreadTask {
            try {
                terminal.invokePeripheralMethod(methodName, *args)
            } catch (e: LuaException) {
                throw e
            } catch (e: Throwable) {
                throw LuaException(e.message)
            }
        }
    }

    override fun attach(computer: IComputerAccess) {
        terminal.addComputer(computer.id.toString())
    }

    override fun detach(computer: IComputerAccess) {
        terminal.removeComputer(computer.id.toString())
    }

    override fun equals(other: IPeripheral?): Boolean =
        other is PosTerminalPeripheral && terminal === other.terminal

    override fun hashCode(): Int = System.identityHashCode(terminal)

    override fun getTarget(): Any = terminal
}
