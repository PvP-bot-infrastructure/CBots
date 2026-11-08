package ru.stepan1411.cbots.bot;

import io.netty.channel.ChannelFutureListener;
import net.minecraft.network.Connection;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.PacketListener;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;

/**
 * A connection that never touches the network.
 * <p>
 * Every outbound packet is discarded, so a fake player costs nothing in serialization or I/O.
 * Disconnecting is driven explicitly by {@link BotManager}, which is why all disconnect
 * callbacks are no-ops here.
 */
public final class FakeConnection extends Connection {

    public FakeConnection() {
        super(PacketFlow.SERVERBOUND);
    }

    @Override
    public <T extends PacketListener> void setupInboundProtocol(ProtocolInfo<T> protocolInfo, T listener) {
        // No inbound protocol is ever installed.
    }

    @Override
    public void setupOutboundProtocol(ProtocolInfo<?> protocolInfo) {
        // No outbound protocol is ever installed.
    }

    @Override
    public void send(Packet<?> packet) {
        // Discard.
    }

    @Override
    public void send(Packet<?> packet, ChannelFutureListener listener) {
        // Discard.
    }

    @Override
    public void send(Packet<?> packet, ChannelFutureListener listener, boolean flush) {
        // Discard.
    }

    @Override
    public void flushChannel() {
        // Nothing to flush.
    }

    @Override
    public void setReadOnly() {
        // Nothing to close.
    }

    @Override
    public void handleDisconnection() {
        // BotManager removes the bot from the player list explicitly.
    }

    @Override
    public void disconnect(Component reason) {
        // PlayerList#removeAll calls this during shutdown. Keep it silent so iteration stays stable.
    }

    @Override
    public void disconnect(DisconnectionDetails details) {
        // BotManager removes the bot from the player list explicitly.
    }

    @Override
    public boolean isConnected() {
        return true;
    }

    @Override
    public boolean isConnecting() {
        return false;
    }
}
