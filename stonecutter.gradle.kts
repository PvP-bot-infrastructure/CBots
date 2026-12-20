stonecutter active "26.3" /* [SC] DO NOT EDIT */

stonecutter parameters {
    properties {
        tags(current.version)
    }

    replacements {
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }

        string(current.parsed < "26.2") {
            replace("net.minecraft.world.entity.EntityTypes", "net.minecraft.world.entity.EntityType")
            replace("EntityTypes.PLAYER", "EntityType.PLAYER")
        }

        string(current.parsed < "26.1") {
            replace("this.isWithinAttackRange(mainHand, target.getBoundingBox(), 3.0D)",
                    "this.isWithinAttackRange(target.getBoundingBox(), 3.0D)")
            replace("this.interactOn(target, hand, entityHit.getLocation())",
                    "this.interactOn(target, hand)")
        }

        string(current.parsed < "26.3") {
            replace("success.shouldSwing()",
                    "success.swingSource() != InteractionResult.SwingSource.NONE")
            replace("InteractionResult.SwingSource.PREDICTED",
                    "InteractionResult.SwingSource.CLIENT")
            replace("setPermanentlyInvulnerable(false)", "setInvulnerable(false)")
        }

        string(current.parsed >= "26.4") {
            replace("Commands.LEVEL_GAMEMASTERS",
                    "net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS")
            replace("com.mojang.brigadier.arguments.FloatArgumentType",
                    "net.minecraft.commands.arguments.FloatArgument")
            replace("FloatArgumentType", "FloatArgument")
            replace("com.mojang.brigadier.arguments.IntegerArgumentType",
                    "net.minecraft.commands.arguments.IntegerArgument")
            replace("IntegerArgumentType", "IntegerArgument")
            replace("com.mojang.brigadier.arguments.StringArgumentType",
                    "net.minecraft.commands.arguments.StringArgument")
            replace("StringArgumentType", "StringArgument")
            replace("private static final SuggestionProvider<CommandSourceStack> BOT_NAMES = (context, builder) -> suggestBotNames(builder);",
                    "private static final SuggestionProvider<CommandSourceStack> BOT_NAMES = net.minecraft.commands.suggestions.SuggestionProviders.serverOnly((server, context, builder) -> suggestBotNames(builder));")
        }
    }
}

tasks.register("chiseledBuild") {
    group = "build"
    description = "Builds jars for every supported Minecraft version."
    dependsOn(stonecutter.tasks.named("build").map { it.values })
}

// Bare `gradlew runClient` / `gradlew runServer` should launch only the active 26.3 version,
// while `:1.21.11:runServer` etc. keep working as explicit version paths.
tasks.register("runClient") {
    group = "fabric"
    description = "Runs the Minecraft client for 26.3"
    dependsOn(":26.3:runClient")
}
tasks.register("runServer") {
    group = "fabric"
    description = "Runs the Minecraft server for 26.3"
    dependsOn(":26.3:runServer")
}
