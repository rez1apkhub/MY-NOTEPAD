p = 'android/app/src/main/AndroidManifest.xml'
s = open(p, encoding='utf8').read()
if 'NotesWidgetProvider' not in s:
    flt = ('<intent-filter><action android:name="android.intent.action.VIEW"/>'
           '<category android:name="android.intent.category.DEFAULT"/>'
           '<category android:name="android.intent.category.BROWSABLE"/>'
           '<data android:scheme="mynotepad"/></intent-filter>\n')
    s = s.replace('</activity>', flt + '</activity>', 1)
    comp = ('<receiver android:name=".NotesWidgetProvider" android:exported="true">'
            '<intent-filter><action android:name="android.appwidget.action.APPWIDGET_UPDATE"/></intent-filter>'
            '<meta-data android:name="android.appwidget.provider" android:resource="@xml/notes_widget_info"/>'
            '</receiver>\n'
            '<service android:name=".NotesWidgetService" android:permission="android.permission.BIND_REMOTEVIEWS" android:exported="false"/>\n')
    s = s.replace('</application>', comp + '</application>', 1)
    open(p, 'w', encoding='utf8').write(s)
print('manifest patched')
