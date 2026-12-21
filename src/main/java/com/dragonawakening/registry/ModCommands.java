package com.dragonawakening.registry;

import com.dragonawakening.combat.DragonTransformationManager;
import com.dragonawakening.data.DragonForm;
import com.dragonawakening.data.DragonPlayerData;
import com.dragonawakening.data.DragonVariant;
import com.dragonawakening.data.ModAttachments;
import com.dragonawakening.world.DragonStructureGenerator;
import com.dragonawakening.network.ModNetworking;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public class ModCommands {
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("dragon")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("give")
                                .executes(ctx -> {
                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                    sp.getInventory().add(new ItemStack(ModItems.DRAGON_FRUIT.get()));
                                    ctx.getSource().sendSuccess(() -> Component.literal("Gave Dragon Fruit."), false);
                                    return 1;
                                }))
                        .then(Commands.literal("spawnshrine")
                                .executes(ctx -> {
                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                    DragonStructureGenerator.buildEasternShrine(sp.serverLevel(), sp.blockPosition());
                                    ctx.getSource().sendSuccess(() -> Component.literal("Spawned Eastern Dragon Shrine."), false);
                                    return 1;
                                }))
                        .then(Commands.literal("spawnnest")
                                .executes(ctx -> {
                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                    DragonStructureGenerator.buildWesternNest(sp.serverLevel(), sp.blockPosition());
                                    ctx.getSource().sendSuccess(() -> Component.literal("Spawned Western Dragon Nest."), false);
                                    return 1;
                                }))
                        .then(Commands.literal("reset")
                                .executes(ctx -> {
                                    ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                    DragonTransformationManager.detransform(sp, true);
                                    DragonPlayerData data = ModAttachments.get(sp);
                                    data.resetDragon();
                                    ModNetworking.syncAll(sp);
                                    ctx.getSource().sendSuccess(() -> Component.literal("Reset Dragon Awakening state."), false);
                                    return 1;
                                }))
                        .then(Commands.literal("variant")
                                .then(Commands.argument("type", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            String t = StringArgumentType.getString(ctx, "type");
                                            DragonPlayerData data = ModAttachments.get(sp);
                                            data.setHasDragon(true);
                                            DragonVariant v = DragonVariant.byId(t);
                                            data.setVariant(v == DragonVariant.NONE ? DragonVariant.EASTERN : v);
                                            ModNetworking.syncAll(sp);
                                            ctx.getSource().sendSuccess(() -> Component.literal("Set variant to " + data.getVariant().getDisplayName()), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("mastery")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0, 600))
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            int amt = IntegerArgumentType.getInteger(ctx, "amount");
                                            DragonPlayerData data = ModAttachments.get(sp);
                                            data.setHasDragon(true);
                                            data.setMastery(amt);
                                            ModNetworking.syncAll(sp);
                                            ctx.getSource().sendSuccess(() -> Component.literal("Set Mastery to " + amt), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("fury")
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0, 100))
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            int amt = IntegerArgumentType.getInteger(ctx, "amount");
                                            DragonPlayerData data = ModAttachments.get(sp);
                                            data.setOrangeFury(amt);
                                            data.setRedFury(amt);
                                            ModNetworking.syncAll(sp);
                                            ctx.getSource().sendSuccess(() -> Component.literal("Set Orange & Red Fury to " + amt), false);
                                            return 1;
                                        })))
                        .then(Commands.literal("form")
                                .then(Commands.argument("form", StringArgumentType.word())
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            String f = StringArgumentType.getString(ctx, "form");
                                            DragonPlayerData data = ModAttachments.get(sp);
                                            data.setHasDragon(true);
                                            if (data.getVariant() == DragonVariant.NONE) data.setVariant(DragonVariant.EASTERN);
                                            if (f.equalsIgnoreCase("full")) {
                                                DragonTransformationManager.transformTo(sp, DragonForm.FULL);
                                            } else if (f.equalsIgnoreCase("hybrid")) {
                                                DragonTransformationManager.transformTo(sp, DragonForm.HYBRID);
                                            } else {
                                                DragonTransformationManager.detransform(sp, false);
                                            }
                                            return 1;
                                        })))
                        .then(Commands.literal("haki")
                                .then(Commands.argument("stage", IntegerArgumentType.integer(1, 5))
                                        .executes(ctx -> {
                                            ServerPlayer sp = ctx.getSource().getPlayerOrException();
                                            int st = IntegerArgumentType.getInteger(ctx, "stage");
                                            DragonPlayerData data = ModAttachments.get(sp);
                                            data.setArmamentStage(st);
                                            data.setArmamentActive(true);
                                            ModNetworking.syncAll(sp);
                                            ctx.getSource().sendSuccess(() -> Component.literal("Set Armament Haki stage to " + st), false);
                                            return 1;
                                        })))
        );
    }
}
