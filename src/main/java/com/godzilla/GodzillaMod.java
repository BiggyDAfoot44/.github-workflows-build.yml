package com.godzilla;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Stage 1: /godzilla become <player>
 *  - operators only
 *  - refuses with a "turn on VR mode" message if the player is not in VR (Vivecraft)
 *  - for now, success just prints a message. The Godzilla model, roar,
 *    laser and block throwing get added in later stages.
 */
public class GodzillaMod implements ModInitializer {
    public static final String MOD_ID = "godzilla";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(
                Commands.literal("godzilla")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("become")
                        .then(Commands.argument("target", EntityArgument.player())
                            .executes(context -> {
                                ServerPlayer target = EntityArgument.getPlayer(context, "target");
                                return become(context.getSource(), target);
                            })))));
        LOGGER.info("Godzilla mod loaded.");
    }

    private static int become(CommandSourceStack source, ServerPlayer target) {
        VrCheck.Result vr = VrCheck.check(target);

        if (vr == VrCheck.Result.NOT_VR) {
            source.sendFailure(Component.literal(
                "You can't become Godzilla yet: VR mode is off. "
                + "Turn on VR mode (Vivecraft settings / main menu), then run /godzilla become again."));
            return 0;
        }
        if (vr == VrCheck.Result.UNKNOWN) {
            source.sendFailure(Component.literal(
                "Couldn't check VR status. Make sure Vivecraft is installed on the host and on your client "
                + "and VR mode is on, then try again."));
            return 0;
        }

        source.sendSuccess(() -> Component.literal(
            "ROOOAR! " + target.getName().getString() + " is now Godzilla! (model and powers come in later stages)"), true);
        return 1;
    }
}
