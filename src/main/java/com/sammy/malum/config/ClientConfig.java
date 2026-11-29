package com.sammy.malum.config;


import com.sammy.malum.client.screen.codex.helper.*;
import net.neoforged.fml.config.ModConfig;
import team.lodestar.lodestone.modules.core.config.ConfigValueHolder;
import team.lodestar.lodestone.modules.core.config.LodestoneConfig;
import team.lodestar.lodestone.modules.core.config.LodestoneConfigHolder;

public class ClientConfig extends LodestoneConfig {

    public static final LodestoneConfigHolder<ClientConfig> HOLDER = new LodestoneConfigHolder<>(ModConfig.Type.CLIENT, ClientConfig::new);
    public static final ClientConfig CONFIG = HOLDER.getConfig();


    public ConfigValueHolder<CodexTextHelper.BookTheme> BOOK_THEME = create("client.codex", (builder ->
            builder.comment("What theme should the encyclopedia arcana be in?")
                    .defineEnum("bookTheme", CodexTextHelper.BookTheme.DEFAULT)));

    public ConfigValueHolder<Boolean> scrollDirection = create("client.codex", (builder ->
            builder.comment("Should the scroll direction be reversed in the encyclopedia arcana entry screen? This simply affects how you move through pages in an entry.")
                    .define("scrollDirection", false)));

    public ConfigValueHolder<Integer> scarfLength = create("client.scarf", (builder ->
            builder.comment("How long should the Malignant Stronghold Scarf be? This value will affect all rendered scarves, not just the one worn by the local player.")
                    .define("scarfLength", 30)));
    public ConfigValueHolder<Double> scarfOpacity = create("client.scarf", (builder ->
            builder.comment("How visible should the Malignant Stronghold Scarf be in first person?")
                    .define("scarfOpacity", 0.4)));

    public ConfigValueHolder<Boolean> parallelWorldRendering = create("client.renderpass", (builder ->
            builder.comment("Enable or disable the parallel world renderer, used for various effects related to a certain feature. Disable if it causes framerate issues.")
                    .define("renderParallelWorld", true)));
}
