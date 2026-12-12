package io.github.dawncraft.magnetics.compat;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.ILuaContext;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.peripheral.IComputerAccess;
import dan200.computercraft.api.peripheral.IDynamicPeripheral;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.PeripheralCapability;
import io.github.dawncraft.magnetics.tileentity.ModTileEntities;
import io.github.dawncraft.magnetics.tileentity.TileEntityPosTerminal;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * CC: Tweaked peripheral compatibility for POS Terminal.
 *
 * @author QingChenW
 */
public class CCCompat
{
    public static void registerCapabilities(RegisterCapabilitiesEvent event)
    {
        event.registerBlockEntity(
                PeripheralCapability.get(),
                ModTileEntities.POS_TERMINAL.get(),
                (terminal, side) -> new PosTerminalPeripheral(terminal)
        );
    }

    private static class PosTerminalPeripheral implements IDynamicPeripheral
    {
        private final TileEntityPosTerminal terminal;

        public PosTerminalPeripheral(TileEntityPosTerminal terminal)
        {
            this.terminal = terminal;
        }

        @Nonnull
        @Override
        public String getType()
        {
            return TileEntityPosTerminal.DEVICE_NAME;
        }

        @Nonnull
        @Override
        public String[] getMethodNames()
        {
            return TileEntityPosTerminal.METHOD_NAMES;
        }

        @Nonnull
        @Override
        public MethodResult callMethod(@Nonnull IComputerAccess computer, @Nonnull ILuaContext context, int method, @Nonnull IArguments arguments) throws LuaException
        {
            try
            {
                if (!this.terminal.getConnected().equals(String.valueOf(computer.getID())))
                {
                    throw new LuaException("Not connect to this computer!");
                }
                Object[] args = new Object[arguments.count()];
                for (int i = 0; i < args.length; ++i)
                {
                    args[i] = arguments.get(i);
                }
                return MethodResult.of(this.terminal.invokeMethod(TileEntityPosTerminal.METHOD_NAMES[method], args));
            }
            catch (LuaException e)
            {
                throw e;
            }
            catch (Exception e)
            {
                throw new LuaException(e.getMessage());
            }
        }

        @Override
        public void attach(@Nonnull IComputerAccess computer)
        {
            this.terminal.addComputer(String.valueOf(computer.getID()));
        }

        @Override
        public void detach(@Nonnull IComputerAccess computer)
        {
            this.terminal.removeComputer(String.valueOf(computer.getID()));
        }

        @Override
        public boolean equals(@Nullable IPeripheral other)
        {
            return other instanceof PosTerminalPeripheral && this.terminal == ((PosTerminalPeripheral) other).terminal;
        }
    }
}
