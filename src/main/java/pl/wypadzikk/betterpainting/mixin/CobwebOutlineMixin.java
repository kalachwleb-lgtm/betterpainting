package pl.wypadzikk.betterpainting.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.wypadzikk.betterpainting.BetterPainting;

@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class CobwebOutlineMixin {

    // Pajeczyna znika dla celownika, gdy mod jest wlaczony i trzymasz obraz
    @Inject(
            method = "getOutlineShape(Lnet/minecraft/world/BlockView;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/ShapeContext;)Lnet/minecraft/util/shape/VoxelShape;",
            at = @At("HEAD"),
            cancellable = true
    )
    private void betterpainting$ignoreCobweb(BlockView world, BlockPos pos, ShapeContext context,
                                             CallbackInfoReturnable<VoxelShape> cir) {
        if (!BetterPainting.enabled) return;
        if (!((Object) this instanceof BlockState state) || !state.isOf(Blocks.COBWEB)) return;
        if (!(context instanceof EntityShapeContext entityContext)) return;
        if (!(entityContext.getEntity() instanceof ClientPlayerEntity player)) return;

        boolean holdsPainting = player.getMainHandStack().isOf(Items.PAINTING)
                || (player.getMainHandStack().isEmpty() && player.getOffHandStack().isOf(Items.PAINTING));
        if (holdsPainting) cir.setReturnValue(VoxelShapes.empty());
    }
}
