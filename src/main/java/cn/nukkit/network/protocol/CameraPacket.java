package cn.nukkit.network.protocol;

public class CameraPacket extends DataPacket {
    public static final byte NETWORK_ID = ProtocolInfo.CAMERA_PACKET;

    public long eid;

    @Override
    public void decode() {

    }

    @Override
    public void encode() {
        this.reset();
        this.putVarLong(this.eid);
        this.putVarLong(this.eid);
    }

    @Override
    public byte pid() {
        return NETWORK_ID;
    }
}
