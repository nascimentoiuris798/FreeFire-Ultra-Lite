package com.freefire.ultralite;

import android.app.Application;
import android.content.Context;
import android.os.Build;
import io.github.muntashirakon.adb.PRNGFixes;
import org.lsposed.hiddenapibypass.HiddenApiBypass;

public class UltraLiteApplication extends Application {
    @Override public void onCreate() {
        super.onCreate();
        PRNGFixes.apply();
    }
    @Override protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) HiddenApiBypass.addHiddenApiExemptions("L");
    }
}
