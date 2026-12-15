package com.t4game;

import android.os.SystemClock;
import com.t4game.CastRoundProtocol;
import java.util.ArrayDeque;

/* loaded from: classes.dex */
public final class AutoCombatController {
    public static final byte ACTIVE = 2;
    public static final byte ARMING_NORMAL = 1;
    private static final long ARM_TIMEOUT_MS = 5000;
    public static final byte IDLE = 0;
    private long armedAtMs;
    CastRoundProtocol.State castLifecycle;
    private int generation;
    private GameWorld owner;
    private int playerCursor;
    private boolean playerCustom;
    private GScene playerScene;
    public HangupAnchor v13Anchor;
    public int v54NavAck;
    public int v54NavActive;
    public TcpNetwork v54NavNetwork;
    public int v54NavPath;
    public ArrayDeque v54NavRequests;
    public GUser v54NavUser;
    public int v54TraceCount;
    public long v54TraceWindow;
    private byte state = 0;
    private boolean accepted = false;
    private int playerPendingSlot = -2;
    private int playerPendingGeneration = -1;
    private int targetId = -1;
    private byte targetType = -1;
    private short sceneId = -1;

    public void tick() {
        GameWorld gameWorld;
        if ((this.state == 2 && this.playerScene == this.owner.scene && this.owner.v6CanContinueAutoCombat(this.sceneId) && this.owner.user.controlType == 3 && this.owner.user.skillPos >= 5 && this.owner.user.v6ApproachScene == this.owner.scene && (this.owner.user.actionType == 1 || AutoAttackApproach.settling(this.owner))) || CastRoundProtocol.waiting(this.owner) || tickMonsterCustom()) {
            return;
        }
        if (this.playerCustom) {
            GameWorld gameWorld2 = this.owner;
            if (gameWorld2.scene != this.playerScene || !gameWorld2.v6CanContinueAutoCombat(this.sceneId) || !gameWorld2.v6IsAutoTargetCurrent(this.targetId, this.targetType, this.sceneId)) {
                gameWorld2.v6CancelAutoCombat();
                return;
            } else {
                gameWorld2.v6SetLegacyAutoAttackFlag(true);
                gameWorld2.v6RunPlayerCombatCycle();
                return;
            }
        }
        byte b = this.state;
        if (b != 3) {
            if (b != 1) {
                if (b == 2) {
                    gameWorld = this.owner;
                    if (gameWorld.v6IsAutoTargetCurrent(this.targetId, this.targetType, this.sceneId)) {
                        gameWorld.v6SetLegacyAutoAttackFlag(true);
                        gameWorld.v6RunAutoCombatCycle();
                        return;
                    }
                    if (this.targetType == 2) {
                        this.generation++;
                        this.state = (byte) 3;
                        this.targetId = -1;
                        this.accepted = false;
                        gameWorld.v6SetLegacyAutoAttackFlag(false);
                        this.armedAtMs = 0L;
                    }
                }
                syncLegacyFlag();
                return;
            }
            long currentTimeMillis = System.currentTimeMillis() - this.armedAtMs;
            if (currentTimeMillis >= 0 && currentTimeMillis <= ARM_TIMEOUT_MS) {
                gameWorld = this.owner;
                if (gameWorld.v6IsAutoTargetCurrent(this.targetId, this.targetType, this.sceneId)) {
                    if (!this.accepted) {
                        gameWorld.v6RetryPendingNormalAttack();
                    } else if (gameWorld.v6IsNormalAttackLifecycleComplete()) {
                        this.state = (byte) 2;
                        gameWorld.v6SetLegacyAutoAttackFlag(true);
                        return;
                    }
                    syncLegacyFlag();
                    return;
                }
                if (this.targetType == 2 && (this.state == 2 || this.accepted)) {
                    this.generation++;
                    this.state = (byte) 3;
                    this.targetId = -1;
                    this.accepted = false;
                    gameWorld.v6SetLegacyAutoAttackFlag(false);
                    this.armedAtMs = 0L;
                }
            }
            cancel();
        }
        GameWorld gameWorld3 = this.owner;
        if (gameWorld3.v6CanContinueAutoCombat(this.sceneId)) {
            long uptimeMillis = SystemClock.uptimeMillis();
            if (uptimeMillis >= this.armedAtMs) {
                this.armedAtMs = uptimeMillis + 500;
                int v6FindNextAutoTarget = gameWorld3.v6FindNextAutoTarget();
                if (v6FindNextAutoTarget > 0) {
                    onNormalAttackSent(v6FindNextAutoTarget, (byte) 2);
                    gameWorld3.v6RetryPendingNormalAttack();
                    return;
                }
                return;
            }
            return;
        }
        cancel();
    }

    public AutoCombatController(GameWorld gameWorld) {
        this.owner = gameWorld;
    }

    private boolean tickMonsterCustom() {
        if (this.playerCustom || this.targetType != 2 || this.playerScene == null || !(this.state == 2 || this.state == 3)) {
            return false;
        }
        if (this.playerScene == this.owner.scene && this.owner.v6CanContinueAutoCombat(this.sceneId)) {
            if (this.state == 2) {
                boolean v6IsAutoTargetCurrent = this.owner.v6IsAutoTargetCurrent(this.targetId, this.targetType, this.sceneId);
                GameWorld gameWorld = this.owner;
                if (v6IsAutoTargetCurrent) {
                    gameWorld.v6SetLegacyAutoAttackFlag(true);
                    this.owner.v6RunAutoCombatCycle();
                    return true;
                }
                AutoAttackApproach.cancel(gameWorld);
                this.generation++;
                this.playerPendingSlot = -2;
                this.playerPendingGeneration = -1;
                this.state = (byte) 3;
                this.targetId = -1;
                this.accepted = false;
                this.armedAtMs = 0L;
                this.owner.v6SetLegacyAutoAttackFlag(false);
            }
            long uptimeMillis = SystemClock.uptimeMillis();
            if (uptimeMillis < this.armedAtMs) {
                return true;
            }
            this.armedAtMs = uptimeMillis + 500;
            int v6FindNextAutoTarget = this.owner.v6FindNextAutoTarget();
            if (v6FindNextAutoTarget > 0 && startMonsterAttack(v6FindNextAutoTarget, false)) {
                this.owner.v6RunAutoCombatCycle();
            }
            return true;
        }
        this.owner.v6CancelAutoCombat();
        return true;
    }

    public void cancel() {
        HangupAnchor.cancelled(this.owner);
        HangupAnchor.clear(this.owner);
        this.generation++;
        this.playerCustom = false;
        this.playerScene = null;
        this.playerCursor = 0;
        this.playerPendingSlot = -2;
        this.playerPendingGeneration = -1;
        this.state = (byte) 0;
        this.accepted = false;
        this.armedAtMs = 0L;
        this.targetId = -1;
        this.targetType = (byte) -1;
        this.sceneId = (short) -1;
        this.owner.v6SetLegacyAutoAttackFlag(false);
    }

    public void clearPlayerPending() {
        if (isCustomCombat()) {
            this.generation++;
            this.playerPendingSlot = -2;
            this.playerPendingGeneration = -1;
        }
    }

    public int getGeneration() {
        return this.generation;
    }

    public byte getState() {
        return this.state;
    }

    public int getTargetId() {
        return this.targetId;
    }

    public boolean isActive() {
        return this.state == 2;
    }

    public boolean isAwaitingNormalResult() {
        return this.state == 1 && !this.accepted;
    }

    public boolean isCustomCombat() {
        if (this.state != 2 || (!this.playerCustom && (this.targetType != 2 || this.playerScene == null))) {
            return false;
        }
        return true;
    }

    public boolean isPlayerCustom() {
        return this.playerCustom && this.state == 2;
    }

    public void onManualShortcut() {
        cancel();
    }

    public void onNormalAttackSent(int i, byte b) {
        if (!isCustomCombat()) {
            if (b != 2) {
                if (this.playerCustom) {
                    return;
                }
                byte b2 = this.state;
                if (b2 == 2) {
                    if ((i != this.targetId || b != this.targetType) && this.owner.v6IsAutoTargetCurrent(this.targetId, this.targetType, this.sceneId)) {
                        return;
                    }
                } else if (b2 == 1 && i == this.targetId && b == this.targetType && this.owner.v6GetSceneId() == this.sceneId) {
                    return;
                }
                this.generation++;
                this.state = (byte) 1;
                this.targetId = i;
                this.targetType = b;
                GameWorld gameWorld = this.owner;
                this.sceneId = gameWorld.v6GetSceneId();
                this.accepted = false;
                this.armedAtMs = System.currentTimeMillis();
                gameWorld.v6SetLegacyAutoAttackFlag(false);
                return;
            }
            startMonsterAttack(i, false);
        }
    }

    public void onPlayerAttackSent(int i, boolean z) {
        if (isCustomCombat()) {
            if (this.owner.scene == this.playerScene && this.owner.sceneId == this.sceneId) {
                if (i < -1 || i != this.playerPendingSlot || this.playerPendingGeneration != this.generation) {
                    return;
                }
                if (z) {
                    this.playerPendingSlot = -2;
                    this.playerPendingGeneration = -1;
                    if (i >= 0) {
                        this.playerCursor = (i + 1) % 5;
                        return;
                    }
                    return;
                }
            }
            cancel();
        }
    }

    public boolean onSkillResult(int i, byte b, int i2, int i3, byte b2) {
        if (!this.playerCustom && this.state == 1 && b == 3) {
            GameWorld gameWorld = this.owner;
            if (i == gameWorld.v6GetRoleId()) {
                if ((i2 == -1 || i2 == 0 || i2 == 1) && i3 == this.targetId && b2 == this.targetType && gameWorld.v6GetSceneId() == this.sceneId) {
                    this.accepted = true;
                    return true;
                }
                return false;
            }
            return false;
        }
        return false;
    }

    public int playerCursor() {
        return this.playerCursor;
    }

    public int playerPendingSlot() {
        return this.playerPendingSlot;
    }

    public void restoreTargetIfActive() {
        if ((!isCustomCombat() || !RoundTwoClientSkillState.blocksSkill(this.owner)) && this.state == 2) {
            this.owner.v6IsAutoTargetCurrent(this.targetId, this.targetType, this.sceneId);
        }
    }

    public boolean sameMonsterTarget(int i) {
        if (!this.playerCustom && this.state == 2 && this.targetType == 2 && this.targetId == i && this.playerScene == this.owner.scene && this.sceneId == this.owner.sceneId) {
            return true;
        }
        return false;
    }

    public boolean samePlayerTarget(int i, byte b) {
        if (isPlayerCustom() && i == this.targetId && b == this.targetType) {
            GameWorld gameWorld = this.owner;
            if (gameWorld.scene == this.playerScene && gameWorld.sceneId == this.sceneId) {
                return true;
            }
            return false;
        }
        return false;
    }

    public void selectPlayerSlot(int i) {
        if (isCustomCombat() && i >= -1 && i <= 4 && this.playerPendingSlot == -2) {
            this.playerPendingSlot = i;
            this.playerPendingGeneration = this.generation;
        }
    }

    public boolean startMonsterAttack(int i, boolean z) {
        boolean z2;
        if (i > 0 && this.owner != null && this.owner.v6CanContinueAutoCombat(this.owner.sceneId)) {
            GameWorld gameWorld = this.owner;
            short s = this.owner.sceneId;
            if (HangupAnchor.canStart(gameWorld, i, z) && gameWorld.v6IsAutoTargetCurrent(i, (byte) 2, s)) {
                if (sameMonsterTarget(i)) {
                    return true;
                }
                if (z || this.playerCustom || this.targetType != 2 || this.playerScene != this.owner.scene || this.sceneId != this.owner.sceneId || (this.state != 2 && this.state != 3)) {
                    z2 = false;
                } else {
                    z2 = true;
                }
                AutoAttackApproach.cancel(this.owner);
                this.generation++;
                if (!z2) {
                    this.playerCursor = 0;
                    HangupAnchor.clear(this.owner);
                    this.v13Anchor = new HangupAnchor(this.owner);
                }
                this.playerCustom = false;
                this.state = (byte) 2;
                this.targetId = i;
                this.targetType = (byte) 2;
                this.sceneId = this.owner.sceneId;
                this.playerScene = this.owner.scene;
                this.playerPendingSlot = -2;
                this.playerPendingGeneration = -1;
                this.accepted = false;
                this.armedAtMs = 0L;
                GameWorld gameWorld2 = this.owner;
                gameWorld2.v6SetLegacyAutoAttackFlag(true);
                HangupAnchor.lockTarget(gameWorld2);
                return true;
            }
        }
        return false;
    }

    public boolean startPlayerAttack(int i, byte b) {
        GameWorld gameWorld;
        if (b == 3 && i > 0 && (gameWorld = this.owner) != null && i != gameWorld.v6GetRoleId()) {
            short v6GetSceneId = gameWorld.v6GetSceneId();
            if (gameWorld.v6CanContinueAutoCombat(v6GetSceneId) && gameWorld.v6IsAutoTargetCurrent(i, b, v6GetSceneId)) {
                if (!samePlayerTarget(i, b)) {
                    this.generation++;
                    gameWorld = this.owner;
                    HangupAnchor.clear(gameWorld);
                    this.playerCustom = true;
                    this.state = (byte) 2;
                    this.targetId = i;
                    this.targetType = b;
                    this.sceneId = v6GetSceneId;
                    this.playerScene = gameWorld.scene;
                    this.accepted = false;
                    this.playerCursor = 0;
                    this.armedAtMs = 0L;
                    this.playerPendingSlot = -2;
                    this.playerPendingGeneration = -1;
                }
                gameWorld.v6SetLegacyAutoAttackFlag(true);
                return true;
            }
        }
        return false;
    }

    public void syncLegacyFlag() {
        this.owner.v6SetLegacyAutoAttackFlag(isActive());
    }
}
