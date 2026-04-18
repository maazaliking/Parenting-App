package com.ghost.guardian.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import com.ghost.guardian.MainActivity;

public class StealthModule {

    public static void setAppIconVisibility(Context context, boolean visible) {
        PackageManager pm = context.getPackageManager();
        ComponentName componentName = new ComponentName(context, MainActivity.class);
        
        int state = visible ? 
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED : 
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
        
        pm.setComponentEnabledSetting(
                componentName,
                state,
                PackageManager.DONT_KILL_APP
        );
    }
}
