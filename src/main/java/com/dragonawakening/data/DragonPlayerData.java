package com.dragonawakening.data;

import com.dragonawakening.config.DragonConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class DragonPlayerData {
    // Dragon Fruit core state
    private boolean hasDragon = false;
    private DragonVariant variant = DragonVariant.NONE;
    private boolean easternUnlocked = true;
    private boolean westernUnlocked = true;
    private DragonForm form = DragonForm.NORMAL;
    private DragonSkin easternSkin = DragonSkin.EASTERN_DEFAULT;
    private DragonSkin westernSkin = DragonSkin.WESTERN_DEFAULT;

    // Fury & Energy
    private float orangeFury = 40.0f; // 0..100, regens passively in Normal form
    private float redFury = 0.0f;     // 0..100, builds by dealing damage
    private float energy = 100.0f;    // 0..100, used by skills and Soru
    private boolean furyDraining = false;

    // Mastery (0..500+)
    private int mastery = 0;
    private int masteryExp = 0;

    // Combat & Animation states
    private int m1Combo = 0;
    private int m1ResetTimer = 0;
    private int transformAnimTimer = 0;   // >0 while transforming or detransforming
    private boolean transformingOut = false;
    private int activeTransformTicks = 0;
    private int actionAnimTimer = 0;
    private String activeActionAnim = "idle";
    private int chargeTicks = 0;
    private boolean holdingPrimary = false;
    private boolean holdingSoar = false;

    // Cooldowns (ticks)
    private int cdZ = 0;
    private int cdX = 0;
    private int cdC = 0;
    private int cdV = 0;
    private int cdF = 0;
    private int cdSoru = 0;

    // Saddle (Mastery 500)
    private boolean allowSaddleRiders = true;

    // Auxiliary abilities
    private boolean armamentActive = false;
    private int armamentStage = 1; // 1..5
    private int armamentExp = 0;

    private boolean observationActive = false;
    private int observationDodges = 5;
    private int observationRegenTimer = 0;
    private int observationDodgeFlash = 0;
    private boolean defeatedEasternGuardian = false;
    private boolean defeatedWesternGuardian = false;

    public static final Codec<DragonPlayerData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.BOOL.optionalFieldOf("hasDragon", false).forGetter(DragonPlayerData::hasDragon),
            Codec.STRING.optionalFieldOf("variant", "none").forGetter(d -> d.variant.getId()),
            Codec.BOOL.optionalFieldOf("easternUnlocked", true).forGetter(DragonPlayerData::isEasternUnlocked),
            Codec.BOOL.optionalFieldOf("westernUnlocked", true).forGetter(DragonPlayerData::isWesternUnlocked),
            Codec.INT.optionalFieldOf("form", 0).forGetter(d -> d.form.ordinal()),
            Codec.STRING.optionalFieldOf("easternSkin", DragonSkin.EASTERN_DEFAULT.getId()).forGetter(d -> d.easternSkin.getId()),
            Codec.STRING.optionalFieldOf("westernSkin", DragonSkin.WESTERN_DEFAULT.getId()).forGetter(d -> d.westernSkin.getId()),
            Codec.FLOAT.optionalFieldOf("orangeFury", 40.0f).forGetter(DragonPlayerData::getOrangeFury),
            Codec.FLOAT.optionalFieldOf("redFury", 0.0f).forGetter(DragonPlayerData::getRedFury),
            Codec.FLOAT.optionalFieldOf("energy", 100.0f).forGetter(DragonPlayerData::getEnergy),
            Codec.INT.optionalFieldOf("mastery", 0).forGetter(DragonPlayerData::getMastery),
            Codec.INT.optionalFieldOf("masteryExp", 0).forGetter(DragonPlayerData::getMasteryExp),
            Codec.BOOL.optionalFieldOf("allowSaddleRiders", true).forGetter(DragonPlayerData::isAllowSaddleRiders),
            Codec.BOOL.optionalFieldOf("armamentActive", false).forGetter(DragonPlayerData::isArmamentActive),
            Codec.INT.optionalFieldOf("armamentStage", 1).forGetter(DragonPlayerData::getArmamentStage),
            Codec.INT.optionalFieldOf("armamentExp", 0).forGetter(DragonPlayerData::getArmamentExp),
            Codec.BOOL.optionalFieldOf("observationActive", false).forGetter(DragonPlayerData::isObservationActive),
            Codec.INT.optionalFieldOf("observationDodges", 5).forGetter(DragonPlayerData::getObservationDodges),
            Codec.BOOL.optionalFieldOf("defeatedEast", false).forGetter(DragonPlayerData::hasDefeatedEasternGuardian),
            Codec.BOOL.optionalFieldOf("defeatedWest", false).forGetter(DragonPlayerData::hasDefeatedWesternGuardian)
    ).apply(inst, (hasDragon, variantId, eUnl, wUnl, formOrd, eSkinId, wSkinId,
                   oFury, rFury, energy, mastery, masteryExp, allowSaddle,
                   armActive, armStage, armExp, obsActive, obsDodges, defEast, defWest) -> {
        DragonPlayerData d = new DragonPlayerData();
        d.hasDragon = hasDragon;
        d.variant = DragonVariant.byId(variantId);
        d.easternUnlocked = eUnl;
        d.westernUnlocked = wUnl;
        d.form = DragonForm.byOrdinal(formOrd);
        d.easternSkin = DragonSkin.byId(eSkinId, DragonVariant.EASTERN);
        d.westernSkin = DragonSkin.byId(wSkinId, DragonVariant.WESTERN);
        d.orangeFury = clamp(oFury, 0, 100);
        d.redFury = clamp(rFury, 0, 100);
        d.energy = clamp(energy, 0, 100);
        d.mastery = Math.max(0, mastery);
        d.masteryExp = Math.max(0, masteryExp);
        d.allowSaddleRiders = allowSaddle;
        d.armamentActive = armActive;
        d.armamentStage = Math.max(1, Math.min(5, armStage));
        d.armamentExp = Math.max(0, armExp);
        d.observationActive = obsActive;
        d.observationDodges = Math.max(0, obsDodges);
        d.defeatedEasternGuardian = defEast;
        d.defeatedWesternGuardian = defWest;
        return d;
    }));

    public static final StreamCodec<FriendlyByteBuf, DragonPlayerData> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public DragonPlayerData decode(FriendlyByteBuf buf) {
            DragonPlayerData d = new DragonPlayerData();
            d.hasDragon = buf.readBoolean();
            d.variant = DragonVariant.byOrdinal(buf.readVarInt());
            d.easternUnlocked = buf.readBoolean();
            d.westernUnlocked = buf.readBoolean();
            d.form = DragonForm.byOrdinal(buf.readVarInt());
            d.easternSkin = DragonSkin.byOrdinal(buf.readVarInt());
            d.westernSkin = DragonSkin.byOrdinal(buf.readVarInt());
            d.orangeFury = buf.readFloat();
            d.redFury = buf.readFloat();
            d.energy = buf.readFloat();
            d.furyDraining = buf.readBoolean();
            d.mastery = buf.readVarInt();
            d.masteryExp = buf.readVarInt();
            d.m1Combo = buf.readVarInt();
            d.transformAnimTimer = buf.readVarInt();
            d.transformingOut = buf.readBoolean();
            d.actionAnimTimer = buf.readVarInt();
            d.activeActionAnim = buf.readUtf();
            d.chargeTicks = buf.readVarInt();
            d.holdingPrimary = buf.readBoolean();
            d.holdingSoar = buf.readBoolean();
            d.cdZ = buf.readVarInt();
            d.cdX = buf.readVarInt();
            d.cdC = buf.readVarInt();
            d.cdV = buf.readVarInt();
            d.cdF = buf.readVarInt();
            d.cdSoru = buf.readVarInt();
            d.allowSaddleRiders = buf.readBoolean();
            d.armamentActive = buf.readBoolean();
            d.armamentStage = buf.readVarInt();
            d.armamentExp = buf.readVarInt();
            d.observationActive = buf.readBoolean();
            d.observationDodges = buf.readVarInt();
            d.observationRegenTimer = buf.readVarInt();
            d.observationDodgeFlash = buf.readVarInt();
            return d;
        }

        @Override
        public void encode(FriendlyByteBuf buf, DragonPlayerData d) {
            buf.writeBoolean(d.hasDragon);
            buf.writeVarInt(d.variant.ordinal());
            buf.writeBoolean(d.easternUnlocked);
            buf.writeBoolean(d.westernUnlocked);
            buf.writeVarInt(d.form.ordinal());
            buf.writeVarInt(d.easternSkin.ordinal());
            buf.writeVarInt(d.westernSkin.ordinal());
            buf.writeFloat(d.orangeFury);
            buf.writeFloat(d.redFury);
            buf.writeFloat(d.energy);
            buf.writeBoolean(d.furyDraining);
            buf.writeVarInt(d.mastery);
            buf.writeVarInt(d.masteryExp);
            buf.writeVarInt(d.m1Combo);
            buf.writeVarInt(d.transformAnimTimer);
            buf.writeBoolean(d.transformingOut);
            buf.writeVarInt(d.actionAnimTimer);
            buf.writeUtf(d.activeActionAnim);
            buf.writeVarInt(d.chargeTicks);
            buf.writeBoolean(d.holdingPrimary);
            buf.writeBoolean(d.holdingSoar);
            buf.writeVarInt(d.cdZ);
            buf.writeVarInt(d.cdX);
            buf.writeVarInt(d.cdC);
            buf.writeVarInt(d.cdV);
            buf.writeVarInt(d.cdF);
            buf.writeVarInt(d.cdSoru);
            buf.writeBoolean(d.allowSaddleRiders);
            buf.writeBoolean(d.armamentActive);
            buf.writeVarInt(d.armamentStage);
            buf.writeVarInt(d.armamentExp);
            buf.writeBoolean(d.observationActive);
            buf.writeVarInt(d.observationDodges);
            buf.writeVarInt(d.observationRegenTimer);
            buf.writeVarInt(d.observationDodgeFlash);
        }
    };

    public void copyFrom(DragonPlayerData other) {
        this.hasDragon = other.hasDragon;
        this.variant = other.variant;
        this.easternUnlocked = other.easternUnlocked;
        this.westernUnlocked = other.westernUnlocked;
        this.form = other.form;
        this.easternSkin = other.easternSkin;
        this.westernSkin = other.westernSkin;
        this.orangeFury = other.orangeFury;
        this.redFury = other.redFury;
        this.energy = other.energy;
        this.furyDraining = other.furyDraining;
        this.mastery = other.mastery;
        this.masteryExp = other.masteryExp;
        this.m1Combo = other.m1Combo;
        this.transformAnimTimer = other.transformAnimTimer;
        this.transformingOut = other.transformingOut;
        this.actionAnimTimer = other.actionAnimTimer;
        this.activeActionAnim = other.activeActionAnim;
        this.chargeTicks = other.chargeTicks;
        this.holdingPrimary = other.holdingPrimary;
        this.holdingSoar = other.holdingSoar;
        this.cdZ = other.cdZ;
        this.cdX = other.cdX;
        this.cdC = other.cdC;
        this.cdV = other.cdV;
        this.cdF = other.cdF;
        this.cdSoru = other.cdSoru;
        this.allowSaddleRiders = other.allowSaddleRiders;
        this.armamentActive = other.armamentActive;
        this.armamentStage = other.armamentStage;
        this.armamentExp = other.armamentExp;
        this.observationActive = other.observationActive;
        this.observationDodges = other.observationDodges;
        this.observationRegenTimer = other.observationRegenTimer;
        this.observationDodgeFlash = other.observationDodgeFlash;
        this.defeatedEasternGuardian = other.defeatedEasternGuardian;
        this.defeatedWesternGuardian = other.defeatedWesternGuardian;
    }

    public DragonSkin getActiveSkin() {
        return variant == DragonVariant.WESTERN ? westernSkin : easternSkin;
    }

    public void setActiveSkin(DragonSkin skin) {
        if (skin.getVariant() == DragonVariant.WESTERN) {
            this.westernSkin = skin;
        } else if (skin.getVariant() == DragonVariant.EASTERN) {
            this.easternSkin = skin;
        }
    }

    public void resetDragon() {
        this.hasDragon = false;
        this.variant = DragonVariant.NONE;
        this.form = DragonForm.NORMAL;
        this.orangeFury = 0;
        this.redFury = 0;
        this.energy = 100;
        this.furyDraining = false;
        this.mastery = 0;
        this.masteryExp = 0;
        this.cdZ = this.cdX = this.cdC = this.cdV = this.cdF = 0;
        this.holdingPrimary = false;
        this.holdingSoar = false;
        this.transformAnimTimer = 0;
        this.actionAnimTimer = 0;
        this.activeActionAnim = "idle";
    }

    public int getMasteryExpNeeded() {
        return 40 + (mastery * 2);
    }

    public boolean addMasteryExp(int amount) {
        if (!hasDragon || mastery >= 600) return false;
        masteryExp += amount;
        boolean leveledUp = false;
        while (masteryExp >= getMasteryExpNeeded() && mastery < 600) {
            masteryExp -= getMasteryExpNeeded();
            mastery++;
            leveledUp = true;
        }
        return leveledUp;
    }

    public int getArmamentExpNeeded() {
        return armamentStage * 120;
    }

    public boolean addArmamentExp(int amount) {
        if (armamentStage >= 5) return false;
        armamentExp += amount;
        if (armamentExp >= getArmamentExpNeeded()) {
            armamentExp -= getArmamentExpNeeded();
            armamentStage = Math.min(5, armamentStage + 1);
            return true;
        }
        return false;
    }

    public boolean isSaddleUnlocked() {
        return hasDragon && mastery >= DragonConfig.COMMON.masterySaddle.get();
    }

    public int getMaxSaddleRiders() {
        if (!isSaddleUnlocked() || form != DragonForm.FULL) return 0;
        return variant == DragonVariant.WESTERN ? 5 : 4;
    }

    public void setActionAnim(String anim, int ticks) {
        this.activeActionAnim = anim;
        this.actionAnimTimer = ticks;
    }

    public void tickTimers() {
        if (cdZ > 0) cdZ--;
        if (cdX > 0) cdX--;
        if (cdC > 0) cdC--;
        if (cdV > 0) cdV--;
        if (cdF > 0) cdF--;
        if (cdSoru > 0) cdSoru--;
        if (m1ResetTimer > 0) {
            m1ResetTimer--;
            if (m1ResetTimer == 0) m1Combo = 0;
        }
        if (transformAnimTimer > 0) transformAnimTimer--;
        if (actionAnimTimer > 0) {
            actionAnimTimer--;
            if (actionAnimTimer == 0) activeActionAnim = "idle";
        }
        if (observationDodgeFlash > 0) observationDodgeFlash--;
    }

    private static float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }

    // Getters and setters
    public boolean hasDragon() { return hasDragon; }
    public void setHasDragon(boolean hasDragon) { this.hasDragon = hasDragon; }

    public DragonVariant getVariant() { return variant; }
    public void setVariant(DragonVariant variant) { this.variant = variant; }

    public boolean isEasternUnlocked() { return easternUnlocked; }
    public void setEasternUnlocked(boolean easternUnlocked) { this.easternUnlocked = easternUnlocked; }

    public boolean isWesternUnlocked() { return westernUnlocked; }
    public void setWesternUnlocked(boolean westernUnlocked) { this.westernUnlocked = westernUnlocked; }

    public DragonForm getForm() { return form; }
    public void setForm(DragonForm form) { this.form = form; }

    public DragonSkin getEasternSkin() { return easternSkin; }
    public void setEasternSkin(DragonSkin easternSkin) { this.easternSkin = easternSkin; }

    public DragonSkin getWesternSkin() { return westernSkin; }
    public void setWesternSkin(DragonSkin westernSkin) { this.westernSkin = westernSkin; }

    public float getOrangeFury() { return orangeFury; }
    public void setOrangeFury(float orangeFury) { this.orangeFury = clamp(orangeFury, 0, 100); }

    public float getRedFury() { return redFury; }
    public void setRedFury(float redFury) { this.redFury = clamp(redFury, 0, 100); }

    public float getEnergy() { return energy; }
    public void setEnergy(float energy) { this.energy = clamp(energy, 0, 100); }

    public boolean isFuryDraining() { return furyDraining; }
    public void setFuryDraining(boolean furyDraining) { this.furyDraining = furyDraining; }

    public int getMastery() { return mastery; }
    public void setMastery(int mastery) { this.mastery = Math.max(0, mastery); }

    public int getMasteryExp() { return masteryExp; }
    public void setMasteryExp(int masteryExp) { this.masteryExp = Math.max(0, masteryExp); }

    public int getM1Combo() { return m1Combo; }
    public void setM1Combo(int m1Combo) { this.m1Combo = m1Combo; }

    public int getM1ResetTimer() { return m1ResetTimer; }
    public void setM1ResetTimer(int m1ResetTimer) { this.m1ResetTimer = m1ResetTimer; }

    public int getTransformAnimTimer() { return transformAnimTimer; }
    public void setTransformAnimTimer(int transformAnimTimer) { this.transformAnimTimer = transformAnimTimer; }

    public boolean isTransformingOut() { return transformingOut; }
    public void setTransformingOut(boolean transformingOut) { this.transformingOut = transformingOut; }

    public int getActiveTransformTicks() { return activeTransformTicks; }
    public void setActiveTransformTicks(int activeTransformTicks) { this.activeTransformTicks = activeTransformTicks; }

    public int getActionAnimTimer() { return actionAnimTimer; }
    public String getActiveActionAnim() { return activeActionAnim; }

    public int getChargeTicks() { return chargeTicks; }
    public void setChargeTicks(int chargeTicks) { this.chargeTicks = chargeTicks; }

    public boolean isHoldingPrimary() { return holdingPrimary; }
    public void setHoldingPrimary(boolean holdingPrimary) { this.holdingPrimary = holdingPrimary; }

    public boolean isHoldingSoar() { return holdingSoar; }
    public void setHoldingSoar(boolean holdingSoar) { this.holdingSoar = holdingSoar; }

    public int getCdZ() { return cdZ; }
    public void setCdZ(int cdZ) { this.cdZ = Math.max(0, cdZ); }

    public int getCdX() { return cdX; }
    public void setCdX(int cdX) { this.cdX = Math.max(0, cdX); }

    public int getCdC() { return cdC; }
    public void setCdC(int cdC) { this.cdC = Math.max(0, cdC); }

    public int getCdV() { return cdV; }
    public void setCdV(int cdV) { this.cdV = Math.max(0, cdV); }

    public int getCdF() { return cdF; }
    public void setCdF(int cdF) { this.cdF = Math.max(0, cdF); }

    public int getCdSoru() { return cdSoru; }
    public void setCdSoru(int cdSoru) { this.cdSoru = Math.max(0, cdSoru); }

    public boolean isAllowSaddleRiders() { return allowSaddleRiders; }
    public void setAllowSaddleRiders(boolean allowSaddleRiders) { this.allowSaddleRiders = allowSaddleRiders; }

    public boolean isArmamentActive() { return armamentActive; }
    public void setArmamentActive(boolean armamentActive) { this.armamentActive = armamentActive; }

    public int getArmamentStage() { return armamentStage; }
    public void setArmamentStage(int armamentStage) { this.armamentStage = Math.max(1, Math.min(5, armamentStage)); }

    public int getArmamentExp() { return armamentExp; }
    public void setArmamentExp(int armamentExp) { this.armamentExp = Math.max(0, armamentExp); }

    public boolean isObservationActive() { return observationActive; }
    public boolean hasDefeatedEasternGuardian() { return defeatedEasternGuardian; }
    public void setDefeatedEasternGuardian(boolean v) { this.defeatedEasternGuardian = v; }
    public boolean hasDefeatedWesternGuardian() { return defeatedWesternGuardian; }
    public void setDefeatedWesternGuardian(boolean v) { this.defeatedWesternGuardian = v; }
    public void setObservationActive(boolean observationActive) { this.observationActive = observationActive; }

    public int getObservationDodges() { return observationDodges; }
    public void setObservationDodges(int observationDodges) { this.observationDodges = Math.max(0, observationDodges); }

    public int getObservationRegenTimer() { return observationRegenTimer; }
    public void setObservationRegenTimer(int observationRegenTimer) { this.observationRegenTimer = Math.max(0, observationRegenTimer); }

    public int getObservationDodgeFlash() { return observationDodgeFlash; }
    public void setObservationDodgeFlash(int observationDodgeFlash) { this.observationDodgeFlash = Math.max(0, observationDodgeFlash); }
}
