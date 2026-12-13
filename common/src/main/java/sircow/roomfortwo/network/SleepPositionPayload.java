package sircow.roomfortwo.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;
import sircow.roomfortwo.Constants;
import sircow.roomfortwo.util.SleepPosition;

public record SleepPositionPayload(SleepPosition position) implements CustomPacketPayload {
    public static final Type<SleepPositionPayload> TYPE = new Type<>(Constants.id("sleep_position"));

    public static final StreamCodec<FriendlyByteBuf, SleepPositionPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> buf.writeVarInt(payload.position().ordinal()),
            buf -> {
                int ordinal = buf.readVarInt();
                SleepPosition[] values = SleepPosition.values();

                return new SleepPositionPayload(ordinal >= 0 && ordinal < values.length ? values[ordinal] : SleepPosition.NONE);
            }
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
