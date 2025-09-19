package com.example.biubiuhealth;

import static com.example.biubiuhealth.utils.Constants.BASE_URL;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.example.biubiuhealth.model.User;
import com.example.biubiuhealth.utils.LocalStorage;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;


public class SettingsFragment extends Fragment {


    private TextView tvNickname; // 用户信息
    private TextView tvSignature; // 记录次数
    private TextView tvHeight; // 身高
    private LocalStorage localStorage; // 本地存储

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 初始化
        localStorage = new LocalStorage(requireContext());
        tvNickname = view.findViewById(R.id.tvNickname);
        tvSignature = view.findViewById(R.id.tvSignature);
        tvHeight = view.findViewById(R.id.tvHeight);

        // 设置点击事件
        view.findViewById(R.id.llModifyNickname).setOnClickListener(v -> showEditNicknameDialog());
        view.findViewById(R.id.llModifyPassword).setOnClickListener(v -> showEditPasswordDialog());
        view.findViewById(R.id.llSetHeight).setOnClickListener(v -> showSetHeightDialog());
        view.findViewById(R.id.llAboutUs).setOnClickListener(v -> showAboutUsDialog());
        view.findViewById(R.id.llLogout).setOnClickListener(v -> showLogoutDialog());

        // 加载用户信息
        loadUserInfo();
    }


    // 在应用恢复时刷新信息
    @Override
    public void onResume() {
        super.onResume();
        loadUserInfo();  // 每次显示时刷新信息
    }


    // 加载用户信息
    public void loadUserInfo() {
        // 获取用户信息
        User user = localStorage.getUserInfo();
        if (user != null) {
            if (user.getUsername() != null) {
                tvNickname.setText(user.getUsername());
            }
            Integer height = user.getHeight();
            if (height != null && height > 0) {
                tvHeight.setText(String.format("%dcm", height));
            } else {
                tvHeight.setText("未设置");
            }
        }

        // 获取记录次数
        int recordCount = localStorage.getBMICount();
        tvSignature.setText(String.format("你已经坚持记录了%d次", recordCount));
    }

    // 修改用户名
    private void showEditNicknameDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext(), R.style.CustomMaterialDialog)
                .setTitle("修改用户名");

        TextInputLayout inputLayout = createInputLayout("请输入新的用户名", 0);
        builder.setView(inputLayout);

        builder.setPositiveButton("确定", (dialog, which) -> {
            String newUsername = inputLayout.getEditText().getText().toString().trim();
            if (validateInput(newUsername, "用户名")) {
                updateUsername(newUsername);
            }
        });

        builder.setNegativeButton("取消", null);
        builder.show();
    }


    // 验证输入
    private boolean validateInput(String input, String type) {
        // 只允许数字、字母和特殊字符 $%&!@
        String pattern = "[^A-Za-z0-9$%&!@]";
        Pattern r = Pattern.compile(pattern);
        Matcher matcher = r.matcher(input);

        if (input.isEmpty()) {
            Toast.makeText(requireContext(), type + "不能为空", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (matcher.find()) {
            Toast.makeText(requireContext(), type + "含有非法字符", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    // 更新用户名
    private void updateUsername(String newUsername) {
        User currentUser = localStorage.getUserInfo();
        if (currentUser == null) return;

        // 构建请求体
        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("username", currentUser.getUsername());  // 使用当前用户名
            requestBody.put("params", "username");
            requestBody.put("value", newUsername);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        // 创建请求
        Request request = new Request.Builder()
                .url(BASE_URL + "/edit")
                .post(RequestBody.create(requestBody.toString(), MediaType.parse("application/json; charset=utf-8")))
                .build();

        // 发送请求
        new OkHttpClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "网络请求失败", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String responseBody = response.body().string();
                try {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    int code = jsonResponse.getInt("code");

                    requireActivity().runOnUiThread(() -> {
                        if (code == 400) {
                            Toast.makeText(requireContext(), "修改失败，服务端要求不能修改", Toast.LENGTH_SHORT).show();
                        } else {
                            // 更新本地数据库
                            User user = localStorage.getUserInfo();
                            String oldUsername = user.getUsername();
                            user.setUsername(newUsername);

                            // 通过旧的用户名更新新用户名
                            localStorage.updateUsername(oldUsername, user);

                            // 更新视图
                            tvNickname.setText(newUsername);
                            Toast.makeText(requireContext(), "用户名修改成功", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    // 修改密码
    private void showEditPasswordDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext(), R.style.CustomMaterialDialog)
                .setTitle("修改密码");

        TextInputLayout inputLayout = createInputLayout("请输入新的密码",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        builder.setView(inputLayout);

        // 确定按钮
        builder.setPositiveButton("确定", (dialog, which) -> {
            String newPassword = inputLayout.getEditText().getText().toString().trim();
            if (validateInput(newPassword, "密码")) {
                updatePassword(newPassword);
            }
        });

        // 取消按钮
        builder.setNegativeButton("取消", null);
        builder.show();
    }

    // 更新密码
    private void updatePassword(String newPassword) {
        // 构建请求体
        JSONObject requestBody = new JSONObject();
        try {
            requestBody.put("username", localStorage.getUserInfo().getUsername());
            requestBody.put("params", "password");
            requestBody.put("value", newPassword);
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        // 创建请求
        Request request = new Request.Builder()
                .url(BASE_URL + "/edit")
                .post(RequestBody.create(requestBody.toString(), MediaType.parse("application/json; charset=utf-8")))
                .build();

        // 发送请求
        new OkHttpClient().newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "网络请求失败", Toast.LENGTH_SHORT).show()
                );
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                String responseBody = response.body().string();
                try {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    int code = jsonResponse.getInt("code");

                    // 这里用了runOnUiThread，因为需要更新UI
                    // runOnUiThread是Android中的一个方法，用于在UI线程中执行代码
                    // 在Android中，UI操作必须在UI线程中执行，所以需要使用runOnUiThread
                    requireActivity().runOnUiThread(() -> {
                        if (code == 400) {
                            Toast.makeText(requireContext(), "修改失败，服务端要求不能修改", Toast.LENGTH_SHORT).show();
                        } else {
                            // 更新本地数据库
                            User user = localStorage.getUserInfo();
                            user.setPassword(newPassword);
                            localStorage.saveUserInfo(user);

                            Toast.makeText(requireContext(), "密码修改成功", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    // 设置身高
    private void showSetHeightDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext(), R.style.CustomMaterialDialog)
                .setTitle("设置身高");

        // 创建输入框
        TextInputLayout inputLayout = createInputLayout("请输入身高(cm)", InputType.TYPE_CLASS_NUMBER);
        builder.setView(inputLayout);

        // 确定按钮
        builder.setPositiveButton("确定", (dialog, which) -> {
            String heightStr = inputLayout.getEditText().getText().toString().trim();
            if (!heightStr.isEmpty()) {
                try {
                    int height = Integer.parseInt(heightStr);
                    if (height > 0 && height < 260) {
                        updateHeight(height);
                    } else {
                        Toast.makeText(requireContext(), "请输入合理的身高", Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(requireContext(), "请输入有效的数字", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("取消", null);
        builder.show();
    }

    // 更新身高
    private void updateHeight(int height) {
        User user = localStorage.getUserInfo();
        if (user != null) {
            user.setHeight(height);

            localStorage.saveUserInfo(user);

            // 验证保存
            User checkUser = localStorage.getUserInfo();

            tvHeight.setText(String.format("%dcm", height));
            Toast.makeText(requireContext(), "身高修改成功", Toast.LENGTH_SHORT).show();
        }
    }

    // 关于我们
    private void showAboutUsDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext(), R.style.CustomMaterialDialog)
                .setTitle("关于我们");

        // 创建内容视图
        LinearLayout contentLayout = new LinearLayout(requireContext());
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(
                dpToPx(24),  // left
                dpToPx(16),  // top
                dpToPx(24),  // right
                dpToPx(8)    // bottom
        );

        // 添加应用信息
        addTextToLayout(contentLayout, "BiuBiu健康", 18, true, 16);
        addTextToLayout(contentLayout, "版本: 1.0.0", 14, false, 8);
        addTextToLayout(contentLayout, "开发者: 第三小组", 14, false, 8);

        // 添加分割线
        View divider = new View(requireContext());
        divider.setBackgroundColor(Color.parseColor("#E0E0E0"));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(1));
        dividerParams.setMargins(0, dpToPx(16), 0, dpToPx(16));
        contentLayout.addView(divider, dividerParams);

        // 添加应用描述
        addTextToLayout(contentLayout,
                "BiuBiu健康是一款专注于帮助用户追踪和管理身体健康状况的应用。" +
                        "通过科学的BMI计算和分析，为用户提供健康建议，助力健康生活。",
                14, false, 0);


        builder.setView(contentLayout);
        
        // 只设置一个按钮用于跳转网址
        builder.setPositiveButton("访问官网", (dialog, which) -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.cnsoft.top"));
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Toast.makeText(requireContext(), "无法打开链接", Toast.LENGTH_SHORT).show();
            }
        });
        
        // 添加取消按钮
        builder.setNegativeButton("取消", null);
        
        builder.show();
    }

    // 添加文本到布局
    private void addTextToLayout(LinearLayout layout, String text, int textSizeSp, boolean isBold, int bottomMarginDp) {
        TextView textView = new TextView(requireContext());
        textView.setText(text);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
        if (isBold) {
            textView.setTypeface(textView.getTypeface(), Typeface.BOLD);
        }

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        if (bottomMarginDp > 0) {
            params.bottomMargin = dpToPx(bottomMarginDp);
        }

        layout.addView(textView, params);
    }

    // 将dp转换为px
    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                requireContext().getResources().getDisplayMetrics()
        );
    }

    // 创建输入框布局
    @SuppressLint("NewApi")
    private TextInputLayout createInputLayout(String hint, int inputType) {
        // 使用自定义主题创建输入框布局
        TextInputLayout inputLayout = new TextInputLayout(requireContext());
        inputLayout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);

        // 设置外框颜色
        inputLayout.setBoxStrokeColorStateList(ColorStateList.valueOf(getResources().getColor(R.color.primary, null)));

        // 设置提示文字颜色状态
        inputLayout.setDefaultHintTextColor(getResources().getColorStateList(R.color.hint_color_selector));

        // 创建并设置输入框
        TextInputEditText editText = new TextInputEditText(inputLayout.getContext());
        editText.setHint(hint);
        if (inputType != 0) {
            editText.setInputType(inputType);
        }

        // 设置光标颜色
        editText.setTextCursorDrawable(null);

        inputLayout.addView(editText);

        // 设置内边距
        int padding = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, 20, getResources().getDisplayMetrics());
        inputLayout.setPadding(padding, padding, padding, padding);

        return inputLayout;
    }

    // 退出登录
    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(requireContext(), R.style.CustomMaterialDialog)
                .setTitle("退出登录")
                .setMessage("确定要退出登录吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    // 清除本地用户数据
                    clearUserData();
                    // 跳转到登录页面
                    startLoginActivity();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    // 清除本地数据库中的用户信息
    private void clearUserData() {
        SQLiteDatabase db = localStorage.getWritableDatabase();
        try {
            db.delete("UserData", null, null);
        } finally {
            db.close();
        }
    }

    // 跳转到登录页面
    private void startLoginActivity() {
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        // 清除任务栈中的其他Activity
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}