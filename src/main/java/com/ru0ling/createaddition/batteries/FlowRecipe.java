package com.ru0ling.createaddition.batteries;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

// A recipe-local remainder rule avoids changing water buckets in any other craft.
final class FlowRecipe extends ShapedRecipe {
    static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Dense.ID);
    static final Supplier<RecipeSerializer<FlowRecipe>> TYPE = SERIALIZERS.register("sealed_flow", Serializer::new);

    FlowRecipe(ShapedRecipe base) {
        super(base.getGroup(), base.category(), base.pattern, base.getResultItem(null), base.showNotification());
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return TYPE.get();
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput in) {
        return NonNullList.withSize(in.size(), ItemStack.EMPTY);
    }

    static final class Serializer implements RecipeSerializer<FlowRecipe> {
        private final MapCodec<FlowRecipe> data = SHAPED_RECIPE.codec().xmap(FlowRecipe::new, r -> r);
        private final StreamCodec<RegistryFriendlyByteBuf, FlowRecipe> network =
                SHAPED_RECIPE.streamCodec().map(FlowRecipe::new, r -> r);

        public MapCodec<FlowRecipe> codec() {
            return data;
        }

        public StreamCodec<RegistryFriendlyByteBuf, FlowRecipe> streamCodec() {
            return network;
        }
    }
}
