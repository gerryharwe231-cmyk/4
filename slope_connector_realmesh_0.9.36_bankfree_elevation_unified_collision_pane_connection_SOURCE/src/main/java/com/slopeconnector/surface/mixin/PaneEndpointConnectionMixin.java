package com.slopeconnector.surface.mixin;

import com.slopeconnector.model.ModelBlockEntity;
import com.slopeconnector.model.ModelSystemMod;
import com.slopeconnector.surface.ConnectionStateHelper;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalConnectingBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes ordinary iron bars/panes really connect to an arc ModelEndpoint that represents the same family. */
@Mixin(PaneBlock.class)
public abstract class PaneEndpointConnectionMixin {
    @Inject(method = "getPlacementState", at = @At("RETURN"), cancellable = true, require = 0)
    private void slopeconnectorSurface$connectOnPlacement(ItemPlacementContext context,
                                                           CallbackInfoReturnable<BlockState> cir) {
        BlockState state = cir.getReturnValue();
        if (state == null) return;
        BlockPos pos = context.getBlockPos();
        for (Direction direction : Direction.Type.HORIZONTAL) {
            if (connectsToEndpoint(state, context.getWorld(), pos.offset(direction))) {
                BooleanProperty property = property(direction);
                if (property != null && state.contains(property)) state = state.with(property, true);
            }
        }
        cir.setReturnValue(state);
    }

    @Inject(method = "getStateForNeighborUpdate", at = @At("RETURN"), cancellable = true, require = 0)
    private void slopeconnectorSurface$connectOnNeighbor(BlockState state, Direction direction,
                                                          BlockState neighborState, WorldAccess world,
                                                          BlockPos pos, BlockPos neighborPos,
                                                          CallbackInfoReturnable<BlockState> cir) {
        if (!direction.getAxis().isHorizontal() || !ModelSystemMod.isEndpointHolder(neighborState)) return;
        if (!connectsToEndpoint(state, world, neighborPos)) return;
        BlockState result = cir.getReturnValue();
        BooleanProperty property = property(direction);
        if (result != null && property != null && result.contains(property)) {
            cir.setReturnValue(result.with(property, true));
        }
    }

    private static boolean connectsToEndpoint(BlockState pane, net.minecraft.world.BlockView world, BlockPos endpointPos) {
        BlockState endpointState = world.getBlockState(endpointPos);
        if (!ModelSystemMod.isEndpointHolder(endpointState)) return false;
        BlockEntity blockEntity = world.getBlockEntity(endpointPos);
        return blockEntity instanceof ModelBlockEntity model
                && model.isSkinned()
                && ConnectionStateHelper.sameFamily(pane, model.getCapturedState());
    }

    private static BooleanProperty property(Direction direction) {
        return switch (direction) {
            case NORTH -> HorizontalConnectingBlock.NORTH;
            case SOUTH -> HorizontalConnectingBlock.SOUTH;
            case EAST -> HorizontalConnectingBlock.EAST;
            case WEST -> HorizontalConnectingBlock.WEST;
            default -> null;
        };
    }
}
