package com.github.postyizhan.customnpcs_sortplus;

import com.github.postyizhan.customnpcs_sortplus.network.SortBankHandler;
import com.github.postyizhan.customnpcs_sortplus.network.SortBankMessage;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;

@Mod(
    modid = SortPlusMod.MODID,
    version = Tags.VERSION,
    name = "CustomNpcs-SortPlus",
    acceptedMinecraftVersions = "[1.7.10]")
public class SortPlusMod {

    public static final String MODID = "customnpc_sortplus";

    private static SimpleNetworkWrapper snw;

    public static SimpleNetworkWrapper getSnw() {
        if (snw == null) throw new IllegalStateException("SortPlus network not initialized");
        return snw;
    }

    @SidedProxy(
        clientSide = "com.github.postyizhan.customnpcs_sortplus.ClientProxy",
        serverSide = "com.github.postyizhan.customnpcs_sortplus.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        snw = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        snw.registerMessage(SortBankHandler.class, SortBankMessage.class, 0, Side.SERVER);
    }
}

