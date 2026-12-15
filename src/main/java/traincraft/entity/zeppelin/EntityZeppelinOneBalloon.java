/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.zeppelin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Small one-balloon airship (3.4 wide). */
public class EntityZeppelinOneBalloon extends AbstractZeppelin {

    public EntityZeppelinOneBalloon(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item dropItem() {
        return traincraft.items.TCItems.ZEPPELIN.get();
    }
}
