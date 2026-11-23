package ru.vaneck.disappeared;

import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.Minecraft;
import ru.vaneck.disappeared.animation.GhostEffect;
import ru.vaneck.disappeared.keys.DisappearedKeys;
import ru.vaneck.disappeared.platform.Services;

public class DisappearedFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        DisappearedCommon.init();

        ClientTickEvents.END_CLIENT_TICK.register(c -> DisappearedKeys.handleKeys());

        DisappearedKeys.KEY_MAPPINGS.forEach(KeyBindingHelper::registerKeyBinding);

        ClientEntityEvents.ENTITY_UNLOAD.register((entity, l) -> {
            DisappearedCommon.disappear(entity);
        });

        ClientEntityEvents.ENTITY_LOAD.register(((entity, level) -> {
            DisappearedCommon.appear(entity);
        }));

        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((client, level) -> {
            GhostEffect.clearAll();
            DisappearedCommon.updateDistances(null);
        });

        if (Services.PLATFORM.isDevelopmentEnvironment()) {
            ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
                dispatcher.register(
                        ClientCommandManager.literal("disappeared").then(
                                ClientCommandManager.argument("lifeTime", LongArgumentType.longArg())
                                        .executes(context -> {
                                            GhostEffect.submitGhost(Minecraft.getInstance().player, LongArgumentType.getLong(context, "lifeTime"));
                                            return 1;
                                        })
                        )
                );
                dispatcher.register(
                        ClientCommandManager.literal("disapClear")
                                .executes(context -> {
                                    GhostEffect.clearAll();
                                    return 1;
                                })
                );
                dispatcher.register(
                        ClientCommandManager.literal("disappearedReversed").then(
                                ClientCommandManager.argument("lifeTime", LongArgumentType.longArg())
                                        .then(ClientCommandManager.argument("musicMob", StringArgumentType.word())
                                                .suggests((context, builder) -> {
                                                    builder.suggest("true");
                                                    builder.suggest("false");
                                                    return builder.buildFuture();
                                                }).executes(context -> {
                                                    GhostEffect.submitReversedGhost(Minecraft.getInstance().player, LongArgumentType.getLong(context, "lifeTime"), Boolean.parseBoolean(StringArgumentType.getString(context, "musicMob")));
                                                    return 1;
                                                })
                                        )

                        )
                );
            });
        }
    }
}
