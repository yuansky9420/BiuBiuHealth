package com.example.biubiuhealth;

import static com.example.biubiuhealth.utils.Constants.BASE_URL;
import static com.example.biubiuhealth.utils.Constants.DEFAULT_HEIGHT;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.biubiuhealth.model.User;
import com.example.biubiuhealth.utils.LocalStorage;
import com.google.gson.Gson;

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

public class LoginActivity extends AppCompatActivity {
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");
    int status = 1;
    EditText LoginInput1, LoginInput2;
    Button LoginButton1, LoginButton2;
    Toolbar Toolbar1;
    private LocalStorage localStorage;
    private OkHttpClient client;
    private Gson gson;
    private AlertDialog loadingDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        // 初始化
        initViews();
        initUtils();

        // 检查自动登录
        checkAutoLogin();

        // UI相关设置
        setupUI();

        // 设置按钮点击事件
        setupClickListeners();
    }

    private void initViews() {
        LoginInput1 = findViewById(R.id.LoginInput1);
        LoginInput2 = findViewById(R.id.LoginInput2);
        LoginButton1 = findViewById(R.id.LoginButton1);
        LoginButton2 = findViewById(R.id.LoginButton2);
        Toolbar1 = findViewById(R.id.toolbar);
        setSupportActionBar(Toolbar1);
    }

    private void initUtils() {
        localStorage = new LocalStorage(this);
        client = new OkHttpClient();
        gson = new Gson();
    }

    private void setupUI() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(ContextCompat.getColor(this, R.color.primary));
    }

    private void checkAutoLogin() {
        User savedUser = localStorage.getUserInfo();
        if (savedUser != null) {
            // 尝试自动登录
            Log.v("尝试登录的账号是：", savedUser.getUsername());
            Log.v("尝试登录的密码是：", savedUser.getPassword());
            performLogin(savedUser.getUsername(), savedUser.getPassword());
        }
    }

    private void setupClickListeners() {
        LoginButton1.setOnClickListener(view -> {
            String username = LoginInput1.getText().toString();
            String password = LoginInput2.getText().toString();

            if (validateInput(username, password)) {
                // 根据当前状态判断是登录还是注册
                if (status == 1) {
                    performLogin(username, password);
                } else {
                    performRegister(username, password);
                }
            }
        });

        LoginButton2.setOnClickListener(view -> toggleLoginRegister());
    }

    private boolean validateInput(String username, String password) {
        String pattern = "[^A-Za-z0-9@$!%&]";
        Pattern r = Pattern.compile(pattern);
        Matcher matcher1 = r.matcher(username);
        Matcher matcher2 = r.matcher(password);

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "账号/密码不能为空", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (matcher1.find() || matcher2.find()) {
            Toast.makeText(this, "账号/密码含有非法字符", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void performLogin(String username, String password) {
        showLoadingDialog();

        // 构建请求体
        LoginRequest loginRequest = new LoginRequest(username, password);
        String jsonBody = gson.toJson(loginRequest);
        RequestBody body = RequestBody.create(jsonBody, JSON);

        Request request = new Request.Builder()
                .url(BASE_URL + "/login")
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    hideLoadingDialog();
                    Toast.makeText(LoginActivity.this, "网络请求失败", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                LoginResponse loginResponse = gson.fromJson(responseBody, LoginResponse.class);

                runOnUiThread(() -> {
                    hideLoadingDialog();
                    handleLoginResponse(loginResponse, username, password);
                });
            }
        });
    }

    private void handleLoginResponse(LoginResponse response, String username, String password) {
        if (response.getCode() == 200) {
            // 登录成功，更新或创建用户信息
            User existingUser = localStorage.getUserInfo();
            User user;

            if (existingUser != null) {
                // 保持现有身高数据，但更新用户名和密码
                user = existingUser;
                user.setUsername(username);  // 使用登录时的用户名
                user.setPassword(password);  // 使用登录时的密码
            } else {
                // 新用户设置默认身高
                user = new User(username, password);
                user.setHeight(DEFAULT_HEIGHT);
            }

            // 保存到本地数据库
            localStorage.saveUserInfo(user);

            Toast.makeText(this, "登录成功！", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        } else {
            Toast.makeText(this, "登录失败：" + response.getMsg(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showLoadingDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.TransparentProgressDialog);
        builder.setView(R.layout.loading_dialog);
        loadingDialog = builder.create();
        loadingDialog.setCancelable(false);
        loadingDialog.show();
    }

    private void hideLoadingDialog() {
        if (loadingDialog != null && loadingDialog.isShowing()) {
            loadingDialog.dismiss();
        }
    }

    private void toggleLoginRegister() {
        if (status == 1) {
            LoginButton1.setText("注册");
            LoginButton2.setText("登录");
            Toolbar1.setTitle("Biubiu 注册");
            status = 0;
        } else {
            LoginButton1.setText("登录");
            LoginButton2.setText("注册");
            Toolbar1.setTitle("Biubiu 登录");
            status = 1;
        }
    }

    private void performRegister(String username, String password) {
        showLoadingDialog();

        // 构建注册请求体
        RegisterRequest registerRequest = new RegisterRequest(username, password);
        String jsonBody = gson.toJson(registerRequest);
        RequestBody body = RequestBody.create(jsonBody, JSON);

        Request request = new Request.Builder()
                .url(BASE_URL + "/reg")
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    hideLoadingDialog();
                    Toast.makeText(LoginActivity.this, "网络请求失败", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String responseBody = response.body().string();
                RegisterResponse registerResponse = gson.fromJson(responseBody, RegisterResponse.class);

                runOnUiThread(() -> {
                    hideLoadingDialog();
                    handleRegisterResponse(registerResponse, username, password);
                });
            }
        });
    }

    private void handleRegisterResponse(RegisterResponse response, String username, String password) {
        if (response.getCode() == 200) {
            // 注册新用户时设置默认身高
            User newUser = new User(username, password);
            newUser.setHeight(160);  // 使用直接的数值而不是常量
            localStorage.saveUserInfo(newUser);

            Toast.makeText(this, "注册成功！", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
        } else {
            Toast.makeText(this, "注册失败：" + response.getMsg(), Toast.LENGTH_SHORT).show();
        }
    }

    // 请求和响应的数据类
    private static class LoginRequest {
        private final String username;
        private final String password;

        public LoginRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    private static class LoginResponse {
        private int code;
        private String msg;

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }

    // 注册请求和响应的数据类
    private static class RegisterRequest {
        private final String username;
        private final String password;

        public RegisterRequest(String username, String password) {
            this.username = username;
            this.password = password;
        }
    }

    private static class RegisterResponse {
        private int code;
        private String msg;

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }
}