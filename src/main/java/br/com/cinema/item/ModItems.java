package br.com.cinema.item;

import br.com.cinema.CinemaMod;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = CinemaMod.MODID)
public final class ModItems {
    public static final ItemCinemaRemote TV_REMOTE = new ItemCinemaRemote();

    private ModItems() {
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(TV_REMOTE);
    }
}
