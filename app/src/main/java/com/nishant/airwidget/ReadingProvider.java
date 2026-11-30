package com.nishant.airwidget;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

/**
 * The latest reading this app already has, for another app on the phone to show — Tapo Hub uses it for its
 * air-quality card next to the temperature sensors. Read-only, numbers and the device name only: no account,
 * token or device id ever leaves this app.
 *
 * <p>The row is empty when no purifier is set up, which the reading app treats as "nothing to show yet".
 */
public class ReadingProvider extends ContentProvider {
    static final String AUTHORITY = "com.nishant.airwidget.reading";
    static final Uri CURRENT = Uri.parse("content://" + AUTHORITY + "/current");
    /** temp/hum in %, aqi as this app shows it, pm25 raw, on 0/1, time when the reading was taken. */
    private static final String[] COLUMNS = {"name", "temp", "hum", "aqi", "pm25", "on", "time"};

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String orderBy) {
        MatrixCursor c = new MatrixCursor(COLUMNS);
        Prefs p = new Prefs(getContext());
        if (!p.configured()) return c; // nothing set up: an empty row tells the reader to show nothing
        Double t = num(p.lastTemp()), h = num(p.lastHum()), pm = num(p.lastPm());
        Integer aqi = pm == null ? null : Aqi.fromPm25(pm, p.aqiStd());
        String name = p.devName().isEmpty() ? "Air purifier" : p.devName();
        c.addRow(new Object[]{name, t, h, aqi, pm,
                "1".equals(p.get("lastOn")) ? 1 : 0, p.lastTime()});
        return c;
    }

    private static Double num(String s) {
        try {
            return s == null || s.isEmpty() ? null : Double.valueOf(s);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public String getType(Uri uri) {
        return "vnd.android.cursor.item/vnd.com.nishant.airwidget.reading";
    }

    // read-only: nothing to insert, update or delete
    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("read-only");
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("read-only");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("read-only");
    }
}
