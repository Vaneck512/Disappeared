package ru.vaneck.disappeared;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.LongArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.commands.TimeCommand;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import ru.vaneck.disappeared.animation.GhostEffect;
import ru.vaneck.disappeared.integration.cloth.ClothConfig;
import ru.vaneck.disappeared.integration.cloth.ClothConfigHelper;
import ru.vaneck.disappeared.keys.DisappearedKeys;
import ru.vaneck.disappeared.platform.Services;
import ru.vaneck.disappeared.screen.SettingsGui;

@Mod(DisappearedConstants.MOD_ID)
public class DisappearedNeoforge {

    public DisappearedNeoforge(IEventBus eventBus) {

        DisappearedConstants.LOG.info("Hello NeoForge world!");
        DisappearedCommon.init();
        
        ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class, () -> ((container, modListScreen) -> {
            if (ClothConfig.isClothLoaded())
                return ClothConfigHelper.createScreen(modListScreen);
            return new SettingsGui(modListScreen, true);
        }));
    }

    @EventBusSubscriber(modid = DisappearedConstants.MOD_ID, value = Dist.CLIENT)
    public static class ClientEvents {

        @SubscribeEvent
        public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
            DisappearedKeys.KEY_MAPPINGS.forEach(event::register);
        }

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            DisappearedKeys.handleKeys();
        }

        @SubscribeEvent
        public static void onEntityLoad(EntityJoinLevelEvent event) {
            Entity entity = event.getEntity();
            if (entity.level().isClientSide() && event.getLevel().isClientSide()) {
                DisappearedCommon.appear(entity);
            }
        }

        @SubscribeEvent
        public static void onEntityUnload(EntityLeaveLevelEvent event) {
            Entity entity = event.getEntity();
            if (entity.level().isClientSide() && event.getLevel().isClientSide()) {
                DisappearedCommon.disappear(entity);
            }
        }

        @SubscribeEvent
        public static void onClientChangeLevel(ClientPlayerNetworkEvent.LoggingIn event) {
            DisappearedCommon.updateDistances(null);
            GhostEffect.clearAll();
        }

    }

    @EventBusSubscriber(value = Dist.CLIENT, modid = DisappearedConstants.MOD_ID)
    public static class Events {
        @SubscribeEvent
        public static void onCommandRegistrationCallback(RegisterCommandsEvent event) {
            if (Services.PLATFORM.isDevelopmentEnvironment()) {
                CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

                dispatcher.register(
                        Commands.literal("disappeared").then(
                                Commands.argument("lifeTime", LongArgument.longArg())
                                        .executes(context -> {
                                            GhostEffect.submitGhost(Minecraft.getInstance().player, LongArgument.getLong(context, "lifeTime"));
                                            return 1;
                                        })
                        )
                );
                dispatcher.register(
                        Commands.literal("disapClear")
                                .executes(context -> {
                                    GhostEffect.clearAll();
                                    return 1;
                                })
                );
                dispatcher.register(
                        Commands.literal("disappearedReversed").then(
                                Commands.argument("lifeTime", LongArgument.longArg())
                                        .then(Commands.argument("musicMob", StringArgument.word())
                                                /*.suggests((context, builder) -> {
                                                    builder.suggest("true");
                                                    builder.suggest("false");
                                                    return builder.buildFuture();
                                                })*/.executes(context -> {
                                                    GhostEffect.submitReversedGhost(Minecraft.getInstance().player, LongArgument.getLong(context, "lifeTime"), Boolean.parseBoolean(StringArgument.getString(context, "musicMob")));
                                                    return 1;
                                                })
                                        )

                        )
                );
            }
        }
    }
}