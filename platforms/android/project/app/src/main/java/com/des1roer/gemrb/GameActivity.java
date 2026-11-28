package com.des1roer.gemrb;

import android.os.Bundle;
import android.system.ErrnoException;
import android.system.Os;
import android.util.Log;
import org.libsdl.app.SDLActivity;

public class GameActivity extends SDLActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        try {
            Os.setenv("PYTHONHOME", AssetBundle.pythonHome(this).getAbsolutePath(), true);
            Os.setenv("TMPDIR", getCacheDir().getAbsolutePath(), true);
            Os.setenv("HOME", AssetBundle.dataRoot(this).getAbsolutePath(), true);
            // GemRB's window is resizable, which makes SDL follow the device into portrait.
            Os.setenv("SDL_IOS_ORIENTATIONS", "LandscapeLeft LandscapeRight", true);
            String renderDriver = AssetBundle.configValue(this, "SDLRenderDriver");
            if (renderDriver != null) Os.setenv("SDL_RENDER_DRIVER", renderDriver, true);
        } catch (ErrnoException e) {
            Log.e("GemRB", "setenv failed", e);
        }
        super.onCreate(savedInstanceState);
    }

    @Override
    protected String[] getArguments() {
        return new String[] { "-c", AssetBundle.config(this).getAbsolutePath() };
    }
}
