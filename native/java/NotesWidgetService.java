package com.rezwan.mynotepad;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;
import android.widget.RemoteViewsService;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotesWidgetService extends RemoteViewsService {
    @Override
    public RemoteViewsFactory onGetViewFactory(Intent intent) {
        return new Factory(getApplicationContext());
    }

    static class Factory implements RemoteViewsFactory {
        private final Context c;
        private final List<JSONObject> items = new ArrayList<>();
        private final int[] bg = {R.drawable.item_green, R.drawable.item_blue, R.drawable.item_purple};

        Factory(Context c) { this.c = c; }

        private void load() {
            items.clear();
            try {
                String raw = c.getSharedPreferences("mn_widget", 0).getString("notes", "[]");
                JSONArray a = new JSONArray(raw);
                for (int i = 0; i < a.length(); i++) items.add(a.getJSONObject(i));
                // pinned first (oldest pin first), then the rest newest first
                Collections.sort(items, new Comparator<JSONObject>() {
                    @Override public int compare(JSONObject x, JSONObject y) {
                        long px = x.optLong("pin", 0), py = y.optLong("pin", 0);
                        if (px > 0 && py > 0) return Long.compare(px, py);
                        if (px > 0) return -1;
                        if (py > 0) return 1;
                        return Long.compare(y.optLong("t", 0), x.optLong("t", 0));
                    }
                });
            } catch (Exception ignored) { }
        }

        @Override public void onCreate() { load(); }
        @Override public void onDataSetChanged() { load(); }
        @Override public void onDestroy() { items.clear(); }
        @Override public int getCount() { return items.size(); }

        @Override
        public RemoteViews getViewAt(int pos) {
            RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.widget_item);
            if (pos < 0 || pos >= items.size()) return rv;
            JSONObject n = items.get(pos);
            boolean pinned = n.optLong("pin", 0) > 0;
            String body = n.optString("body", "");
            String first = body.split("\n")[0];
            String date = new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(new Date(n.optLong("t", 0)));
            rv.setTextViewText(R.id.wic, n.optString("icon", "📝"));
            rv.setTextViewText(R.id.wt, (pinned ? "📌 " : "") + n.optString("title", ""));
            rv.setTextViewText(R.id.ws, date + (first.isEmpty() ? "" : "  •  " + first));
            rv.setInt(R.id.wrow, "setBackgroundResource", bg[pos % 3]);
            Intent fi = new Intent();
            fi.setData(Uri.parse("mynotepad://note/" + n.optString("id", "")));
            rv.setOnClickFillInIntent(R.id.wrow, fi);
            return rv;
        }

        @Override public RemoteViews getLoadingView() { return null; }
        @Override public int getViewTypeCount() { return 1; }
        @Override public long getItemId(int pos) { return pos; }
        @Override public boolean hasStableIds() { return false; }
    }
}
