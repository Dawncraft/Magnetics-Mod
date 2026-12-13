plugins {
    alias(libs.plugins.mmp)
}

group = "io.github.dawncraft"
version = "3.0.0"

repositories {
    maven {
        name = "BlameJared Maven"
        url = uri("https://maven.blamejared.com/")
        content {
            includeGroup("mezz.jei")
        }
    }
    maven {
        name = "SquidDev Maven"
        url = uri("https://maven.squiddev.cc/")
        content {
            includeGroup("cc.tweaked")
        }
    }
}

minecraft {
    minecraftVersion = libs.versions.minecraft.get()
    modId = "magnetics"

    resourceTokens.put("MOD_NAME", "Magnetics Mod")
    resourceTokens.put("MOD_LICENSE", "GPL-3.0")
    resourceTokens.put("MOD_AUTHORS", "QingChenW")
    resourceTokens.put("MOD_DESCRIPTION", "A mod adds something about magnetism into the game.")

    mods {
        mixinHotSwap = true
    }

    fabric {
        version = libs.versions.fabric.loader.get()
        adapterVersion = libs.versions.fabric.kotlin.get()
        accessWidener.set(layout.projectDirectory.file("src/fabricMain/resources/magnetics.accesswidener"))
    }
    forge {
        version = libs.versions.forge.get()
        mixinConfigs.add("magnetics.mixins.json")
    }
    neoforge {
        version = libs.versions.neoforge.get()
    }
}

dependencies {
    "fabricInclude"(libs.teamreborn.energy)
}

kotlin {
    sourceSets {
        named("modMain") {
            dependencies {
                compileOnly(libs.jei.common.api)
                compileOnly(libs.cct.core.api)
            }
        }
        matching { it.name == "fabricMain" }.configureEach {
            dependencies {
                implementation(libs.fabric.api)
                implementation(libs.teamreborn.energy)
                compileOnly(libs.jei.fabric.api)
                compileOnly(libs.cct.fabric.api)
            }
        }
        matching { it.name == "neoforgeMain" }.configureEach {
            dependencies {
                compileOnly(libs.jei.neoforge.api)
                compileOnly(libs.cct.neoforge.api)
            }
        }
    }
}
