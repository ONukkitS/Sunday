package cn.nukkit.level.sound;

import cn.nukkit.math.Vector3;
import cn.nukkit.network.protocol.LevelSoundEventPacket;

public class ShulkerCloseSound extends LevelSoundEventSound {

     public ShulkerCloseSound(Vector3 pos) {
        super(pos, LevelSoundEventPacket.SOUND_SHULKERBOX_CLOSED, 1, 1);
    }

}
