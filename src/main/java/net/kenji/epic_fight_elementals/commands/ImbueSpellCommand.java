package net.kenji.epic_fight_elementals.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.logging.LogUtils;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.ElementalRune;
import net.kenji.epic_fight_elementals.registry.ElementalSpellRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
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
                                                builder.suggest(s.getElementalId());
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
                                                            AbstractElementalSpell spell = ElementalSpellRegistry.getSpellFromRegistryName(id);


                                                            if (spell != null) {
                                                                return execute(ctx, spell, entityArgument, forceImbue);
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
                IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(stack);
                if ((elementalCapability != null) && (elementalCapability.isItemValid(stack) || stack.getItem() instanceof ElementalRune)) {
                    context.getSource().sendSuccess(() -> Component.literal("Successfully Imbued Elemental Spell Id: " + spell.getElementalId()), true);
                    elementalCapability.setImbuedElemental(stack, spell, force, serverPlayer);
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