/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import traincraft.items.ItemCanister;

import java.util.Optional;

/**
 * {@code traincraft:obtain} — 1.7.10's craft/smelt achievement trigger.
 * Fired from item-crafted/smelted events plus every machine output slot
 * (distillery, furnace, assembly, workbench), mirroring the 1.7.10 slots that
 * called {@code firePlayerCraftingEvent}. Optional {@code fluid} matches the
 * content of a filled canister (diesel achievement).
 */
public class ObtainTrigger extends SimpleCriterionTrigger<ObtainTrigger.Instance> {

    public static final ObtainTrigger INSTANCE = new ObtainTrigger();
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("traincraft", "obtain");

    public void trigger(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        this.trigger(player, instance -> instance.test(stack));
    }

    @Override
    public Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public record Instance(Optional<ContextAwarePredicate> player, Optional<ItemPredicate> item,
            Optional<ResourceLocation> fluid) implements SimpleCriterionTrigger.SimpleInstance {

        public static final Codec<Instance> CODEC = RecordCodecBuilder.create(codec -> codec.group(
                ContextAwarePredicate.CODEC.optionalFieldOf("player").forGetter(Instance::player),
                ItemPredicate.CODEC.optionalFieldOf("item").forGetter(Instance::item),
                ResourceLocation.CODEC.optionalFieldOf("fluid").forGetter(Instance::fluid))
                .apply(codec, Instance::new));

        public boolean test(ItemStack stack) {
            if (item.isPresent() && !item.get().test(stack)) {
                return false;
            }
            if (fluid.isPresent()) {
                FluidStack stored = ItemCanister.getStored(stack);
                net.minecraft.world.level.material.Fluid expected = BuiltInRegistries.FLUID.get(fluid.get());
                if (stored.isEmpty() || expected == null || stored.getFluidType() != expected.getFluidType()) {
                    return false;
                }
            }
            return item.isPresent() || fluid.isPresent();
        }

        @Override
        public Optional<ContextAwarePredicate> player() {
            return player;
        }
    }
}
