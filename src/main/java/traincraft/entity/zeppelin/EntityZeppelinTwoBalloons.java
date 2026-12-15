/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.entity.zeppelin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Heavy two-balloon airship. */
public class EntityZeppelinTwoBalloons extends AbstractZeppelin {

    public EntityZeppelinTwoBalloons(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected Item dropItem() {
        return traincraft.items.TCItems.AIRSHIP.get();
    }
}
