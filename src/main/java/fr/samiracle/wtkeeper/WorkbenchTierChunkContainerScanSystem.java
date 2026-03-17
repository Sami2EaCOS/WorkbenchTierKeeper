package fr.samiracle.wtkeeper;

import com.hypixel.hytale.component.AddReason;
import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.HolderSystem;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.universe.world.chunk.BlockComponentChunk;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.universe.world.meta.state.ItemContainerBlockState;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;

import javax.annotation.Nonnull;

public class WorkbenchTierChunkContainerScanSystem extends HolderSystem<ChunkStore> {

    private final ComponentType<ChunkStore, WorkbenchUpgradeChunk> componentType;
    private final WorkbenchTierItemNormalizer normalizer;

    public WorkbenchTierChunkContainerScanSystem(
            ComponentType<ChunkStore, WorkbenchUpgradeChunk> componentType,
            String metaKey
    ) {
        this.componentType = componentType;
        this.normalizer = new WorkbenchTierItemNormalizer(metaKey);
    }

    @Override
    public Query<ChunkStore> getQuery() {
        return WorldChunk.getComponentType();
    }

    @Override
    public void onEntityAdd(
            @Nonnull Holder<ChunkStore> holder,
            @Nonnull AddReason reason,
            @Nonnull Store<ChunkStore> store
    ) {
        holder.ensureComponent(componentType);

        BlockComponentChunk blockComponent = holder.getComponent(BlockComponentChunk.getComponentType());
        if (blockComponent == null) {
            return;
        }

        Int2ObjectMap<Holder<ChunkStore>> entityHolders = blockComponent.getEntityHolders();
        for (Holder<ChunkStore> blockHolder : entityHolders.values()) {
            Archetype<ChunkStore> archetype = blockHolder.getArchetype();
            for (int i = archetype.getMinIndex(); i < archetype.length(); i++) {
                ComponentType<ChunkStore, ?> type = archetype.get(i);
                if (type != null && ItemContainerBlockState.class.isAssignableFrom(type.getTypeClass())) {
                    Object component = blockHolder.getComponent(type);
                    if (component instanceof ItemContainerBlockState) {
                        ItemContainer container = ((ItemContainerBlockState) component).getItemContainer();
                        normalizer.normalizeContainer(container);
                    }
                    break;
                }
            }
        }
    }

    @Override
    public void onEntityRemoved(
            @Nonnull Holder<ChunkStore> holder,
            @Nonnull RemoveReason reason,
            @Nonnull Store<ChunkStore> store
    ) {
        // No-op.
    }
}
