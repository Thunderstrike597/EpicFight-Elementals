package net.kenji.epic_fight_elementals.blocks.entity;

import net.kenji.epic_fight_elementals.blocks.custom.FusionPedestalBlock;
import net.kenji.epic_fight_elementals.capabilities.EFECapabilities;
import net.kenji.epic_fight_elementals.capabilities.IElementalCapability;
import net.kenji.epic_fight_elementals.gameasset.spells.custom.AbstractElementalSpell;
import net.kenji.epic_fight_elementals.item.custom.ElementalRune;
import net.kenji.epic_fight_elementals.recipes.pedestal.AbstractFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.ElementalFusionRecipe;
import net.kenji.epic_fight_elementals.recipes.pedestal.PedestalContainer;
import net.kenji.epic_fight_elementals.recipes.pedestal.rune_fusion.RuneFusionRecipe;
import net.kenji.epic_fight_elementals.registry.ModBlockEntities;
import net.kenji.epic_fight_elementals.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import org.jline.utils.Log;

import java.util.Arrays;

/**
 * The central rune_fusion block entity. This is the "main inhibitor" of the
 * element_fusion logic - it scans the 8 pedestals around it, checks them against the
 * loaded {@link ElementalFusionRecipe}s, and runs the element_fusion timer.
 *
 * Ring layout: index 0 (roman numeral I in the concept art) = due north of
 * this block, then clockwise in 45 degree steps up to index 7 (VIII / VII
 * position depending how you count - see RING_OFFSETS below) . Offsets are
 * computed with simple trig rather than hardcoded, so changing RADIUS is all
 * you need if you want the ring bigger/smaller.
 */
public class FusionPedestalBlockEntity extends AbstractPedestalBlockEntity {

    public static final int RING_SIZE = 8;
    public static final int MAX_SOUND_TICK = 20;
    private int particleAnimTick;
    private int lastSoundTick;
    private boolean wasCraftingLastTick;

    /** How far out (in blocks) the spiral starts. Matches your cardinal ring distance - tweak freely. */
    private static final double MAX_PARTICLE_RADIUS = 3.0;
    /** How many full loops the particle trail makes by the time it reaches the center. */
    private static final double SPIRAL_ROTATIONS = 3.0;
    /**
     * Precomputed offsets for the 8 ring positions, north = index 0, going
     * clockwise (N, NE, E, SE, S, SW, W, NW) to match the concept art's
     * roman numerals I-VIII.
     *
     * Note: because Minecraft positions are integers, the diagonal offsets
     * (indices 1, 3, 5, 7) round to a slightly shorter distance from center
     * (~1.41 blocks at RADIUS=2) than the cardinal ones (exactly 2 blocks).
     * That's an unavoidable consequence of putting 8 evenly-spaced points on
     * a block grid - if you want a perfect octagon instead of an
     * approximated circle, replace this method with a hardcoded BlockPos[]
     * of your own choosing; everything else in this class only cares that
     * RING_OFFSETS.length == 8 and that index order matches the art.
     */
    private static final BlockPos[] RING_OFFSETS = {
            new BlockPos(0, 0, -3),  // 0 (I)    N
            new BlockPos(2, 0, -2),  // 1 (II)   NE
            new BlockPos(3, 0, 0),   // 2 (III)  E
            new BlockPos(2, 0, 2),   // 3 (IV)   SE
            new BlockPos(0, 0, 3),   // 4 (V)    S
            new BlockPos(-2, 0, 2),  // 5 (VI)   SW
            new BlockPos(-3, 0, 0),  // 6 (VII)  W
            new BlockPos(-2, 0, -2), // 7 (VIII) NW
    };

    public static final BlockEntityTicker<FusionPedestalBlockEntity> TICKER = FusionPedestalBlockEntity::tick;

    private AbstractFusionRecipe activeRecipe;
    private int progress;
    private boolean crafting;

    public FusionPedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FUSION_PEDESTAL.get(), pos, state);
    }

    public boolean isCrafting() {
        return crafting;
    }

    public int getProgress() {
        return progress;
    }

    public int getProcessingTicks() {
        return activeRecipe == null ? 0 : activeRecipe.getProcessingTicks();
    }

    /** Absolute world position of ring slot {@code ringIndex} (0-7). */
    public BlockPos getRingPos(int ringIndex) {
        Direction facing = getBlockState().getValue(FusionPedestalBlock.FACING);
        return worldPosition.offset(rotateForFacing(RING_OFFSETS[ringIndex], facing));
    }

    // RING_OFFSETS are defined assuming facing == NORTH. Rotates clockwise
// (as viewed from above) to match whichever way the block actually faces.
    private static BlockPos rotateForFacing(BlockPos offset, Direction facing) {
        int steps = switch (facing) {
            case NORTH -> 0;
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0; // vertical directions shouldn't happen for a horizontal block
        };
        BlockPos rotated = offset;
        for (int i = 0; i < steps; i++) {
            rotated = new BlockPos(-rotated.getZ(), 0, rotated.getX()); // 90° clockwise
        }
        return rotated;
    }

    /** Reads the current contents of all 8 surrounding pedestals, in ring-index order. */
    public ItemStack[] scanRing() {
        ItemStack[] ring = new ItemStack[RING_SIZE];
        Arrays.fill(ring, ItemStack.EMPTY);
        if (level == null) {
            return ring;
        }
        for (int i = 0; i < RING_SIZE; i++) {
            if (level.getBlockEntity(getRingPos(i)) instanceof PedestalBlockEntity pedestal) {
                ring[i] = pedestal.getHeldItem();
            }
        }
        return ring;
    }

    /**
     * Called from {@link FusionPedestalBlock#use} when the player right
     * clicks the main rune_fusion with an empty hand while it holds an item.
     * Kicks off the element_fusion timer if - and only if - a recipe matches right
     * now.
     */
    public void startFusion(Player player) {
        if (level == null || level.isClientSide || crafting) {
            return;
        }

        IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(getHeldItem());
        Log.info("startFusion: item=" + getHeldItem().getItem() + " capability=" + elementalCapability);

        if (elementalCapability == null) {
            Log.info("startFusion: capability is null, bailing");
            return;
        }
        if (!elementalCapability.isItemValid(getHeldItem())) {
            Log.info("startFusion: isItemValid() returned false, bailing");
            return;
        }

        AbstractFusionRecipe recipe = findMatchingRecipe(scanRing());
        Log.info("startFusion: matched recipe = " + recipe);
        if (recipe == null) {
            return;
        }

        this.activeRecipe = recipe;
        this.progress = 0;
        this.crafting = true;
        syncToClient();
    }

    private AbstractFusionRecipe findMatchingRecipe(ItemStack[] ring) {
        if (level == null) {
            return null;
        }
        PedestalContainer container = new PedestalContainer(getHeldItem(), ring);

        if(getHeldItem().getItem() instanceof ElementalRune) {
            return level.getRecipeManager()
                    .getAllRecipesFor(ModRecipes.ELEMENTAL_FUSION_TYPE.get())
                    .stream()
                    .filter(recipe -> recipe.matches(container, level))
                    .findFirst()
                    .orElse(null);
        }
        else if(getHeldItem().getItem() instanceof SwordItem) {
            return level.getRecipeManager()
                    .getAllRecipesFor(ModRecipes.RUNE_FUSION_TYPE.get())
                    .stream()
                    .filter(recipe -> recipe.matches(container, level))
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, FusionPedestalBlockEntity be) {
        if (!be.crafting || be.activeRecipe == null) {
            return;
        }
        Log.info("IS CRAFTING");

        if (level.isClientSide) {
            return;
        }
        Log.info("tick: progress=" + be.progress + "/" + be.activeRecipe.getProcessingTicks());

        be.progress++;
        be.serverTick(level);
        if (be.progress >= be.activeRecipe.getProcessingTicks()) {
            be.completeFusion();
            level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS);
            be.particleAnimTick = 0;
            be.lastSoundTick = 0;
        }
    }

    private void serverTick(Level level) {
        if (!crafting || activeRecipe == null) {
            particleAnimTick = 0;
            wasCraftingLastTick = false;
            return;
        }

        if (!wasCraftingLastTick) {
            particleAnimTick = 0; // fresh craft just started (or we just loaded in mid-craft)
        }
        wasCraftingLastTick = true;
        if(level instanceof ServerLevel serverLevel) {
            spawnSpiralParticle(serverLevel, particleAnimTick, activeRecipe.getProcessingTicks(), activeRecipe);
            playFusionSounds(serverLevel, activeRecipe);
        }
        particleAnimTick++;
    }

    public void playFusionSounds(ServerLevel serverLevel, AbstractFusionRecipe recipe){
        PedestalContainer snapshot = new PedestalContainer(getHeldItem(), scanRing());

        AbstractElementalSpell spell = activeRecipe.getResultSpell(snapshot);

        if(spell == null) return;


        lastSoundTick--;
        if(lastSoundTick > 0)return;

        serverLevel.playSound(null, this.getBlockPos(), spell.elementalProperties.elementType.getSound(), SoundSource.BLOCKS);
        lastSoundTick = MAX_SOUND_TICK;
    }

    private void spawnSpiralParticle(ServerLevel serverLevel, int tickIndex, int totalTicks, AbstractFusionRecipe activeRecipe) {
        if (serverLevel == null || totalTicks <= 0) {
            return;
        }
        PedestalContainer snapshot = new PedestalContainer(getHeldItem(), scanRing());

        AbstractElementalSpell spell = activeRecipe.getResultSpell(snapshot);

        if(spell == null) return;
        // Per-tick angular step scales inversely with the recipe's tick count -
        // a fast recipe advances further around the circle each tick (feels
        // "quicker"), a slow recipe advances less per tick (feels "gradual") -
        // but both complete exactly SPIRAL_ROTATIONS full loops by the end.
        double angleStepDeg = (360.0 * SPIRAL_ROTATIONS) / totalTicks;
        double angleRad = Math.toRadians(tickIndex * angleStepDeg); // 0 = north, grows clockwise

        // Radius shrinks linearly from MAX_PARTICLE_RADIUS at tick 0 to 0 at the final tick.
        double radius = MAX_PARTICLE_RADIUS * Math.max(0.0, 1.0 - (double) tickIndex / totalTicks);

        double centerX = worldPosition.getX() + 0.5;
        double centerY = worldPosition.getY() + 1.2; // float above the held item - tweak height to taste
        double centerZ = worldPosition.getZ() + 0.5;

        double x = centerX + radius * Math.sin(angleRad);
        double z = centerZ - radius * Math.cos(angleRad);

        serverLevel.sendParticles(spell.elementalProperties.elementType.getParticleType(), x, centerY, z, 1, 0.0, 0.0, 0.0, 0);
    }

    private void completeFusion() {
        if (level == null || activeRecipe == null) {
            return;
        }

        // Only clears the pedestals the recipe actually required. Slots that
        // held items but weren't part of the recipe are left alone. If you'd
        // rather wipe all 8 surrounding pedestals unconditionally instead,
        // drop the `activeRecipe.requiresIndex(i)` check below.
        onFusionComplete(getHeldItem(), activeRecipe);

        for (int i = 0; i < RING_SIZE; i++) {
            if (activeRecipe.requiresIndex(i) && level.getBlockEntity(getRingPos(i)) instanceof PedestalBlockEntity pedestal) {
                pedestal.removeHeldItem();
            }
        }




        this.activeRecipe = null;
        this.progress = 0;
        this.crafting = false;
        syncToClient();
    }

    /**
     * Fires once the element_fusion completes. The weapon is still sitting in this
     * rune_fusion's slot (getHeldItem()) - do your elemental-assignment logic
     * here (e.g. write to the ElementalCapability on the stack).
     */
    protected void onFusionComplete(ItemStack weapon, AbstractFusionRecipe recipe) {
        PedestalContainer snapshot = new PedestalContainer(weapon, scanRing());

        if (recipe instanceof RuneFusionRecipe runeRecipe) {
            int level = runeRecipe.countValidPairs(snapshot);
            AbstractElementalSpell spell = runeRecipe.findAgreedSpell(snapshot);
            if (spell == null || level <= 0) return;

            IElementalCapability cap = EFECapabilities.getElementalCapability(weapon);
            if (cap == null) return;
            cap.setImbuedElemental(weapon, spell, /* level */ false); // TODO: does setImbuedElemental take a level/tier param, or just true/false?
        } else{
            AbstractElementalSpell spell = recipe.getResultSpell(snapshot);
            if(spell == null){
                return;
            }
            IElementalCapability elementalCapability = EFECapabilities.getElementalCapability(weapon);
            if(elementalCapability == null)return;

            elementalCapability.setImbuedElemental(weapon, spell, false);

        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putBoolean("Crafting", crafting);
        tag.putInt("Progress", progress);
        if (activeRecipe != null) {
            tag.putString("ActiveRecipe", activeRecipe.getId().toString());
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        crafting = tag.getBoolean("Crafting");
        progress = tag.getInt("Progress");
        if (level != null && tag.contains("ActiveRecipe")) {
            ResourceLocation id = new ResourceLocation(tag.getString("ActiveRecipe"));
            level.getRecipeManager().byKey(id).ifPresent(recipe -> {
                if (recipe instanceof AbstractFusionRecipe fusionRecipe) {
                    this.activeRecipe = fusionRecipe;
                }

            });
        }
    }
}
