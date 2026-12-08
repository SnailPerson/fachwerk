package com.syl.beams.attachment;

import com.syl.beams.items.BeamMaterial;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

public record BeamPlacementData(
        BlockPos pos, Direction face, int u, int v, int d, int linkId, BlockPos resolvedAnchorPos, BeamMaterial material
) {

    private static final int OUTER_DEPTH = 4;

    public static BeamPlacementData of(BlockPos pos, Direction face, int u, int v, int d) {

        return new BeamPlacementData(pos, face, u, v, d, -1, pos.relative(face), new BeamMaterial("", false));
    }

    public BeamPlacementData withPlacement(int linkId, BlockPos resolvedAnchorPos, BeamMaterial material) {
        return new BeamPlacementData(pos, face, u, v, d, linkId, resolvedAnchorPos, material);
    }

    public static final Codec<BeamPlacementData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            BlockPos.CODEC.fieldOf("pos").forGetter(BeamPlacementData::pos),
            Direction.CODEC.fieldOf("face").forGetter(BeamPlacementData::face),
            Codec.INT.fieldOf("u").forGetter(BeamPlacementData::u),
            Codec.INT.fieldOf("v").forGetter(BeamPlacementData::v),
            Codec.INT.optionalFieldOf("d", OUTER_DEPTH).forGetter(BeamPlacementData::d),
            Codec.INT.fieldOf("linkId").forGetter(BeamPlacementData::linkId),
            BlockPos.CODEC.fieldOf("resolvedAnchorPos").forGetter(BeamPlacementData::resolvedAnchorPos),
            BeamMaterial.CODEC.forGetter(BeamPlacementData::material)
    ).apply(inst, BeamPlacementData::new));

    private record UVD(int u, int v, int d) {}

    private static final StreamCodec<ByteBuf, UVD> UVD_STREAM_CODEC =
            ByteBufCodecs.VAR_INT.map(
                    packed -> new UVD((packed >> 8) & 0xFF, (packed >> 4) & 0xF, packed & 0xF),
                    uvd -> (uvd.u() << 8) | (uvd.v() << 4) | uvd.d()
            );

    public static final StreamCodec<FriendlyByteBuf, BeamPlacementData> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, BeamPlacementData::pos,
                    Direction.STREAM_CODEC, BeamPlacementData::face,
                    UVD_STREAM_CODEC, bpd -> new UVD(bpd.u(), bpd.v(), bpd.d()),
                    ByteBufCodecs.INT, BeamPlacementData::linkId,
                    BlockPos.STREAM_CODEC, BeamPlacementData::resolvedAnchorPos,
                    BeamMaterial.STREAM_CODEC, BeamPlacementData::material,
                    (pos, face, uvd, linkId, anchor, material) ->
                            new BeamPlacementData(pos, face, uvd.u(), uvd.v(), uvd.d(), linkId, anchor, material)
            );

    public Vec3 toWorldVec3() {
        return snapToWorld(pos, face, u, v, d);
    }

    public BlockPos idealAnchorPos() {
        return pos.relative(face);
    }

    public BlockPos anchorBlockPos() {
        return resolvedAnchorPos;
    }

    public static Vec3 snapToWorld(BlockPos pos, Direction face, int u, int v, int d) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;

        double du = (u - 2) / 4.0;
        double dv = (v - 2) / 4.0;
        double dd = (d - 2) / 4.0;

        return switch (face.getAxis()) {
            case Y -> new Vec3(cx + du, cy + dd, cz + dv);
            case Z -> new Vec3(cx + du, cy + dv, cz + dd);
            case X -> new Vec3(cx + dd, cy + dv, cz + du);
        };
    }

    public static int[] snapHit(Vec3 hitLocation, BlockPos pos, Direction face) {
        double lx = hitLocation.x - pos.getX() - 0.5;
        double ly = hitLocation.y - pos.getY() - 0.5;
        double lz = hitLocation.z - pos.getZ() - 0.5;

        double rawU, rawV, rawD;
        switch (face) {
            case UP, DOWN -> { rawU = lx; rawV = lz; rawD = ly; }
            case NORTH, SOUTH -> { rawU = lx; rawV = ly; rawD = lz; }
            default -> { rawU = lz; rawV = ly; rawD = lx; }
        }

        int u = (int) Math.round(rawU * 4 + 2);
        int v = (int) Math.round(rawV * 4 + 2);
        int d = (int) Math.round(rawD * 4 + 2);
        return new int[]{ Math.clamp(u, 0, 4), Math.clamp(v, 0, 4), Math.clamp(d, 0, 4) };
    }

    public int itemsRequired(Vec3 targetWorld) {
        double dist = toWorldVec3().distanceTo(targetWorld);
        return costForLength(dist);
    }

    public static int costForLength(double distance) {
        return Math.max(1, (int) Math.ceil(distance));
    }
}
