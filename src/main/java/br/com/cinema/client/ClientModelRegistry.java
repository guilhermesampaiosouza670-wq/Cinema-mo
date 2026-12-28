package br.com.cinema.client;

import br.com.cinema.CinemaMod;
import br.com.cinema.block.ModBlocks;
import br.com.cinema.item.ModItems;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = CinemaMod.MODID, value = Side.CLIENT)
public final class ClientModelRegistry {
    private ClientModelRegistry() {
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        registerBlock(ModBlocks.CINEMA_SCREEN);
        registerBlock(ModBlocks.CINEMA_SOFA);
        ResourceLocation remoteName = ModItems.TV_REMOTE.getRegistryName();
        ModelLoader.setCustomModelResourceLocation(ModItems.TV_REMOTE, 0,
                new ModelResourceLocation(remoteName, "inventory"));
    }

    private static void registerBlock(Block block) {
        Item item = Item.getItemFromBlock(block);
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(block.getRegistryName(), "inventory"));
    }
}
