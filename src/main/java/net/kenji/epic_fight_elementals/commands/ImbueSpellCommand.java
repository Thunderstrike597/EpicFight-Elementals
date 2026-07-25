package net.kenji.epic_fight_elementals.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.logging.LogUtils;
import net.kenji.epic_fight_elementals.gameasset.spells.ElementalSpellRegistry;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.MeleeElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.AbstractElementalWeapon;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;

public class ImbueSpellCommand {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static LiteralCommandNode<CommandSourceStack> register(CommandDispatcher<CommandSourceStack> dispatcher) {
        return dispatcher.register(build());
    }

    private static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("imbueElemental")
                .then(Commands.argument("entity", EntityArgument.entity())
                        .then(Commands.argument("spellId", StringArgumentType.string()).suggests((ctx, builder) -> {
                                            ElementalSpellRegistry.REGISTRY.get().getValues().forEach((s) -> {
                                                builder.suggest(s.getElementalName());
                                            });
                                            return builder.buildFuture();
                                        })
                                        .then(Commands.argument("forceImbue", BoolArgumentType.bool()).suggests((ctx, builder) -> {
                                                            builder.suggest("false");
                                                            builder.suggest("true");
                                                            return builder.buildFuture();
                                                        })
                                                        .executes(ctx -> {
                                                            String id = StringArgumentType.getString(ctx, "spellId");
                                                            Entity entityArgument = EntityArgument.getEntity(ctx, "entity");
                                                            boolean forceImbue = BoolArgumentType.getBool(ctx, "forceImbue");
                                                            AtomicReference<AbstractElementalSpell> spell = new AtomicReference<>();
                                                            ElementalSpellRegistry.REGISTRY.get().getValues().forEach((e) -> {
                                                                if (e.getElementalName().equals(id)) {
                                                                    spell.set(e);
                                                                }
                                                            });

                                                            if (spell.get() != null) {
                                                                return execute(ctx, spell.get(), entityArgument, forceImbue);
                                                            }
                                                            return 0;
                                                        })
                                        )
                        )
                );
    }

    private static int execute(@NotNull CommandContext<CommandSourceStack> context, AbstractElementalSpell spell, Entity entity, boolean force) {
        try {
            if (entity instanceof ServerPlayer serverPlayer) {
                ItemStack stack = serverPlayer.getMainHandItem();
                if (stack.getItem() instanceof AbstractElementalWeapon weapon) {
                    context.getSource().sendSuccess(() -> Component.literal("Successfully Imbued Elemental Spell Id: " + spell), true);
                    weapon.imbueElementOnItem(stack, serverPlayer, spell, force);
                    return 1;
                } else {
                    context.getSource().sendFailure(Component.literal("Unable to Imbue Element! Weapon Not An Elemental Weapon!" + spell));
                }
            }
        } catch (Throwable e) {
            LOGGER.warn("Error during running command:", e);
        }
        return 0;
    }
}