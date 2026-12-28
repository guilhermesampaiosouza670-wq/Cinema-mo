package br.com.cinema.block;

import br.com.cinema.CinemaMod;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = CinemaMod.MODID)
public final class ModBlocks {
    public static final BlockCinemaScreen CINEMA_SCREEN = new BlockCinemaScreen();

    private ModBlocks() {
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(CINEMA_SCREEN);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(new ItemBlock(CINEMA_SCREEN)
                .setRegistryName(CINEMA_SCREEN.getRegistryName()));
    }
}
