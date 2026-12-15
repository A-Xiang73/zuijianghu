package com.t4game;

import com.alipay.security.mobile.module.deviceinfo.constant.C0249a;
import com.t4game.mmorpg.dreamgame.MessageCommands;
import java.nio.ByteBuffer;
import java.util.LinkedHashMap;

/* loaded from: classes.dex */
public final class WenceClient {
    public static final int ACTIVITY = 110016;
    public static final int MAGIC = 1464028721;
    public static final int TAIL = 66;
    private static long answerEnd;
    private static boolean capabilitySent;
    private static State incoming;
    private static int incomingOpcode;
    private static long lastSend;
    private static long offerAt;
    private static long open;
    private static byte[] pendingAnswer;
    private static long prepareEnd;
    private static int question;
    private static long revision;
    private static long offset = Long.MIN_VALUE;
    private static final LinkedHashMap<Long, Long> acknowledged = new LinkedHashMap<>();

    private static final class State {
        boolean answered;
        int autoLeft;
        int doubleLeft;
        long end;
        long open;
        long prepare;
        int question;
        int rank;
        int result;
        long revision;
        long reward;
        int score;
        long server;

        private State() {
        }
    }

    private WenceClient() {
    }

    public static void reset() {
        lastSend = 0L;
        offerAt = 0L;
        answerEnd = 0L;
        prepareEnd = 0L;
        revision = 0L;
        open = 0L;
        question = 0;
        offset = Long.MIN_VALUE;
        pendingAnswer = null;
        incoming = null;
        acknowledged.clear();
        capabilitySent = false;
    }

    private static long now() {
        long j = offset;
        long currentTimeMillis = System.currentTimeMillis();
        return j != Long.MIN_VALUE ? currentTimeMillis + offset : currentTimeMillis;
    }

    private static State read(IoBuffer ioBuffer) {
        int index = ioBuffer.getIndex();
        int messageEnd = ioBuffer.messageEnd() - index;
        if (messageEnd < 66) {
            return null;
        }
        ioBuffer.skipByte(messageEnd - 66);
        if (ioBuffer.getInt() != 1464028721) {
            ioBuffer.skipByte(index - ioBuffer.getIndex());
            return null;
        }
        if (ioBuffer.getByte() != 1) {
            throw new IllegalStateException("Unsupported Wence version");
        }
        State state = new State();
        state.open = ioBuffer.getLong();
        state.revision = ioBuffer.getLong();
        state.question = ioBuffer.getInt();
        state.result = ioBuffer.getByte() & 255;
        state.score = ioBuffer.getInt();
        state.rank = ioBuffer.getByte() & 255;
        state.autoLeft = ioBuffer.getByte() & 255;
        state.doubleLeft = ioBuffer.getByte() & 255;
        state.answered = ioBuffer.getBoolean();
        state.server = ioBuffer.getLong();
        state.prepare = ioBuffer.getLong();
        state.end = ioBuffer.getLong();
        state.reward = ioBuffer.getLong();
        if (state.open < 0 || state.revision < 0 || state.question < 0 || state.result > 3 || state.score < 0 || state.score > 6600 || state.rank > 101 || state.autoLeft > 2 || state.doubleLeft > 3 || state.server <= 0 || state.prepare < 0 || state.end < state.prepare || state.reward < 0) {
            throw new IllegalStateException("Invalid Wence state");
        }
        ioBuffer.skipByte(index - ioBuffer.getIndex());
        return state;
    }

    private static void consume(IoBuffer ioBuffer) {
        ioBuffer.skipByte(ioBuffer.messageEnd() - ioBuffer.getIndex());
    }

    private static void clock(State state) {
        long currentTimeMillis = state.server - System.currentTimeMillis();
        if (offset != Long.MIN_VALUE) {
            currentTimeMillis = Math.max(offset, currentTimeMillis);
        } else if (Math.abs(currentTimeMillis) < C0249a.f564b) {
            currentTimeMillis = Math.max(0L, currentTimeMillis);
        }
        offset = currentTimeMillis;
    }

    public static boolean before418(GameWorld gameWorld) {
        return begin(gameWorld, MessageCommands.QUESTION_ACTIVITY_START);
    }

    public static boolean before419(GameWorld gameWorld) {
        return begin(gameWorld, MessageCommands.QUESTION_ACTIVITY_ANSWER);
    }

    public static boolean before420(GameWorld gameWorld) {
        return begin(gameWorld, MessageCommands.QUESTION_ACTIVITY_EXTRACT);
    }

    public static boolean before421(GameWorld gameWorld) {
        return begin(gameWorld, MessageCommands.QUESTION_ACTIVITY_RANK_VIEW);
    }

    public static boolean before427(GameWorld gameWorld) {
        return begin(gameWorld, MessageCommands.QUESTION_ACTIVITY_END);
    }

    public static boolean before428(GameWorld gameWorld) {
        return begin(gameWorld, MessageCommands.ACTIVITY_CONFIRM_MESSAGE);
    }

    public static boolean before464(GameWorld gameWorld) {
        return begin(gameWorld, MessageCommands.ACTIVITY_JOIN_MESSAGE);
    }

    private static boolean begin(GameWorld gameWorld, int i) {
        incoming = read(gameWorld.readBuffer);
        incomingOpcode = i;
        if (incoming == null && i == 428) {
            int index = gameWorld.readBuffer.getIndex();
            if (gameWorld.readBuffer.getInt() == 110016) {
                gameWorld.QuestionName = gameWorld.readBuffer.getString();
                gameWorld.readBuffer.getInt();
                gameWorld.readBuffer.getInt();
                offerAt = System.currentTimeMillis();
                gameWorld.activityId = ACTIVITY;
                gameWorld.setLoadingState(GameWorld.LOADINGBACK);
                gameWorld.alertManager.addNomalAlert("参加文策天下或返回今日原场？免费，报名不退回每日资格。", MessageCommands.ACTIVITY_CONFIRM_MESSAGE);
                return true;
            }
            gameWorld.readBuffer.skipByte(index - gameWorld.readBuffer.getIndex());
        }
        if (incoming == null) {
            return false;
        }
        State state = incoming;
        clock(state);
        if (i == 427) {
            String string = gameWorld.readBuffer.getString();
            consume(gameWorld.readBuffer);
            incoming = null;
            Long l = acknowledged.get(Long.valueOf(state.open));
            if (l == null || l.longValue() < state.revision) {
                gameWorld.alertManager.addMsg(string);
                acknowledged.put(Long.valueOf(state.open), Long.valueOf(state.revision));
                if (acknowledged.size() > 32) {
                    acknowledged.remove(acknowledged.keySet().iterator().next());
                }
            }
            send(gameWorld, MessageCommands.QUESTION_ACTIVITY_PAUSE, ByteBuffer.allocate(5).putInt(ACTIVITY).put((byte) 1).array(), state.open, state.revision, 1);
            if (state.open == open && gameWorld.activityId == 110016) {
                gameWorld.options = null;
                gameWorld.isAnswered = true;
                pendingAnswer = null;
                if (gameWorld.gameScreenState == 30 && gameWorld.screen.dialogId == 130) {
                    gameWorld.screen.setState((short) 10, true);
                    gameWorld.screen.f1563ui = null;
                    gameWorld.screen.ui2 = null;
                }
            }
            return true;
        }
        if (i == 428) {
            if (gameWorld.readBuffer.getInt() != 110016) {
                throw new IllegalStateException("Wence invitation identity");
            }
            gameWorld.QuestionName = gameWorld.readBuffer.getString();
            gameWorld.readBuffer.getInt();
            gameWorld.readBuffer.getInt();
            consume(gameWorld.readBuffer);
            incoming = null;
            offerAt = System.currentTimeMillis();
            gameWorld.activityId = ACTIVITY;
            gameWorld.setLoadingState(GameWorld.LOADINGBACK);
            gameWorld.alertManager.addNomalAlert("参加文策天下或返回今日原场？免费，报名不退回每日资格。", MessageCommands.ACTIVITY_CONFIRM_MESSAGE);
            return true;
        }
        if (state.open < open || ((state.open == open && state.revision < revision) || ((i == 419 || i == 420) && state.question < question && state.open == open))) {
            consume(gameWorld.readBuffer);
            incoming = null;
            return true;
        }
        if ((i == 418 || i == 420) && state.end > 0 && now() >= state.end) {
            consume(gameWorld.readBuffer);
            incoming = null;
            return true;
        }
        if (i != 464) {
            return false;
        }
        gameWorld.readBuffer.getByte();
        gameWorld.readBuffer.getShort();
        String string2 = gameWorld.readBuffer.getString();
        gameWorld.setLoadingState(GameWorld.LOADINGBACK);
        gameWorld.alertManager.addMsg(string2);
        finish(gameWorld);
        return true;
    }

    public static void finish(GameWorld gameWorld) {
        String str;
        State state = incoming;
        if (state == null) {
            return;
        }
        if (gameWorld.readBuffer.messageEnd() - gameWorld.readBuffer.getIndex() != 66) {
            throw new IllegalStateException("Wence payload boundary");
        }
        gameWorld.readBuffer.skipByte(66);
        incoming = null;
        if (state.open != open) {
            pendingAnswer = null;
            question = 0;
            answerEnd = 0L;
            prepareEnd = 0L;
        }
        open = state.open;
        revision = state.revision;
        gameWorld.autoAnswerNum = (byte) state.autoLeft;
        gameWorld.doubleScore = (byte) state.doubleLeft;
        gameWorld.tempScore = state.score;
        gameWorld.ranking = state.rank > 100 ? "100＋" : state.rank == 0 ? "—" : String.valueOf(state.rank);
        str = "回答错误";
        if (incomingOpcode == 420) {
            if (gameWorld.questionId != state.question) {
                throw new IllegalStateException("Wence question prefix mismatch");
            }
            if (state.question != question) {
                pendingAnswer = null;
            }
            question = state.question;
            prepareEnd = state.prepare;
            answerEnd = state.end;
            gameWorld.isAnswered = state.answered;
            if (state.answered) {
                pendingAnswer = null;
                gameWorld.screen.reslut = state.result == 1 ? "回答正确" : "回答错误";
            }
        } else if (incomingOpcode == 419 && state.question == question) {
            gameWorld.isAnswered = state.answered;
            if (state.answered) {
                pendingAnswer = null;
                GameScreen gameScreen = gameWorld.screen;
                if (state.result == 1) {
                    str = "回答正确";
                } else if (state.result != 0) {
                    str = "本题已完成";
                }
                gameScreen.reslut = str;
            }
        }
        update(gameWorld);
    }

    public static void transportAccepted(GameWorld gameWorld) {
        if (gameWorld.activityId != 110016) {
            gameWorld.isAnswered = true;
        }
    }

    private static boolean send(GameWorld gameWorld, int i, byte[] bArr, long j, long j2, int i2) {
        return gameWorld.network.SendData(i, ByteBuffer.allocate(bArr.length + 22).put(bArr).putInt(MAGIC).put((byte) 1).putLong(j).putLong(j2).put((byte) i2).array());
    }

    public static void capabilities(GameWorld gameWorld) {
        if (capabilitySent) {
            return;
        }
        capabilitySent = send(gameWorld, MessageCommands.ACTIVITY_CALENDAR_INFO_MESSAGE, ByteBuffer.allocate(4).putInt(ACTIVITY).array(), 0L, 0L, 0);
    }

    public static boolean join(GameWorld gameWorld) {
        if (offerAt <= 0 || System.currentTimeMillis() - offerAt <= 120000) {
            return send(gameWorld, MessageCommands.ACTIVITY_JOIN_MESSAGE, ByteBuffer.allocate(4).putInt(ACTIVITY).array(), 0L, 0L, 0);
        }
        gameWorld.alertManager.addMsg("确认已过期，请重新打开活动详情");
        return false;
    }

    public static boolean answer(GameWorld gameWorld, byte b, byte b2, byte b3) {
        update(gameWorld);
        if (open == 0 || gameWorld.isAnswered || now() < prepareEnd || now() >= answerEnd) {
            return false;
        }
        if (pendingAnswer == null) {
            if (b < 0 || b > 2 || ((b == 1 && gameWorld.autoAnswerNum <= 0) || (b == 2 && gameWorld.doubleScore <= 0))) {
                return false;
            }
            ByteBuffer put = ByteBuffer.allocate(33).putInt(ACTIVITY).put(b).putInt(question).put((byte) 0);
            if (b == 1) {
                b2 = 0;
            }
            pendingAnswer = put.put(b2).putInt(MAGIC).put((byte) 1).putLong(open).putLong(revision).put((byte) 0).array();
        }
        long currentTimeMillis = System.currentTimeMillis();
        if (currentTimeMillis - lastSend < 1000) {
            return true;
        }
        lastSend = currentTimeMillis;
        boolean SendData = gameWorld.network.SendData(MessageCommands.QUESTION_ACTIVITY_ANSWER, pendingAnswer);
        if (SendData) {
            gameWorld.screen.reslut = "正在提交答案";
        }
        return SendData;
    }

    public static boolean pause(GameWorld gameWorld, boolean z) {
        return send(gameWorld, MessageCommands.QUESTION_ACTIVITY_PAUSE, ByteBuffer.allocate(5).putInt(ACTIVITY).put(z ? (byte) 1 : (byte) 0).array(), open, revision, 0);
    }

    public static boolean rank(GameWorld gameWorld, byte b) {
        return send(gameWorld, MessageCommands.QUESTION_ACTIVITY_RANK_VIEW, ByteBuffer.allocate(5).put(b).putInt(ACTIVITY).array(), open, revision, 0);
    }

    public static boolean update(GameWorld gameWorld) {
        if (gameWorld.activityId != 110016) {
            return false;
        }
        long now = now();
        gameWorld.prepareTime = (byte) Math.max(0L, Math.min(5L, ((prepareEnd - now) + 999) / 1000));
        gameWorld.limitTime = (byte) Math.max(0L, Math.min(20L, ((answerEnd - Math.max(prepareEnd, now)) + 999) / 1000));
        if (answerEnd > 0 && now >= answerEnd) {
            pendingAnswer = null;
            gameWorld.isAnswered = true;
        }
        return true;
    }
}
