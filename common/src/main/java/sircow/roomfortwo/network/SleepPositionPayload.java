package sircow.roomfortwo.network;

import net.minecraft.network.FriendlyByteBuf;
import sircow.roomfortwo.util.SleepPosition;

public record SleepPositionPayload(SleepPosition position) {
    public SleepPositionPayload(FriendlyByteBuf buf) {
        this(readPosition(buf));
    }

    private static SleepPosition readPosition(FriendlyByteBuf buf) {
        int ordinal = buf.readVarInt();
        SleepPosition[] values = SleepPosition.values();

        return ordinal >= 0 && ordinal < values.length ? values[ordinal] : SleepPosition.NONE;
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(this.position.ordinal());
    }
}
