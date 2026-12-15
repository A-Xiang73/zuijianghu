package javax.microedition.rms;

import com.t4game.MathFP;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class RecordStore {
    public static final int AUTHMODE_ANY = 1;
    public static final int AUTHMODE_PRIVATE = 0;
    private static HashMap<String, RecordStore> openedRecordStores = new HashMap<>();
    private static RecordStoreSqlLite sqlLite;
    private int authMode;
    private long lastModified;
    private String name;
    private int numRecords;
    long recordStorePk;
    private int size;
    private int version;
    private long sizeAvailable = 4194304;
    private int nextRecordID = 1;
    private int openCount = 0;
    private List<RecordListener> listeners = new ArrayList();

    public RecordStore(String str, long j) {
        this.name = str;
        this.recordStorePk = j;
    }

    private static void cacheRecordStore(String str, RecordStore recordStore) {
        openedRecordStores.put(str, recordStore);
        recordStore.openCount++;
    }

    private boolean closeChachedRecordStore() {
        this.openCount--;
        if (this.openCount > 0) {
            return false;
        }
        openedRecordStores.remove(this.name);
        return true;
    }

    public static void deleteRecordStore(String str) throws RecordStoreException, RecordStoreNotFoundException {
        if (getOpenedRecordStoreFromCache(str) != null) {
            throw new RecordStoreException("The record store '" + str + "' is not closed.");
        }
        sqlLite.deleteRecordStore(str);
    }

    private void fireRecordAddedEvent(int i) {
        synchronized (this.listeners) {
            Iterator<RecordListener> it = this.listeners.iterator();
            while (it.hasNext()) {
                it.next().recordAdded(this, i);
            }
        }
    }

    private void fireRecordChangedEvent(int i) {
        synchronized (this.listeners) {
            Iterator<RecordListener> it = this.listeners.iterator();
            while (it.hasNext()) {
                it.next().recordChanged(this, i);
            }
        }
    }

    private void fireRecordDeletedEvent(int i) {
        synchronized (this.listeners) {
            Iterator<RecordListener> it = this.listeners.iterator();
            while (it.hasNext()) {
                it.next().recordDeleted(this, i);
            }
        }
    }

    private static RecordStore getOpenedRecordStoreFromCache(String str) {
        return openedRecordStores.get(str);
    }

    private static void init() {
        if (sqlLite == null) {
            sqlLite = RecordStoreSqlLite.getInstance();
        }
    }

    public static String[] listRecordStores() {
        init();
        String[] listRecordStores = sqlLite.listRecordStores();
        if (listRecordStores.length == 0) {
            return null;
        }
        return listRecordStores;
    }

    public static RecordStore openRecordStore(String str, String str2, String str3) throws RecordStoreException, RecordStoreNotFoundException {
        return openRecordStore(str, true);
    }

    public static RecordStore openRecordStore(String str, boolean z) throws RecordStoreException, RecordStoreFullException, RecordStoreNotFoundException {
        init();
        if (str == null) {
            throw new IllegalArgumentException("Parameter 'recordStoreName' must not be null or empty.");
        }
        if (str.length() < 1 || str.length() > 32) {
            throw new IllegalArgumentException("Parameter 'recordStoreName' must have a length between 1 and 32.");
        }
        RecordStore openRecordStoreFromCache = openRecordStoreFromCache(str);
        if (openRecordStoreFromCache == null) {
            openRecordStoreFromCache = sqlLite.getRecordStore(str);
            if (openRecordStoreFromCache != null) {
                cacheRecordStore(str, openRecordStoreFromCache);
            } else {
                if (!z) {
                    throw new RecordStoreNotFoundException("No record store with name '" + str + "' found.");
                }
                openRecordStoreFromCache = sqlLite.createRecordStore(str);
                if (openRecordStoreFromCache == null) {
                    throw new RecordStoreException("Could not create record store with name '" + str + "'. Reason: The method 'SqlDao.createRecordStore' returned null although it is not allowed to do so.");
                }
                cacheRecordStore(str, openRecordStoreFromCache);
            }
        }
        return openRecordStoreFromCache;
    }

    public static RecordStore openRecordStore(String str, boolean z, int i, boolean z2) throws RecordStoreException, RecordStoreFullException, RecordStoreNotFoundException {
        return openRecordStore(str, z);
    }

    private static RecordStore openRecordStoreFromCache(String str) {
        RecordStore recordStore = openedRecordStores.get(str);
        if (recordStore != null) {
            recordStore.openCount++;
        }
        return recordStore;
    }

    public static void setApplicationName(String str) {
    }

    private void updateRecordStoreInstance(RecordStore recordStore) throws RecordStoreException {
        this.name = recordStore.name;
        this.nextRecordID = recordStore.nextRecordID;
        this.numRecords = recordStore.numRecords;
        this.size = recordStore.size;
        this.version = recordStore.version;
        this.recordStorePk = recordStore.recordStorePk;
        this.authMode = recordStore.authMode;
    }

    public int addRecord(byte[] bArr, int i, int i2) throws RecordStoreNotOpenException, RecordStoreException, RecordStoreFullException {
        if (isClosed()) {
            throw new RecordStoreNotOpenException("The record store is not open because it was closed. This RecordStore object is invalid and will stay so.");
        }
        byte[] bArr2 = bArr == null ? new byte[0] : bArr;
        if (bArr2.length != 0 && i >= bArr2.length) {
            throw new RecordStoreException("The offset '" + i + "' is beyond the size of the data array of '" + bArr2.length + "'");
        }
        if (i2 < 0) {
            throw new RecordStoreException("The number of bytes '" + i2 + "' must not be negative.");
        }
        if (i < 0) {
            throw new RecordStoreException("The offset '" + i + "' must not be negative.");
        }
        if (i + i2 > bArr2.length) {
            throw new RecordStoreException("The Parameter numBytes with value '" + i2 + "' exceeds the number of available bytes if counted from offset '" + i + "'");
        }
        byte[] bArr3 = new byte[i2];
        System.arraycopy(bArr2, i, bArr3, 0, i2);
        int addRecord = sqlLite.addRecord(getPk(), bArr3);
        updateRecordStoreInstance(sqlLite.getRecordStore(getPk()));
        fireRecordAddedEvent(addRecord);
        return addRecord;
    }

    public void addRecordListener(RecordListener recordListener) {
        synchronized (this.listeners) {
            if (!this.listeners.contains(recordListener)) {
                this.listeners.add(recordListener);
            }
        }
    }

    public void closeRecordStore() throws RecordStoreNotOpenException, RecordStoreException {
        if (!isClosed() && closeChachedRecordStore()) {
            synchronized (this.listeners) {
                this.listeners.clear();
            }
        }
    }

    public void deleteRecord(int i) throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException {
        if (isClosed()) {
            throw new RecordStoreNotOpenException();
        }
        if (i < 0) {
            throw new InvalidRecordIDException();
        }
        sqlLite.removeRecord(getPk(), i);
        updateRecordStoreInstance(sqlLite.getRecordStore(getPk()));
        fireRecordDeletedEvent(i);
    }

    public RecordEnumeration enumerateRecords(RecordFilter recordFilter, RecordComparator recordComparator, boolean z) throws RecordStoreNotOpenException {
        return new RecordStoreSqlLiteEnumeration(this, recordFilter, recordComparator, z);
    }

    public long getLastModified() throws RecordStoreNotOpenException {
        return this.lastModified;
    }

    public String getName() throws RecordStoreNotOpenException {
        return this.name;
    }

    public int getNextRecordID() throws RecordStoreNotOpenException, RecordStoreException {
        if (isClosed()) {
            throw new RecordStoreNotOpenException("");
        }
        return this.nextRecordID;
    }

    public int getNumRecords() throws RecordStoreNotOpenException {
        return this.numRecords;
    }

    protected long getPk() {
        return this.recordStorePk;
    }

    public int getRecord(int i, byte[] bArr, int i2) throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException {
        byte[] record = getRecord(i);
        System.arraycopy(record, 0, bArr, i2, record.length);
        return record.length - i2;
    }

    public byte[] getRecord(int i) throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException {
        if (isClosed()) {
            throw new RecordStoreNotOpenException();
        }
        if (i < 0) {
            throw new InvalidRecordIDException();
        }
        return sqlLite.getRecord(getPk(), i);
    }

    public int getRecordSize(int i) throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException {
        byte[] record = getRecord(i);
        if (record == null) {
            return 0;
        }
        return record.length;
    }

    public int getSize() throws RecordStoreNotOpenException {
        return this.size;
    }

    public int getSizeAvailable() throws RecordStoreNotOpenException {
        return this.sizeAvailable > 2147483647L ? MathFP.MAX_VALUE : (int) this.sizeAvailable;
    }

    public int getVersion() throws RecordStoreNotOpenException {
        return this.version;
    }

    protected synchronized boolean isClosed() {
        return this.openCount <= 0;
    }

    public void removeRecordListener(RecordListener recordListener) {
        synchronized (this.listeners) {
            if (!this.listeners.contains(recordListener)) {
                this.listeners.remove(recordListener);
            }
        }
    }

    public void setMode(int i, boolean z) {
    }

    void setNextId(int i) {
        this.nextRecordID = i;
    }

    void setNumberOfRecords(int i) {
        this.numRecords = i;
    }

    public void setRecord(int i, byte[] bArr, int i2, int i3) throws RecordStoreNotOpenException, InvalidRecordIDException, RecordStoreException, RecordStoreFullException {
        if (isClosed()) {
            throw new RecordStoreNotOpenException();
        }
        if (i < 0) {
            throw new InvalidRecordIDException("The parameter 'recordId' must not be negative.");
        }
        byte[] bArr2 = new byte[i3];
        System.arraycopy(bArr == null ? new byte[0] : bArr, i2, bArr2, 0, i3);
        sqlLite.setRecord(getPk(), i, bArr2);
        updateRecordStoreInstance(sqlLite.getRecordStore(getPk()));
        fireRecordChangedEvent(i);
    }

    void setSize(int i) {
        this.size = i;
    }

    void setVersion(int i) {
        this.version = i;
    }
}
