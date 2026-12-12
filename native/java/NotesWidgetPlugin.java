package com.rezwan.mynotepad;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

@CapacitorPlugin(name = "NotesWidget")
public class NotesWidgetPlugin extends Plugin {
    @PluginMethod
    public void sync(PluginCall call) {
        String data = call.getString("data", "[]");
        getContext().getSharedPreferences("mn_widget", 0).edit().putString("notes", data).apply();
        NotesWidgetProvider.refreshAll(getContext());
        call.resolve();
    }
}
