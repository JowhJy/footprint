package com.jowhjy.mixin;

import com.google.common.collect.ImmutableList;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import net.minecraft.world.level.entity.ChunkEntities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.CompletableFuture;

@Mixin(ChunkStatusTasks.class)
public class ChunkStatusTasks_Mixin {

    @ModifyReturnValue(method = "generateSpawn", at = @At("RETURN"))
    private static CompletableFuture<ChunkAccess> footprint$clearEntitiesWhenGeneratingEntities(
            CompletableFuture<ChunkAccess> original,
            WorldGenContext context,
            ChunkStep step,
            StaticCache2D<GenerationChunkHolder> chunks,
            ChunkAccess chunk) {
        if (chunk.isUpgrading()) {
            return original;
        }

        ChunkPos pos = chunk.getPos();
        ServerLevel level = context.level();
        return original.thenApplyAsync(resultChunk -> {
            ((PersistentEntitySectionManager_Accessor) ((ServerLevel_Accessor) level).getEntityManagerNotTesting())
                    .footprint$getPermanentStorage()
                    .storeEntities(new ChunkEntities<>(pos, ImmutableList.of()));
            return resultChunk;
        }, context.mainThreadExecutor());
    }
}
