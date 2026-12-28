package br.com.cinema;

import br.com.cinema.block.ModBlocks;
import br.com.cinema.config.CinemaConfig;
import br.com.cinema.gui.CinemaGuiHandler;
import br.com.cinema.proxy.CommonProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraft.util.ResourceLocation;
import br.com.cinema.tile.TileEntityCinemaScreen;

@Mod(modid = CinemaMod.MODID, name = CinemaMod.NAME, version = CinemaMod.VERSION,
     acceptedMinecraftVersions = "[1.12.2]")
public class CinemaMod {
    public static final String MODID = "minecraftcinema";
    public static final String NAME = "Minecraft Cinema";
    public static final String VERSION = "1.0.0";

    @Mod.Instance(MODID)
    public static CinemaMod INSTANCE;

    @SidedProxy(clientSide = "br.com.cinema.proxy.ClientProxy",
                serverSide = "br.com.cinema.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        CinemaConfig.load(event.getModConfigurationDirectory());
        GameRegistry.registerTileEntity(TileEntityCinemaScreen.class,
                new ResourceLocation(MODID, "cinema_screen"));
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new CinemaGuiHandler());
        proxy.preInit();
    }
}
