package com.manhuntai.ai;

import com.manhuntai.config.ManhuntConfig;
import com.manhuntai.entity.ManhuntAgentEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TeamCoordinator {
    public enum HunterRole { AGGRESSOR, DEFENDER, SUPPORT, TRACKER, BUILDER }

    private RegistryKey<World> lastDimension = World.OVERWORLD;
    private Vec3d lastKnownPos = Vec3d.ZERO;
    private long lastSightingTick = 0;
    private final Map<UUID, Double> flankAngles = new HashMap<>();
    private final BehaviorAdaptationTracker adaptation = new BehaviorAdaptationTracker();

    public void reset() {
        lastDimension = World.OVERWORLD;
        lastKnownPos = Vec3d.ZERO;
        lastSightingTick = 0;
        flankAngles.clear();
        adaptation.reset();
    }

    public BehaviorAdaptationTracker getAdaptation() {
        return adaptation;
    }

    public void updateTargetSighting(RegistryKey<World> dimension, Vec3d pos, long tick) {
        this.lastDimension = dimension;
        this.lastKnownPos = pos;
        this.lastSightingTick = tick;
    }

    public Vec3d getLastKnownPos() {
        return lastKnownPos;
    }

    public RegistryKey<World> getLastDimension() {
        return lastDimension;
    }

    public void tick(MinecraftServer server, List<ManhuntAgentEntity> agents, ServerPlayerEntity runner,
                     ManhuntConfig cfg, long tick) {
        ManhuntConfig.DifficultyProfile profile = cfg.resolveProfile();
        if (tick % Math.max(10, profile.coordinationCadenceTicks) != 0) return;

        List<ManhuntAgentEntity> hunters = agents.stream()
                .filter(a -> !a.isSpeedrunner() && !a.isRemoved())
                .toList();

        HunterRole[] order = roleOrderFor(cfg.hunters.teamStrategy);
        for (int i = 0; i < hunters.size(); i++) {
            ManhuntAgentEntity h = hunters.get(i);
            h.setRole(order[i % order.length]);
            double angle = (Math.PI * 2.0 * i) / Math.max(1, hunters.size()) + Math.sin(tick * 0.015) * 0.35;
            flankAngles.put(h.getUuid(), angle);
        }
    }

    public Vec3d getAssignedFlankWaypoint(ManhuntAgentEntity hunter, ServerPlayerEntity runner) {
        double angle = flankAngles.getOrDefault(hunter.getUuid(), 0.0);
        double offset = hunter.getRole() == HunterRole.TRACKER ? 1.5 : 4.0;
        return new Vec3d(
                lastKnownPos.x + Math.cos(angle) * offset,
                lastKnownPos.y,
                lastKnownPos.z + Math.sin(angle) * offset
        );
    }

    private HunterRole[] roleOrderFor(ManhuntConfig.TeamStrategy strategy) {
        return switch (strategy) {
            case RELENTLESS_RUSH -> new HunterRole[]{HunterRole.AGGRESSOR, HunterRole.AGGRESSOR, HunterRole.TRACKER, HunterRole.BUILDER, HunterRole.SUPPORT};
            case SPLIT_AND_SURROUND -> new HunterRole[]{HunterRole.TRACKER, HunterRole.AGGRESSOR, HunterRole.AGGRESSOR, HunterRole.BUILDER, HunterRole.DEFENDER};
            case AMBUSH_AND_TRAP -> new HunterRole[]{HunterRole.TRACKER, HunterRole.BUILDER, HunterRole.DEFENDER, HunterRole.AGGRESSOR, HunterRole.SUPPORT};
            case RESOURCE_FIRST -> new HunterRole[]{HunterRole.BUILDER, HunterRole.SUPPORT, HunterRole.DEFENDER, HunterRole.TRACKER, HunterRole.AGGRESSOR};
            case BAIT_AND_FLANK -> new HunterRole[]{HunterRole.DEFENDER, HunterRole.AGGRESSOR, HunterRole.AGGRESSOR, HunterRole.SUPPORT, HunterRole.TRACKER};
            default -> new HunterRole[]{HunterRole.AGGRESSOR, HunterRole.TRACKER, HunterRole.DEFENDER, HunterRole.SUPPORT, HunterRole.BUILDER};
        };
    }
}
