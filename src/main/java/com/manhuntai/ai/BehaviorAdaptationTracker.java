package com.manhuntai.ai;

public final class BehaviorAdaptationTracker {
    private int shieldBlocks;
    private int bridgesPlaced;
    private int bowShots;
    private int towerEscapes;
    private int caveEscapes;

    public void reset() {
        shieldBlocks = 0;
        bridgesPlaced = 0;
        bowShots = 0;
        towerEscapes = 0;
        caveEscapes = 0;
    }

    public void recordShieldBlock() { shieldBlocks++; }
    public void recordBridgePlaced() { bridgesPlaced++; }
    public void recordBowShot() { bowShots++; }
    public void recordTowerEscape() { towerEscapes++; }
    public void recordCaveEscape() { caveEscapes++; }

    public double getShieldDisableBonus() {
        return Math.min(0.28, shieldBlocks * 0.04);
    }

    public boolean shouldAnticipateBridge() {
        return bridgesPlaced >= 3;
    }

    public boolean shouldZigZagAgainstBow() {
        return bowShots >= 3;
    }

    public boolean shouldCounterTower() {
        return towerEscapes >= 2;
    }

    public boolean shouldSearchCaves() {
        return caveEscapes >= 2;
    }
}
