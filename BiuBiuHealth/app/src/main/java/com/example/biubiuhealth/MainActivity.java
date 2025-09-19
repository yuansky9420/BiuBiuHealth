package com.example.biubiuhealth;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.Window;
import android.view.WindowManager;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    // 碎片控件
    private BottomNavigationView bottomNavigationView;
    private HomeFragment homeFragment;
    private HistoryFragment historyFragment;
    private SettingsFragment settingsFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        // 设置禁止横屏
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(R.layout.activity_main);

        // 解决全面屏中状态栏白色的问题
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.primary));

        // 初始化控件
        bottomNavigationView = findViewById(R.id.mainBottomNav);

        // 选中控件
        selectedFragment(0);

        // 设置点击事件
        bottomNavigationView.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                if (item.getItemId() == R.id.navHome) {
                    selectedFragment(0);
                } else if (item.getItemId() == R.id.navHistory) {
                    selectedFragment(1);
                } else {
                    selectedFragment(2);
                }
                return true;
            }
        });

    }

    private void selectedFragment(int position) {
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        hideFragment(fragmentTransaction);
        if (position == 0) {

            // 没有这个碎片就添加，否者就显示
            if (homeFragment == null) {
                homeFragment = new HomeFragment();
                fragmentTransaction.add(R.id.mainElmView, homeFragment);
            } else {
                fragmentTransaction.show(homeFragment);
            }

        } else if (position == 1) {
            // 没有这个碎片就添加，否者就显示
            if (historyFragment == null) {
                historyFragment = new HistoryFragment();
                fragmentTransaction.add(R.id.mainElmView, historyFragment);
            } else {
                fragmentTransaction.show(historyFragment);
                // 显示时刷新数据
                historyFragment.loadBMIHistory();
            }
        } else {
            if (settingsFragment == null) {
                settingsFragment = new SettingsFragment();
                fragmentTransaction.add(R.id.mainElmView, settingsFragment);
            } else {
                fragmentTransaction.show(settingsFragment);
                // 显示时刷新数据
                settingsFragment.loadUserInfo();
            }
        }

        // 提交碎片转换，一定不能少 ！！！
        fragmentTransaction.commit();

    }

    private void hideFragment(FragmentTransaction fragmentTransaction) {
        if (homeFragment != null) {
            fragmentTransaction.hide(homeFragment);
        }

        if (historyFragment != null) {
            fragmentTransaction.hide(historyFragment);
        }

        if (settingsFragment != null) {
            fragmentTransaction.hide(settingsFragment);
        }
    }
}