package com.rezwan.mynotepad;

import android.os.Bundle;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(NotesWidgetPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
