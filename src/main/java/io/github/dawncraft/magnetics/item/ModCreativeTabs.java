package io.github.dawncraft.magnetics.item;

import io.github.dawncraft.magnetics.ConfigLoader;
import io.github.dawncraft.magnetics.MagneticsMod;
import io.github.dawncraft.magnetics.component.ModDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Mod's creative tabs
 *
 * @author QingChenW
 */
public class ModCreativeTabs
{
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MagneticsMod.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAGNETICS = CREATIVE_MODE_TABS.register("magnetics",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MagneticsMod.MODID))
                    .icon(() -> new ItemStack(ModItems.MAGNET.get()))
                    .displayItems((parameters, output) -> {
                        if (ConfigLoader.useSeparateCreativeTab())
                        {
                            output.accept(ModItems.MAGNET_ORE.get());
                            output.accept(ModItems.MAGNET_BLOCK.get());
                            output.accept(ModItems.MAGNET_CHEST.get());
                            output.accept(ModItems.MAGNET_RAIL.get());
                            output.accept(ModItems.LIGHTNING_ARRESTER.get());
                            output.accept(ModItems.POS_TERMINAL.get());

                            output.accept(ModItems.MAGNET_DOOR.get());
                            output.accept(ModItems.MAGNET_CARD.get());

                            output.accept(ModItems.MAGNET.get());
                            output.accept(ModItems.MAGNET_INGOT.get());
                            output.accept(ModItems.MAGNET_BALL.get());

                            output.accept(ModItems.MAGNET_AXE.get());
                            output.accept(ModItems.MAGNET_PICKAXE.get());
                            output.accept(ModItems.MAGNET_SHOVEL.get());
                            output.accept(ModItems.MAGNET_HOE.get());

                            output.accept(ModItems.MAGNET_SWORD.get());
                            output.accept(createPoweredStack(ModItems.MAGNET_SWORD.get()));
                            output.accept(ModItems.MAGNET_WAND.get());
                            output.accept(createPoweredStack(ModItems.MAGNET_WAND.get()));

                            output.accept(ModItems.MAGNET_HELMET.get());
                            output.accept(ModItems.MAGNET_CHESTPLATE.get());
                            output.accept(ModItems.MAGNET_LEGGINGS.get());
                            output.accept(ModItems.MAGNET_BOOTS.get());
                        }
                    })
                    .build());

    public static ItemStack createPoweredStack(ItemLike item)
    {
        ItemStack stack = new ItemStack(item);
        setPowered(stack, true);
        return stack;
    }

    public static void setPowered(ItemStack stack, boolean powered)
    {
        if (powered)
        {
            stack.set(ModDataComponents.POWERED.get(), true);
            stack.set(DataComponents.RARITY, Rarity.EPIC);
        }
        else
        {
            stack.remove(ModDataComponents.POWERED.get());
            stack.remove(DataComponents.RARITY);
        }
    }

    public static void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        if (ConfigLoader.useSeparateCreativeTab())
        {
            return;
        }
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS)
        {
            event.accept(ModItems.MAGNET_BLOCK);
        }
        else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS)
        {
            event.accept(ModItems.MAGNET_ORE);
        }
        else if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS)
        {
            event.accept(ModItems.MAGNET_CHEST);
            event.accept(ModItems.LIGHTNING_ARRESTER);
        }
        else if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS)
        {
            event.accept(ModItems.MAGNET_RAIL);
            event.accept(ModItems.POS_TERMINAL);
            event.accept(ModItems.MAGNET_DOOR);
            event.accept(ModItems.MAGNET_CARD);
        }
        else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS)
        {
            event.accept(ModItems.MAGNET);
            event.accept(ModItems.MAGNET_INGOT);
        }
        else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES)
        {
            event.accept(ModItems.MAGNET_BALL);
            event.accept(ModItems.MAGNET_AXE);
            event.accept(ModItems.MAGNET_PICKAXE);
            event.accept(ModItems.MAGNET_SHOVEL);
            event.accept(ModItems.MAGNET_HOE);
        }
        else if (event.getTabKey() == CreativeModeTabs.COMBAT)
        {
            event.accept(ModItems.MAGNET_SWORD);
            event.accept(createPoweredStack(ModItems.MAGNET_SWORD.get()));
            event.accept(ModItems.MAGNET_WAND);
            event.accept(createPoweredStack(ModItems.MAGNET_WAND.get()));
            event.accept(ModItems.MAGNET_HELMET);
            event.accept(ModItems.MAGNET_CHESTPLATE);
            event.accept(ModItems.MAGNET_LEGGINGS);
            event.accept(ModItems.MAGNET_BOOTS);
        }
    }
}
