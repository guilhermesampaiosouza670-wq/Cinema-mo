package br.com.cinema.entity;

import br.com.cinema.CinemaMod;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

@Mod.EventBusSubscriber(modid = CinemaMod.MODID)
public final class ModEntities {
    private ModEntities() {
    }

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
        event.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntityCinemaSeat.class)
                .id(new ResourceLocation(CinemaMod.MODID, "cinema_seat"), 1)
                .name("cinema_seat")
                .tracker(64, 1, true)
                .build());
    }
}
