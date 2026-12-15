package com.t4game;

import com.t4game.mmorpg.dreamgame.MessageCommands;

/* loaded from: classes.dex */
public final class CastRoundProtocol {
    static final int CANCEL = 4;
    static final int END = 3;
    static final int MAGIC = 1129468721;
    static final int MAGIC_V2 = 1129468722;
    static final int PART = 2;
    static final int START = 1;
    static final int WAIT = 5;

    static final class State {
        boolean accepted;
        int baseDuration;
        long cancelAt;
        boolean cancelSent;
        RoleQuickUse cancelledQuick;
        boolean closed;
        int duration;
        int effectiveDuration;
        int lastPhase;
        int packetBytes;
        RoleQuickUse quick;
        int remaining;
        long round;
        GBaseSprite target;

        State() {
        }
    }

    private static State state(GameWorld gameWorld) {
        if (gameWorld.autoCombatController.castLifecycle == null) {
            gameWorld.autoCombatController.castLifecycle = new State();
        }
        return gameWorld.autoCombatController.castLifecycle;
    }

    private CastRoundProtocol() {
    }

    public static boolean mayUseQuickSkill(GameWorld gameWorld, int i) {
        if (waiting(gameWorld)) {
            return gameWorld.castRoundLocalFinish && i == gameWorld.castRoundSlot && !state(gameWorld).cancelSent;
        }
        return true;
    }

    public static boolean allowed(GameWorld gameWorld) {
        return gameWorld.castPacketAllowed;
    }

    static void append(IoBuffer ioBuffer, long j, int i) {
        ioBuffer.putInt(MAGIC_V2);
        ioBuffer.putLong(j);
        ioBuffer.putByte((byte) i);
    }

    public static void begin(GameWorld gameWorld, int i) {
        long j;
        State state = new State();
        gameWorld.autoCombatController.castLifecycle = state;
        gameWorld.castRoundCounter = Math.max(gameWorld.castRoundCounter + 1, System.currentTimeMillis());
        gameWorld.castRoundPending = gameWorld.castRoundCounter;
        state.round = gameWorld.castRoundPending;
        gameWorld.castRoundSkill = i;
        gameWorld.castRoundSlot = gameWorld.quickLeadIndex;
        gameWorld.castRoundScene = gameWorld.scene;
        gameWorld.castRoundSceneId = gameWorld.sceneId;
        gameWorld.castRoundNetwork = gameWorld.network;
        gameWorld.castRoundOutput = gameWorld.network.ownedOutput;
        gameWorld.castRoundUser = gameWorld.user;
        if (gameWorld.castRoundSlot >= 0 && gameWorld.castRoundSlot < gameWorld.quickUse1.length && (gameWorld.quickUse1[gameWorld.castRoundSlot] instanceof RoleQuickUse)) {
            j = ((RoleQuickUse) gameWorld.quickUse1[gameWorld.castRoundSlot]).QUICK_SKILL_LEADCD;
        } else {
            j = 0;
        }
        gameWorld.castRoundDeadline = System.currentTimeMillis() + Math.max(15000L, j + Defaults.chatLimitTime);
        gameWorld.castRoundBound = false;
        gameWorld.user.castDisplayRound = gameWorld.castRoundPending;
        gameWorld.user.castDisplayActive = true;
        append(gameWorld.sendBuffer, gameWorld.castRoundPending, 1);
    }

    public static void actorAction(GameWorld gameWorld, GSprite gSprite, byte b, byte b2) {
        if ((gSprite != gameWorld.user || (!gameWorld.user.v112ManualMoveCancelled && gameWorld.castPacketRound != 0)) && terminal(gameWorld)) {
            gSprite.setAction(b, b2);
        }
    }

    public static void actorEffects(GameWorld gameWorld, GSprite gSprite, RoleSkillEffectData roleSkillEffectData, int i, int i2) {
        if (gSprite == gameWorld.user && (gameWorld.user.v112ManualMoveCancelled || gameWorld.castPacketRound == 0)) {
            roleSkillEffectData.playHitEffects(gSprite);
        } else if (terminal(gameWorld)) {
            gSprite.setServerSkillActionList(roleSkillEffectData, i, i2);
        } else {
            roleSkillEffectData.playHitEffects(gSprite);
        }
    }

    public static void bind(GameWorld gameWorld, int i) {
        if (gameWorld.castRoundPending > 0 && i >= 0 && i < gameWorld.quickUse1.length && gameWorld.quickUse1[i].QUICK_SKILL_ID == gameWorld.castRoundSkill && identity(gameWorld)) {
            if (!gameWorld.castRoundBound) {
                state(gameWorld).target = gameWorld.scene.getSpriteFromHash(gameWorld.skillLeadChoicedSpriteId, gameWorld.skillLeadChoicedSpriteType);
            }
            append(gameWorld.sendBuffer, gameWorld.castRoundPending, 2);
            gameWorld.castRoundBound = true;
        }
    }

    public static boolean cancelPacket(GameWorld gameWorld) {
        open(gameWorld, MessageCommands.COLLECTION_MESSAGE);
        if (gameWorld.castPacketRound == 0 && gameWorld.castRoundPending == 0) {
            return false;
        }
        gameWorld.readBuffer.getByte();
        finish(gameWorld);
        return true;
    }

    public static void finish(GameWorld gameWorld) {
        IoBuffer ioBuffer = gameWorld.readBuffer;
        if (gameWorld.castPacketRound > 0) {
            if (ioBuffer.getIndex() != gameWorld.castPacketEnd - state(gameWorld).packetBytes) {
                throw new IllegalStateException("cast round payload boundary");
            }
            ioBuffer.skipByte(state(gameWorld).packetBytes);
        }
        if (gameWorld.castPacketRound > 0 && terminal(gameWorld)) {
            GUser gUser = gameWorld.castPacketActor;
            if (gUser != null) {
                gUser.castDisplayActive = false;
            }
            if (gUser == gameWorld.user && gameWorld.castRoundPending == gameWorld.castPacketRound) {
                int i = gameWorld.castRoundSlot;
                finishOwnedVisual(gameWorld);
                restoreDuration(gameWorld);
                gameWorld.castRoundPending = 0L;
                if (i >= 0 && i < gameWorld.quickUse1.length && (gameWorld.quickUse1[i] instanceof RoleQuickUse) && (!state(gameWorld).cancelSent ? ((RoleQuickUse) gameWorld.quickUse1[i]).QUICK_SKILL_ACTIVE == 1 : state(gameWorld).cancelledQuick == gameWorld.quickUse1[i]) && gameWorld.quickUse1[i].QUICK_SKILL_ID == gameWorld.castRoundSkill && gameWorld.castPacketPhase == 3) {
                    gameWorld.v8CompleteCastCooldown((byte) i);
                }
                gameWorld.clearSkillLead();
                gameWorld.autoCombatController.castLifecycle = null;
            }
        }
    }

    private static void restoreDuration(GameWorld gameWorld) {
        State state = state(gameWorld);
        if (state.quick != null && state.quick.QUICK_SKILL_LEADCD == state.effectiveDuration) {
            state.quick.QUICK_SKILL_LEADCD = state.baseDuration;
        }
    }

    private static void finishOwnedVisual(GameWorld gameWorld) {
        if (gameWorld.castRoundPending > 0 && identity(gameWorld) && gameWorld.user.castDisplayRound == gameWorld.castRoundPending && gameWorld.user.actionType == 4 && gameWorld.user.controlType != 1 && gameWorld.user.controlType != 5 && gameWorld.user.setActType((byte) 0)) {
            gameWorld.user.setAction((byte) 0, gameWorld.user.dir);
        }
    }

    static boolean identity(GameWorld gameWorld) {
        if (gameWorld.scene == gameWorld.castRoundScene && gameWorld.sceneId == gameWorld.castRoundSceneId && gameWorld.network == gameWorld.castRoundNetwork && gameWorld.network != null && gameWorld.network.ownedOutput == gameWorld.castRoundOutput && gameWorld.user == gameWorld.castRoundUser && gameWorld.user != null && gameWorld.user.attr_baseHP > 0) {
            return true;
        }
        return false;
    }

    static void invalidate(GameWorld gameWorld, boolean z) {
        long j = gameWorld.castRoundPending;
        finishOwnedVisual(gameWorld);
        restoreDuration(gameWorld);
        gameWorld.castRoundPending = 0L;
        if (j != 0) {
            if (gameWorld.user == gameWorld.castRoundUser) {
                gameWorld.user.castDisplayActive = false;
            }
            if (z && identity(gameWorld)) {
                IoBuffer ioBuffer = new IoBuffer();
                ioBuffer.clearSend();
                ioBuffer.putByte((byte) 0);
                ioBuffer.putInt(0);
                ioBuffer.putByte((byte) 0);
                append(ioBuffer, j, 4);
                gameWorld.network.SendData(MessageCommands.COLLECTION_MESSAGE, ioBuffer.toBuffer());
            }
        }
    }

    public static void localClear(GameWorld gameWorld) {
        if (gameWorld.castRoundLocalFinish && gameWorld.castRoundPending > 0) {
            State state = state(gameWorld);
            if (state.accepted) {
                state.lastPhase = Math.max(state.lastPhase, 2);
                return;
            }
            return;
        }
        if (!gameWorld.castRoundLocalFinish && gameWorld.castRoundPending > 0) {
            if (gameWorld.castPacketActor != gameWorld.user || !terminal(gameWorld) || gameWorld.castPacketRound != gameWorld.castRoundPending) {
                requestCancel(gameWorld);
            }
        }
    }

    private static void requestCancel(GameWorld gameWorld) {
        if (!identity(gameWorld)) {
            invalidate(gameWorld, false);
            return;
        }
        State state = state(gameWorld);
        if (state.cancelSent) {
            return;
        }
        state.cancelSent = true;
        state.cancelAt = System.currentTimeMillis();
        int i = gameWorld.castRoundSlot;
        if (i >= 0 && i < gameWorld.quickUse1.length && (gameWorld.quickUse1[i] instanceof RoleQuickUse) && gameWorld.quickUse1[i].QUICK_SKILL_ID == gameWorld.castRoundSkill && ((RoleQuickUse) gameWorld.quickUse1[i]).QUICK_SKILL_ACTIVE == 1) {
            state.cancelledQuick = (RoleQuickUse) gameWorld.quickUse1[i];
        }
        finishOwnedVisual(gameWorld);
        gameWorld.clearSkillLead();
        IoBuffer ioBuffer = new IoBuffer();
        ioBuffer.clearSend();
        ioBuffer.putByte((byte) 0);
        ioBuffer.putInt(0);
        ioBuffer.putByte((byte) 0);
        append(ioBuffer, gameWorld.castRoundPending, 4);
        if (!gameWorld.network.SendData(MessageCommands.COLLECTION_MESSAGE, ioBuffer.toBuffer())) {
            recoverConnection(gameWorld);
        }
    }

    private static void recoverConnection(GameWorld gameWorld) {
        State state = state(gameWorld);
        if (!state.closed && identity(gameWorld)) {
            state.closed = true;
            gameWorld.network.stop();
        }
    }

    public static void open(GameWorld gameWorld, int i) {
        long j;
        IoBuffer ioBuffer = gameWorld.readBuffer;
        int index = ioBuffer.getIndex();
        int messageEnd = ioBuffer.messageEnd();
        gameWorld.castPacketRound = 0L;
        boolean z = false;
        gameWorld.castPacketPhase = 0;
        gameWorld.castPacketEnd = messageEnd;
        gameWorld.castPacketActor = null;
        gameWorld.castPacketAllowed = true;
        State state = state(gameWorld);
        state.packetBytes = 0;
        state.duration = 0;
        state.remaining = 0;
        int i2 = messageEnd - index;
        if (i2 < 21) {
            j = 0;
        } else {
            ioBuffer.skipByte((messageEnd - 21) - index);
            if (ioBuffer.getInt() != MAGIC_V2) {
                j = 0;
            } else {
                long j2 = ioBuffer.getLong();
                int i3 = ioBuffer.getByte() & 255;
                int i4 = ioBuffer.getInt();
                j = 0;
                int i5 = ioBuffer.getInt();
                if (j2 <= 0 || i3 < 1 || i3 > 5 || i4 < 0 || i5 < 0 || i5 > i4) {
                    throw new IllegalStateException("invalid cast timing extension");
                }
                gameWorld.castPacketRound = j2;
                gameWorld.castPacketPhase = i3;
                state.packetBytes = 21;
                state.duration = i4;
                state.remaining = i5;
            }
            ioBuffer.skipByte(index - ioBuffer.getIndex());
        }
        if (state.packetBytes == 0 && i2 >= 13) {
            ioBuffer.skipByte((messageEnd - 13) - index);
            if (ioBuffer.getInt() == MAGIC) {
                long j3 = ioBuffer.getLong();
                int i6 = ioBuffer.getByte() & 255;
                if (j3 > j && i6 >= 1 && i6 <= 4) {
                    gameWorld.castPacketRound = j3;
                    gameWorld.castPacketPhase = i6;
                    state.packetBytes = 13;
                }
            }
            ioBuffer.skipByte(index - ioBuffer.getIndex());
        }
        if (i == 322) {
            gameWorld.castPacketActor = gameWorld.user;
        } else {
            if (i == 137) {
                ioBuffer.getByte();
            }
            int i7 = ioBuffer.getInt();
            byte b = ioBuffer.getByte();
            if (b == 3 && gameWorld.scene != null) {
                GBaseSprite spriteFromHash = gameWorld.scene.getSpriteFromHash(i7, b);
                if (spriteFromHash instanceof GUser) {
                    gameWorld.castPacketActor = (GUser) spriteFromHash;
                }
                if (gameWorld.user != null && gameWorld.user.intId == i7) {
                    gameWorld.castPacketActor = gameWorld.user;
                }
            }
            ioBuffer.skipByte(index - ioBuffer.getIndex());
        }
        GUser gUser = gameWorld.castPacketActor;
        long j4 = gameWorld.castPacketRound;
        if (gUser != null) {
            if (gUser == gameWorld.user) {
                if (j4 > j) {
                    z = true;
                    gameWorld.castPacketAllowed = z;
                } else {
                    z = true;
                    gameWorld.castPacketAllowed = z;
                }
            } else if (j4 <= j) {
                gameWorld.castPacketAllowed = !gUser.castDisplayActive;
            } else {
                if (j4 > gUser.castDisplayRound || (j4 == gUser.castDisplayRound && gUser.castDisplayActive)) {
                    z = true;
                }
                gameWorld.castPacketAllowed = z;
                if (gameWorld.castPacketAllowed) {
                    gUser.castDisplayRound = j4;
                    gUser.castDisplayActive = true;
                }
            }
        }
        acceptTiming(gameWorld);
    }

    private static void acceptTiming(GameWorld gameWorld) {
        int i;
        if (!gameWorld.castPacketAllowed || gameWorld.castPacketActor != gameWorld.user || gameWorld.castPacketRound != gameWorld.castRoundPending) {
            return;
        }
        State state = state(gameWorld);
        if (gameWorld.castPacketPhase == 1 && (state.cancelSent || state.lastPhase >= 2)) {
            gameWorld.castPacketAllowed = false;
            return;
        }
        state.lastPhase = Math.max(state.lastPhase, gameWorld.castPacketPhase);
        if (gameWorld.castPacketPhase != 1 || state.packetBytes != 21 || state.cancelSent || (i = gameWorld.castRoundSlot) < 0 || i >= gameWorld.quickUse1.length || !(gameWorld.quickUse1[i] instanceof RoleQuickUse)) {
            return;
        }
        RoleQuickUse roleQuickUse = (RoleQuickUse) gameWorld.quickUse1[i];
        if (roleQuickUse.QUICK_SKILL_ID != gameWorld.castRoundSkill) {
            return;
        }
        if (!state.accepted) {
            state.quick = roleQuickUse;
            state.baseDuration = roleQuickUse.QUICK_SKILL_LEADCD;
        }
        if (!state.accepted || state.quick == roleQuickUse) {
            int i2 = state.duration - state.remaining;
            if (state.accepted) {
                i2 = Math.max(roleQuickUse.QUICK_SKILL_LEADTIME, i2);
            }
            roleQuickUse.QUICK_SKILL_LEADTIME = i2;
            roleQuickUse.QUICK_SKILL_LEADCD = state.duration;
            state.effectiveDuration = state.duration;
            roleQuickUse.QUICK_SKILL_ACTIVE = (byte) 1;
            gameWorld.quickLeadIndex = (byte) i;
            if (!state.accepted) {
                gameWorld.castRoundDeadline = System.currentTimeMillis() + Math.max(15000L, state.remaining + Defaults.chatLimitTime);
            }
            state.accepted = true;
        }
    }

    public static void removeLead(GameWorld gameWorld, GUser gUser) {
        if (terminal(gameWorld)) {
            gUser.removeLeadSE();
        }
    }

    public static void sent(GameWorld gameWorld, boolean z) {
        if (!z) {
            recoverConnection(gameWorld);
        }
    }

    public static boolean terminal(GameWorld gameWorld) {
        if (!gameWorld.castPacketAllowed || (gameWorld.castPacketRound != 0 && gameWorld.castPacketPhase != 3 && gameWorld.castPacketPhase != 4)) {
            return false;
        }
        return true;
    }

    public static boolean waiting(GameWorld gameWorld) {
        boolean z = false;
        if (gameWorld.castRoundPending == 0) {
            return false;
        }
        if (!identity(gameWorld)) {
            invalidate(gameWorld, false);
            return false;
        }
        State state = state(gameWorld);
        long currentTimeMillis = System.currentTimeMillis();
        GBaseSprite gBaseSprite = state.target;
        if (gameWorld.castRoundBound && gBaseSprite != null && (gameWorld.scene.getSpriteFromHash(gBaseSprite.intId, gBaseSprite.type) != gBaseSprite || ((gBaseSprite instanceof GSprite) && ((GSprite) gBaseSprite).attr_baseHP <= 0))) {
            z = true;
        }
        if (z || currentTimeMillis >= gameWorld.castRoundDeadline) {
            requestCancel(gameWorld);
        }
        if (state.cancelSent && currentTimeMillis - state.cancelAt >= 5000) {
            recoverConnection(gameWorld);
        }
        return true;
    }
}
