package com.github.anrimian.musicplayer.ui.common.activity;

import android.content.Context;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.github.anrimian.musicplayer.di.Components;
import com.github.anrimian.musicplayer.ui.common.theme.AccentMap;


public class BaseAppCompatActivity extends AppCompatActivity {

    @Override
    protected void attachBaseContext(Context base) {
        // should be always initialized here, but bug is somewhere in Android sdk
        // so initialize manually in this case
        Components.INSTANCE.checkInitialization(base.getApplicationContext());
        super.attachBaseContext(
                Components.INSTANCE.getAppComponent().localeController().dispatchAttachBaseContext(base)
        );
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // AccentMap owns the accent: every fragment view that inflates gets its share of it here,
        // instead of each screen tinting itself.
        getSupportFragmentManager().registerFragmentLifecycleCallbacks(
                new FragmentManager.FragmentLifecycleCallbacks() {
                    @Override
                    public void onFragmentViewCreated(@NonNull FragmentManager fm,
                                                      @NonNull Fragment fragment,
                                                      @NonNull View view,
                                                      @Nullable Bundle savedInstanceState) {
                        AccentMap.INSTANCE.applyToViewTree(view);
                    }
                },
                true
        );
    }

}
