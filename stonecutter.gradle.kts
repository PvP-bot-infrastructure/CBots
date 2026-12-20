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
        }
    }
}

tasks.register("chiseledBuild") {
    group = "build"
    description = "Builds jars for every supported Minecraft version."
    dependsOn(stonecutter.tasks.named("build").map { it.values })
}
