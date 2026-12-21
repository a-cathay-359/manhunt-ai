package com.manhuntai.config;

public class ManhuntConfig {
    public int schemaVersion = 1;
    public String minecraftTarget = "1.21.11";
    public GameMode gameMode = GameMode.CLASSIC_MANHUNT;
    public GoalSettings goal = new GoalSettings();
    public HunterSettings hunters = new HunterSettings();
    public DifficultyProfile aiProfile = DifficultyProfile.forDifficulty(HunterDifficulty.HARD);
    public AdvancedSettings advanced = new AdvancedSettings();

    public enum GameMode {
        CLASSIC_MANHUNT,
        I_AM_THE_HUNTER
    }

    public enum SpeedrunnerGoal {
        DEFEAT_ENDER_DRAGON,
        OBTAIN_ITEM,
        REACH_END,
        SURVIVE_TIME,
        CUSTOM_OBJECTIVE
    }

    public enum HunterDifficulty {
        EASY,
        NORMAL,
        HARD,
        EXPERT,
        INSANE,
        CUSTOM_AI
    }

    public enum TeamStrategy {
        BALANCED_SQUAD,
        RELENTLESS_RUSH,
        SPLIT_AND_SURROUND,
        AMBUSH_AND_TRAP,
        RESOURCE_FIRST,
        BAIT_AND_FLANK
    }

    public enum EquipmentPreset {
        EMPTY_SURVIVAL,
        WOODEN_STARTER,
        IRON_KIT,
        DIAMOND_PVP_KIT,
        CUSTOM_LOADOUT
    }

    public static class GoalSettings {
        public SpeedrunnerGoal type = SpeedrunnerGoal.DEFEAT_ENDER_DRAGON;
        public String targetItemId = "minecraft:diamond";
        public int surviveSeconds = 900;
        public String customName = "Enter the Nether";
        public String customCriteria = "advancement:minecraft:story/enter_the_nether";
    }

    public static class HunterSettings {
        public int count = 3;
        public HunterDifficulty difficulty = HunterDifficulty.HARD;
        public TeamStrategy teamStrategy = TeamStrategy.BALANCED_SQUAD;
        public EquipmentPreset equipmentPreset = EquipmentPreset.EMPTY_SURVIVAL;
    }

    public static class DifficultyProfile {
        public int reactionTicks = 5;
        public double wTapAccuracy = 0.65;
        public double critAttemptRate = 0.62;
        public double strafeFrequency = 0.68;
        public double shieldDisableSkill = 0.72;
        public double clutchSuccessRate = 0.72;
        public double bowLeadSkill = 0.68;
        public int coordinationCadenceTicks = 30;
        public double engageConfidenceBias = 1.0;
        public double retreatHealthThreshold = 8.0;
        public double adaptationRate = 0.65;

        public static DifficultyProfile forDifficulty(HunterDifficulty diff) {
            DifficultyProfile p = new DifficultyProfile();
            switch (diff) {
                case EASY -> {
                    p.reactionTicks = 10; p.wTapAccuracy = 0.15; p.critAttemptRate = 0.20;
                    p.strafeFrequency = 0.25; p.shieldDisableSkill = 0.20; p.clutchSuccessRate = 0.25;
                    p.bowLeadSkill = 0.20; p.coordinationCadenceTicks = 80; p.engageConfidenceBias = 0.85;
                    p.retreatHealthThreshold = 6.0; p.adaptationRate = 0.20;
                }
                case NORMAL -> {
                    p.reactionTicks = 7; p.wTapAccuracy = 0.40; p.critAttemptRate = 0.42;
                    p.strafeFrequency = 0.48; p.shieldDisableSkill = 0.48; p.clutchSuccessRate = 0.50;
                    p.bowLeadSkill = 0.45; p.coordinationCadenceTicks = 50; p.engageConfidenceBias = 0.95;
                    p.retreatHealthThreshold = 7.0; p.adaptationRate = 0.40;
                }
                case HARD -> { /* defaults */ }
                case EXPERT -> {
                    p.reactionTicks = 3; p.wTapAccuracy = 0.84; p.critAttemptRate = 0.80;
                    p.strafeFrequency = 0.85; p.shieldDisableSkill = 0.88; p.clutchSuccessRate = 0.86;
                    p.bowLeadSkill = 0.84; p.coordinationCadenceTicks = 18; p.engageConfidenceBias = 1.08;
                    p.retreatHealthThreshold = 9.0; p.adaptationRate = 0.84;
                }
                case INSANE -> {
                    p.reactionTicks = 2; p.wTapAccuracy = 0.96; p.critAttemptRate = 0.92;
                    p.strafeFrequency = 0.95; p.shieldDisableSkill = 0.96; p.clutchSuccessRate = 0.94;
                    p.bowLeadSkill = 0.94; p.coordinationCadenceTicks = 10; p.engageConfidenceBias = 1.15;
                    p.retreatHealthThreshold = 10.0; p.adaptationRate = 0.96;
                }
                case CUSTOM_AI -> { /* retain user-edited values */ }
            }
            return p;
        }
    }

    public static class AdvancedSettings {
        public boolean strictSurvivalProgression = true;
        public boolean allowNetherProgression = true;
        public boolean sharedTeamResources = true;
        public boolean behavioralAdaptation = true;
        public boolean avoidFriendlyCollisions = true;
        public boolean activateOnFirstMove = true;
        public boolean inventoryOnlyClutches = true;
        public boolean noInfiniteResources = true;
        public boolean autoCleanupOnStop = true;
        public int spawnMinRadius = 18;
        public int spawnMaxRadius = 32;
        public int compassUpdateIntervalTicks = 20;
        public int maxActivePathNodes = 256;
        public boolean allowLavaAndRodTactics = true;
        public String aiSpeedrunnerSkill = "STRONG";
    }

    public DifficultyProfile resolveProfile() {
        if (hunters.difficulty == HunterDifficulty.CUSTOM_AI) {
            return aiProfile;
        }
        return DifficultyProfile.forDifficulty(hunters.difficulty);
    }

    public void clamp() {
        hunters.count = Math.max(gameMode == GameMode.I_AM_THE_HUNTER ? 0 : 1, Math.min(20, hunters.count));
        goal.surviveSeconds = Math.max(30, Math.min(7200, goal.surviveSeconds));
        advanced.spawnMinRadius = Math.max(6, Math.min(64, advanced.spawnMinRadius));
        advanced.spawnMaxRadius = Math.max(advanced.spawnMinRadius + 4, Math.min(96, advanced.spawnMaxRadius));
        advanced.compassUpdateIntervalTicks = Math.max(5, Math.min(200, advanced.compassUpdateIntervalTicks));
        advanced.maxActivePathNodes = Math.max(64, Math.min(1024, advanced.maxActivePathNodes));
        // Enforce strict survival inventory rules when active
        if (advanced.strictSurvivalProgression) {
            hunters.equipmentPreset = EquipmentPreset.EMPTY_SURVIVAL;
        }
        advanced.inventoryOnlyClutches = true;
        advanced.noInfiniteResources = true;
    }
}
