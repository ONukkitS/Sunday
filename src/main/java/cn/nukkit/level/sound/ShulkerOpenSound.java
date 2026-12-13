package cn.nukkit.level.sound;

import cn.nukkit.math.Vector3;
import cn.nukkit.network.protocol.LevelSoundEventPacket;

public class ShulkerOpenSound extends LevelSoundEventSound {

    public ShulkerOpenSound(Vector3 pos) {
        super(pos, LevelSoundEventPacket.SOUND_SHULKERBOX_OPEN, 1, 1);
    }

}
