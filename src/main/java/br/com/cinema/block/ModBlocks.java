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
    public static final BlockCinemaSofa CINEMA_SOFA = new BlockCinemaSofa();

    private ModBlocks() {
    }

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(CINEMA_SCREEN);
        event.getRegistry().register(CINEMA_SOFA);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(new ItemBlock(CINEMA_SCREEN)
                .setRegistryName(CINEMA_SCREEN.getRegistryName()));
        event.getRegistry().register(new ItemBlock(CINEMA_SOFA)
                .setRegistryName(CINEMA_SOFA.getRegistryName()));
    }
}
