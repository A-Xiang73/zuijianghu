package javax.microedition.rms;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import javax.microedition.midlet.MIDlet;

/* loaded from: classes.dex */
public class RecordStoreSqlLite {
    private static final String COLUMNNAME_RECORDSTORE_NAME = "name";
    private static final String COLUMNNAME_RECORDSTORE_NEXTID = "nextId";
    private static final String COLUMNNAME_RECORDSTORE_NUMBER_OF_RECORDS = "number_of_records";
    private static final String COLUMNNAME_RECORDSTORE_RECORDSTORE_PK = "recordstore_pk";
    private static final String COLUMNNAME_RECORDSTORE_SIZE = "current_size";
    private static final String COLUMNNAME_RECORDSTORE_VERSION = "version";
    private static final String COLUMNNAME_RECORD_DATA = "bytes";
    private static final String COLUMNNAME_RECORD_RECORDNUMBER = "record_number";
    private static final String COLUMNNAME_RECORD_RECORDSTORE_FK = "recordstore_fk";
    private static final String COLUMNNAME_RECORD_RECORD_PK = "record_pk";
    private static final String TABLENAME_RECORD = "record";
    private static final String TABLENAME_RECORDSTORE = "recordstore";
    private static SQLiteDatabase database;
    private static RecordStoreSqlLite instance;

    private final class RecordStoreSqliteOpenHelper extends SQLiteOpenHelper {
        RecordStoreSqliteOpenHelper(Context context, String str, SQLiteDatabase.CursorFactory cursorFactory, int i) {
            super(context, str, cursorFactory, i);
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onCreate(SQLiteDatabase sQLiteDatabase) {
            sQLiteDatabase.beginTransaction();
            sQLiteDatabase.execSQL("CREATE TABLE recordstore (recordstore_pk INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,name VARCHAR(30) NOT NULL,current_size INT DEFAULT 0,nextId INT DEFAULT 1,auth_mode INT DEFAULT 0,writeable TINYINT(1) DEFAULT 0,version INT DEFAULT 0,number_of_records INT DEFAULT 0,timestamp INT DEFAULT 0);");
            sQLiteDatabase.execSQL("CREATE TABLE record (record_pk INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,recordstore_fk INT NOT NULL,bytes BLOB,record_number INT NOT NULL);");
            sQLiteDatabase.setTransactionSuccessful();
            sQLiteDatabase.endTransaction();
        }

        @Override // android.database.sqlite.SQLiteOpenHelper
        public void onUpgrade(SQLiteDatabase sQLiteDatabase, int i, int i2) {
        }
    }

    private RecordStoreSqlLite() {
        init();
    }

    private synchronized RecordStore extractRecordStore(Cursor cursor) {
        RecordStore recordStore;
        cursor.moveToFirst();
        int i = cursor.getInt(cursor.getColumnIndex(COLUMNNAME_RECORDSTORE_RECORDSTORE_PK));
        int i2 = cursor.getInt(cursor.getColumnIndex(COLUMNNAME_RECORDSTORE_VERSION));
        int i3 = cursor.getInt(cursor.getColumnIndex(COLUMNNAME_RECORDSTORE_NEXTID));
        String string = cursor.getString(cursor.getColumnIndex("name"));
        int i4 = cursor.getInt(cursor.getColumnIndex(COLUMNNAME_RECORDSTORE_NUMBER_OF_RECORDS));
        int i5 = cursor.getInt(cursor.getColumnIndex(COLUMNNAME_RECORDSTORE_SIZE));
        recordStore = new RecordStore(string, i);
        recordStore.setVersion(i2);
        recordStore.setNextId(i3);
        recordStore.setNumberOfRecords(i4);
        recordStore.setSize(i5);
        return recordStore;
    }

    public static RecordStoreSqlLite getInstance() {
        if (instance == null) {
            instance = new RecordStoreSqlLite();
        }
        return instance;
    }

    private void init() {
        database = new RecordStoreSqliteOpenHelper(MIDlet.DEFAULT_MIDLET.getActivity(), "recordstoredb", null, 3).getWritableDatabase();
    }

    public synchronized int addRecord(long j, byte[] bArr) throws RecordStoreException {
        int i;
        Cursor query = database.query(TABLENAME_RECORDSTORE, null, "recordstore_pk = ?", new String[]{j + ""}, null, null, null);
        try {
            query.moveToFirst();
            int i2 = query.getInt(query.getColumnIndex(COLUMNNAME_RECORDSTORE_VERSION));
            i = query.getInt(query.getColumnIndex(COLUMNNAME_RECORDSTORE_NEXTID));
            int i3 = query.getInt(query.getColumnIndex(COLUMNNAME_RECORDSTORE_NUMBER_OF_RECORDS));
            int i4 = query.getInt(query.getColumnIndex(COLUMNNAME_RECORDSTORE_SIZE));
            query.close();
            ContentValues contentValues = new ContentValues();
            contentValues.put(COLUMNNAME_RECORD_DATA, bArr);
            contentValues.put(COLUMNNAME_RECORD_RECORDNUMBER, new Integer(i));
            contentValues.put(COLUMNNAME_RECORD_RECORDSTORE_FK, new Long(j));
            try {
                database.beginTransaction();
                database.insertOrThrow(TABLENAME_RECORD, null, contentValues);
                database.setTransactionSuccessful();
                database.endTransaction();
                contentValues.clear();
                int length = i4 + bArr.length;
                contentValues.put(COLUMNNAME_RECORDSTORE_VERSION, new Integer(i2 + 1));
                contentValues.put(COLUMNNAME_RECORDSTORE_NEXTID, new Integer(i + 1));
                contentValues.put(COLUMNNAME_RECORDSTORE_NUMBER_OF_RECORDS, new Integer(i3 + 1));
                contentValues.put(COLUMNNAME_RECORDSTORE_SIZE, new Integer(length));
                try {
                    database.beginTransaction();
                    database.update(TABLENAME_RECORDSTORE, contentValues, "recordstore_pk= ?", new String[]{Long.toString(j)});
                    database.setTransactionSuccessful();
                    database.endTransaction();
                } catch (Exception e) {
                    throw new RecordStoreException(e.toString());
                }
            } catch (SQLException e2) {
                throw new RecordStoreException(e2.toString());
            }
        } catch (Throwable th) {
            query.close();
            throw th;
        }
        return i;
    }

    public synchronized RecordStore createRecordStore(String str) throws RecordStoreException {
        long insertOrThrow;
        if (str == null) {
            throw new IllegalArgumentException("The parameter 'recordStoreName' must not be null.");
        }
        ContentValues contentValues = new ContentValues();
        contentValues.put("name", str);
        try {
            database.beginTransaction();
            insertOrThrow = database.insertOrThrow(TABLENAME_RECORDSTORE, null, contentValues);
            database.setTransactionSuccessful();
            database.endTransaction();
            if (insertOrThrow == -1) {
                throw new RecordStoreException("Could not insert record store row with name '" + str + "'. Reason: The method 'SQLiteDatabase.insertOrThrow' returned '-1' instead of throwing an exception.");
            }
        } catch (SQLException e) {
            throw new RecordStoreException("Could not insert record store row with name '" + str + "'. Reason: " + e);
        }
        return new RecordStore(str, insertOrThrow);
    }

    public synchronized void deleteRecordStore(String str) throws RecordStoreNotFoundException {
        RecordStore recordStore = getRecordStore(str);
        if (recordStore == null) {
            throw new RecordStoreNotFoundException("Could not delete row in table 'recordstore' with value '" + str + "'");
        }
        database.beginTransaction();
        database.delete(TABLENAME_RECORDSTORE, "name = ?", new String[]{str});
        database.delete(TABLENAME_RECORD, "recordstore_fk = ?", new String[]{Long.toString(recordStore.recordStorePk)});
        database.setTransactionSuccessful();
        database.endTransaction();
    }

    public synchronized void destroy() {
        database.close();
    }

    public synchronized byte[] getRecord(long j, int i) {
        byte[] bArr;
        Cursor query = database.query(TABLENAME_RECORD, new String[]{COLUMNNAME_RECORD_DATA}, "record_number=? AND recordstore_fk=?", new String[]{Long.toString(i), Long.toString(j)}, null, null, null);
        try {
            if (query.getCount() == 0) {
                bArr = null;
            } else {
                query.moveToFirst();
                byte[] blob = query.getBlob(0);
                query.close();
                bArr = blob;
            }
        } finally {
            query.close();
        }
        return bArr;
    }

    public synchronized int[] getRecordIdsForRecordStore(long j) {
        int[] iArr;
        Cursor query = database.query(TABLENAME_RECORD, new String[]{COLUMNNAME_RECORD_RECORDNUMBER}, "recordstore_fk=?", new String[]{Long.toString(j)}, null, null, "record_number ASC");
        try {
            int count = query.getCount();
            if (count == 0) {
                iArr = new int[0];
            } else {
                query.moveToFirst();
                int[] iArr2 = new int[count];
                for (int i = 0; i < count; i++) {
                    iArr2[i] = query.getInt(0);
                    query.moveToNext();
                }
                query.close();
                iArr = iArr2;
            }
        } finally {
            query.close();
        }
        return iArr;
    }

    public synchronized RecordStore getRecordStore(long j) {
        RecordStore recordStore;
        if (j < 0) {
            throw new IllegalArgumentException("The parameter 'recordStoreName' must not have a negative value.");
        }
        Cursor query = database.query(TABLENAME_RECORDSTORE, null, "recordstore_pk = ?", new String[]{j + ""}, null, null, null);
        try {
            if (query.getCount() == 0) {
                recordStore = null;
            } else {
                RecordStore extractRecordStore = extractRecordStore(query);
                query.close();
                recordStore = extractRecordStore;
            }
        } finally {
            query.close();
        }
        return recordStore;
    }

    public synchronized RecordStore getRecordStore(String str) {
        RecordStore recordStore;
        if (str == null) {
            throw new IllegalArgumentException("The parameter 'recordStoreName' must not be null.");
        }
        Cursor query = database.query(TABLENAME_RECORDSTORE, null, "name = ?", new String[]{str}, null, null, null);
        try {
            if (query.getCount() == 0) {
                recordStore = null;
            } else {
                RecordStore extractRecordStore = extractRecordStore(query);
                query.close();
                recordStore = extractRecordStore;
            }
        } finally {
            query.close();
        }
        return recordStore;
    }

    public synchronized String[] listRecordStores() {
        String[] strArr;
        Cursor query = database.query(TABLENAME_RECORDSTORE, new String[]{"name"}, null, null, null, null, null);
        try {
            int count = query.getCount();
            strArr = new String[count];
            for (int i = 0; i < count; i++) {
                query.move(1);
                strArr[i] = query.getString(0);
            }
        } finally {
            query.close();
        }
        return strArr;
    }

    public synchronized void removeRecord(long j, int i) throws RecordStoreException {
        RecordStore recordStore = getRecordStore(j);
        byte[] record = getRecord(j, i);
        ContentValues contentValues = new ContentValues();
        int size = recordStore.getSize() - record.length;
        int version = recordStore.getVersion() + 1;
        contentValues.put(COLUMNNAME_RECORDSTORE_SIZE, new Integer(size));
        contentValues.put(COLUMNNAME_RECORDSTORE_VERSION, new Integer(version));
        database.update(TABLENAME_RECORDSTORE, contentValues, "recordstore_pk= ?", new String[]{Long.toString(j)});
        database.delete(TABLENAME_RECORD, "record_number=? AND recordstore_fk=?", new String[]{Integer.toString(i), Long.toString(j)});
    }

    public synchronized void setRecord(long j, int i, byte[] bArr) throws RecordStoreException {
        ContentValues contentValues = new ContentValues();
        contentValues.put(COLUMNNAME_RECORD_DATA, bArr);
        try {
            database.beginTransaction();
            database.update(TABLENAME_RECORD, contentValues, "recordstore_fk= ? AND record_number=?", new String[]{Long.toString(j), Integer.toString(i)});
            database.setTransactionSuccessful();
            database.endTransaction();
            RecordStore recordStore = getRecordStore(j);
            byte[] record = getRecord(j, i);
            contentValues.clear();
            int size = (-record.length) + recordStore.getSize() + bArr.length;
            int version = recordStore.getVersion() + 1;
            contentValues.put(COLUMNNAME_RECORDSTORE_SIZE, new Integer(size));
            contentValues.put(COLUMNNAME_RECORDSTORE_VERSION, new Integer(version));
            database.update(TABLENAME_RECORDSTORE, contentValues, "recordstore_pk= ?", new String[]{Long.toString(j)});
        } catch (Exception e) {
            throw new RecordStoreException(e.toString());
        }
    }
}
