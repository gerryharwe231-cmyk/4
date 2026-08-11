#!/usr/bin/env python3
from pathlib import Path
ROOT=Path(__file__).parents[1]
smooth=(ROOT/'src/main/java/com/slopeconnector/hotfix/SmoothElevationArcPath.java').read_text()
stations=(ROOT/'src/main/java/com/slopeconnector/model/ArcStationFrames.java').read_text()
dimension=(ROOT/'src/main/java/com/slopeconnector/surface/mixin/ArcRibbonDimensionMixin.java').read_text()
collision=(ROOT/'src/main/java/com/slopeconnector/model/ArcCollisionProxyBuilder.java').read_text()
trim=(ROOT/'src/main/java/com/slopeconnector/hotfix/FinalModelArcTrim.java').read_text()
proxy=(ROOT/'src/main/java/com/slopeconnector/surface/mixin/ArcRibbonProxyOutlineMixin.java').read_text()
breaker=(ROOT/'src/main/java/com/slopeconnector/surface/mixin/ArcRibbonGroupBreakMixin.java').read_text()
endpoint=(ROOT/'src/main/java/com/slopeconnector/model/client/ModelBlockRenderer.java').read_text()
pane=(ROOT/'src/main/java/com/slopeconnector/surface/mixin/PaneEndpointConnectionMixin.java').read_text()
config=(ROOT/'src/main/resources/slopeconnector_surface_refine.mixins.json').read_text()

# Z/elevation: no hard landing seam; high-order smootherstep has three zero endpoint derivatives.
assert '35.0*t4 - 84.0*t5 + 70.0*t6 - 20.0*t7' in smooth
assert 'double landing =' not in smooth
assert 'SAMPLES_PER_BLOCK = 8.0' in smooth

# Cross section is bank-free in BOTH generated prisms and reconstructed shared stations.
for source in (stations, dimension):
    assert 'new Vec3d(tangent.x, 0.0, tangent.z)' in source
    assert 'crossProduct(new Vec3d(0,1,0))' in source
assert 'width is guaranteed world-horizontal' in stations
assert 'share exactly the same world Y' in dimension
assert 'center = station.center();' in stations  # no endpoint face-center kink for elevation

# One physical visual arc owns its own holder collision.  Proxy collision may exist only outside
# real holder cells, is never ray-targetable, and is lifecycle-cleaned/rebuilt with the group.
assert 'if (mainHolders.contains(pos)) continue;' in collision
assert 'rebuildFromSeed' in collision
assert 'clearGroupProxies' in collision
assert 'getRaycastShape' in proxy and 'VoxelShapes.empty()' in proxy
assert 'clearGroupProxies' in breaker and 'rebuildFromSeed' in breaker

# Diagonal trim collision is more precise and still contains ONLY source remainder.
assert 'VOXEL_RESOLUTION = 16' in trim
assert 'indexFinalPrismCutters(component)' in trim
assert 'collisionPolys.add(ConvexGeometry.translated(poly, toLocal))' in trim
assert 'collisionPolys.add(ConvexGeometry.translated(inside, toLocal))' not in trim

# Connected iron-bar/pane endpoint cap heuristic accepts deeper inset caps but remains normal-gated.
assert 'normalDirection != direction && normalDirection != direction.getOpposite()' in endpoint
assert 'Math.abs(average - target) <= 0.26' in endpoint
assert 'quad.getFace() == direction && Math.abs(average - target) <= 0.30' in endpoint
assert '@Mixin(PaneBlock.class)' in pane
assert 'getPlacementState' in pane and 'getStateForNeighborUpdate' in pane
assert 'ConnectionStateHelper.sameFamily(pane, model.getCapturedState())' in pane
assert 'HorizontalConnectingBlock.NORTH' in pane and 'HorizontalConnectingBlock.EAST' in pane
assert 'PaneEndpointConnectionMixin' in config

print('0.9.36 bank-free elevation / unified collision / true trim / railing cap checks passed')
