package cn.nukkit.network.protocol;

public class ServerToClientHandshakePacket extends DataPacket{

    public static final byte NETWORK_ID = ProtocolInfo.SERVER_TO_CLIENT_HANDSHAKE_PACKET;

    public String publicKey;
    public String serverToken;

    @Override
    public void decode() {
        this.publicKey = this.getString();
        this.serverToken = this.getString();
    }

    @Override
    public void encode() {
        this.reset();
        this.putString(this.publicKey);
        this.putString(this.serverToken);
    }

    @Override
    public byte pid() {
        return NETWORK_ID;
    }
}
