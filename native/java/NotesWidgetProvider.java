package com.rezwan.mynotepad;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.widget.RemoteViews;

public class NotesWidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) m.updateAppWidget(id, build(c, id));
        m.notifyAppWidgetViewDataChanged(ids, R.id.wlist);
    }

    static RemoteViews build(Context c, int id) {
        RemoteViews rv = new RemoteViews(c.getPackageName(), R.layout.notes_widget);
        Intent si = new Intent(c, NotesWidgetService.class);
        si.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        si.setData(Uri.parse(si.toUri(Intent.URI_INTENT_SCHEME)));
        rv.setRemoteAdapter(R.id.wlist, si);
        rv.setEmptyView(R.id.wlist, R.id.wempty);

        int mut = Build.VERSION.SDK_INT >= 31 ? PendingIntent.FLAG_MUTABLE : 0;
        Intent ti = new Intent(Intent.ACTION_VIEW).setClass(c, MainActivity.class);
        rv.setPendingIntentTemplate(R.id.wlist, PendingIntent.getActivity(c, 0, ti, PendingIntent.FLAG_UPDATE_CURRENT | mut));

        int imm = Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0;
        Intent ni = new Intent(Intent.ACTION_VIEW, Uri.parse("mynotepad://new")).setClass(c, MainActivity.class);
        rv.setOnClickPendingIntent(R.id.wnew, PendingIntent.getActivity(c, 1, ni, PendingIntent.FLAG_UPDATE_CURRENT | imm));
        Intent hi = new Intent(Intent.ACTION_VIEW, Uri.parse("mynotepad://home")).setClass(c, MainActivity.class);
        rv.setOnClickPendingIntent(R.id.wtitle, PendingIntent.getActivity(c, 2, hi, PendingIntent.FLAG_UPDATE_CURRENT | imm));
        return rv;
    }

    static void refreshAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, NotesWidgetProvider.class));
        if (ids.length > 0) m.notifyAppWidgetViewDataChanged(ids, R.id.wlist);
    }
}
