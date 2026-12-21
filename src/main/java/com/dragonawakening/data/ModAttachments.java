package com.dragonawakening.data;

import com.dragonawakening.DragonAwakening;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, DragonAwakening.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<DragonPlayerData>> DRAGON_DATA =
            ATTACHMENT_TYPES.register("dragon_data", () -> AttachmentType.builder(DragonPlayerData::new)
                    .serialize(DragonPlayerData.CODEC)
                    .copyOnDeath()
                    .build());

    public static DragonPlayerData get(Player player) {
        return player.getData(DRAGON_DATA);
    }
}
