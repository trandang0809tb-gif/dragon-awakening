package com.dragonawakening.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class DragonConfig {
    public static final ModConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    public static final ModConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ModConfigSpec.Builder commonBuilder = new ModConfigSpec.Builder();
        COMMON = new Common(commonBuilder);
        COMMON_SPEC = commonBuilder.build();

        ModConfigSpec.Builder clientBuilder = new ModConfigSpec.Builder();
        CLIENT = new Client(clientBuilder);
        CLIENT_SPEC = clientBuilder.build();
    }

    public static class Common {
        // Damage settings
        public final ModConfigSpec.DoubleValue m1NormalDamage;
        public final ModConfigSpec.DoubleValue m1HybridDamage;
        public final ModConfigSpec.DoubleValue m1DragonDamage;
        public final ModConfigSpec.DoubleValue heatwaveDamage;
        public final ModConfigSpec.DoubleValue pincerDamage;
        public final ModConfigSpec.DoubleValue downfallDamage;
        public final ModConfigSpec.DoubleValue soarImpactDamage;

        // Cooldowns (in ticks, 20 ticks = 1 second)
        public final ModConfigSpec.IntValue heatwaveCooldown;
        public final ModConfigSpec.IntValue pincerCooldown;
        public final ModConfigSpec.IntValue downfallCooldown;
        public final ModConfigSpec.IntValue soarCooldown;
        public final ModConfigSpec.IntValue transformCooldown;

        // Range & Flight
        public final ModConfigSpec.DoubleValue heatwaveRange;
        public final ModConfigSpec.DoubleValue pincerDashRange;
        public final ModConfigSpec.DoubleValue dragonFlightSpeed;
        public final ModConfigSpec.DoubleValue hybridFlightSpeed;
        public final ModConfigSpec.DoubleValue soarDashSpeed;

        // Fury & Transformation
        public final ModConfigSpec.DoubleValue orangeFuryRegenPerSec;
        public final ModConfigSpec.DoubleValue redFuryGainPerHit;
        public final ModConfigSpec.DoubleValue hybridFuryThreshold;
        public final ModConfigSpec.DoubleValue fullDragonFuryThreshold;
        public final ModConfigSpec.DoubleValue furyDrainPerSecFull;
        public final ModConfigSpec.DoubleValue furyDrainPerSecHybrid;
        public final ModConfigSpec.DoubleValue furyLossOnHit;
        public final ModConfigSpec.DoubleValue skillFuryCost;
        public final ModConfigSpec.DoubleValue hybridDamageReduction;
        public final ModConfigSpec.DoubleValue fullDragonDamageReduction;
        public final ModConfigSpec.IntValue burnDurationSeconds;
        public final ModConfigSpec.IntValue maxTransformDurationSec;

        // Mastery milestones
        public final ModConfigSpec.IntValue masteryZ;
        public final ModConfigSpec.IntValue masteryF;
        public final ModConfigSpec.IntValue masteryX;
        public final ModConfigSpec.IntValue masteryC;
        public final ModConfigSpec.IntValue masteryV;
        public final ModConfigSpec.IntValue masterySaddle;

        // Auxiliary abilities
        public final ModConfigSpec.DoubleValue soruRange;
        public final ModConfigSpec.IntValue soruCooldownTicks;
        public final ModConfigSpec.DoubleValue soruEnergyCost;
        public final ModConfigSpec.IntValue observationMaxDodges;
        public final ModConfigSpec.IntValue observationRegenTicks;
        public final ModConfigSpec.DoubleValue observationRange;
        public final ModConfigSpec.DoubleValue armamentAttackBonusPerStage;
        public final ModConfigSpec.DoubleValue armamentDefenseBonusPerStage;

        // Performance
        public final ModConfigSpec.IntValue maxParticlesPerEffect;
        public final ModConfigSpec.DoubleValue guardianRepeatDropChance;
        public final ModConfigSpec.DoubleValue shrineSpawnChance;
        public final ModConfigSpec.DoubleValue nestSpawnChance;

        public Common(ModConfigSpec.Builder builder) {
            builder.push("damage");
            m1NormalDamage = builder.defineInRange("m1NormalDamage", 6.0, 1.0, 100.0);
            m1HybridDamage = builder.defineInRange("m1HybridDamage", 10.0, 1.0, 150.0);
            m1DragonDamage = builder.defineInRange("m1DragonDamage", 14.0, 1.0, 200.0);
            heatwaveDamage = builder.defineInRange("heatwaveDamage", 22.0, 1.0, 300.0);
            pincerDamage = builder.defineInRange("pincerDamage", 18.0, 1.0, 300.0);
            downfallDamage = builder.defineInRange("downfallDamage", 26.0, 1.0, 300.0);
            soarImpactDamage = builder.defineInRange("soarImpactDamage", 12.0, 1.0, 200.0);
            builder.pop();

            builder.push("cooldowns");
            heatwaveCooldown = builder.defineInRange("heatwaveCooldownTicks", 140, 10, 2400);
            pincerCooldown = builder.defineInRange("pincerCooldownTicks", 180, 10, 2400);
            downfallCooldown = builder.defineInRange("downfallCooldownTicks", 300, 20, 3600);
            soarCooldown = builder.defineInRange("soarCooldownTicks", 120, 10, 2400);
            transformCooldown = builder.defineInRange("transformCooldownTicks", 60, 0, 1200);
            builder.pop();

            builder.push("movement_and_range");
            heatwaveRange = builder.defineInRange("heatwaveRange", 42.0, 8.0, 128.0);
            pincerDashRange = builder.defineInRange("pincerDashRange", 18.0, 4.0, 48.0);
            dragonFlightSpeed = builder.defineInRange("dragonFlightSpeed", 1.35, 0.3, 4.0);
            hybridFlightSpeed = builder.defineInRange("hybridFlightSpeed", 0.95, 0.3, 3.0);
            soarDashSpeed = builder.defineInRange("soarDashSpeed", 2.2, 0.5, 5.0);
            builder.pop();

            builder.push("fury_and_transformation");
            orangeFuryRegenPerSec = builder.defineInRange("orangeFuryRegenPerSec", 2.5, 0.0, 50.0);
            redFuryGainPerHit = builder.defineInRange("redFuryGainPerHit", 8.0, 0.5, 50.0);
            hybridFuryThreshold = builder.defineInRange("hybridFuryThreshold", 35.0, 5.0, 100.0);
            fullDragonFuryThreshold = builder.defineInRange("fullDragonFuryThreshold", 70.0, 10.0, 100.0);
            furyDrainPerSecFull = builder.defineInRange("furyDrainPerSecFull", 2.2, 0.1, 20.0);
            furyDrainPerSecHybrid = builder.defineInRange("furyDrainPerSecHybrid", 1.0, 0.0, 20.0);
            furyLossOnHit = builder.defineInRange("furyLossOnHit", 2.5, 0.0, 25.0);
            skillFuryCost = builder.defineInRange("skillFuryCost", 6.0, 0.0, 40.0);
            hybridDamageReduction = builder.defineInRange("hybridDamageReduction", 0.25, 0.0, 0.75);
            fullDragonDamageReduction = builder.defineInRange("fullDragonDamageReduction", 0.45, 0.0, 0.85);
            burnDurationSeconds = builder.defineInRange("burnDurationSeconds", 4, 1, 20);
            maxTransformDurationSec = builder.defineInRange("maxTransformDurationSec", 300, 30, 3600);
            builder.pop();

            builder.push("mastery");
            masteryZ = builder.defineInRange("masteryZ", 1, 0, 500);
            masteryF = builder.defineInRange("masteryF", 75, 0, 500);
            masteryX = builder.defineInRange("masteryX", 150, 0, 500);
            masteryC = builder.defineInRange("masteryC", 250, 0, 500);
            masteryV = builder.defineInRange("masteryV", 350, 0, 500);
            masterySaddle = builder.defineInRange("masterySaddle", 500, 0, 600);
            builder.pop();

            builder.push("auxiliary_abilities");
            soruRange = builder.defineInRange("soruRange", 10.0, 4.0, 24.0);
            soruCooldownTicks = builder.defineInRange("soruCooldownTicks", 300, 20, 1200);
            soruEnergyCost = builder.defineInRange("soruEnergyCost", 15.0, 0.0, 100.0);
            observationMaxDodges = builder.defineInRange("observationMaxDodges", 5, 1, 15);
            observationRegenTicks = builder.defineInRange("observationRegenTicks", 240, 40, 1200);
            observationRange = builder.defineInRange("observationRange", 32.0, 8.0, 64.0);
            armamentAttackBonusPerStage = builder.defineInRange("armamentAttackBonusPerStage", 2.0, 0.5, 10.0);
            armamentDefenseBonusPerStage = builder.defineInRange("armamentDefenseBonusPerStage", 0.06, 0.01, 0.15);
            builder.pop();

            builder.push("performance");
            maxParticlesPerEffect = builder.defineInRange("maxParticlesPerEffect", 24, 4, 80);
            builder.pop();

            builder.push("survival_acquisition");
            guardianRepeatDropChance = builder.defineInRange("guardianRepeatDropChance", 0.12, 0.01, 1.0);
            shrineSpawnChance = builder.defineInRange("shrineSpawnChance", 0.25, 0.01, 1.0);
            nestSpawnChance = builder.defineInRange("nestSpawnChance", 0.28, 0.01, 1.0);
            builder.pop();
        }
    }

    public static class Client {
        public final ModConfigSpec.BooleanValue showHud;
        public final ModConfigSpec.DoubleValue hudScale;
        public final ModConfigSpec.IntValue hudOffsetX;
        public final ModConfigSpec.IntValue hudOffsetY;
        public final ModConfigSpec.IntValue vfxQuality; // 0 = Low, 1 = Medium, 2 = High
        public final ModConfigSpec.IntValue armamentAuraColorHex;

        public Client(ModConfigSpec.Builder builder) {
            builder.push("hud");
            showHud = builder.define("showHud", true);
            hudScale = builder.defineInRange("hudScale", 1.0, 0.6, 1.8);
            hudOffsetX = builder.defineInRange("hudOffsetX", 10, 0, 1000);
            hudOffsetY = builder.defineInRange("hudOffsetY", 10, 0, 600);
            builder.pop();

            builder.push("visuals");
            vfxQuality = builder.comment("0 = Low (minimal particles), 1 = Medium, 2 = High")
                    .defineInRange("vfxQuality", 2, 0, 2);
            armamentAuraColorHex = builder.comment("RGB hex color for Armament Haki aura tint (default: dark obsidian)")
                    .defineInRange("armamentAuraColorHex", 0x1A1025, 0x000000, 0xFFFFFF);
            builder.pop();
        }
    }
}
