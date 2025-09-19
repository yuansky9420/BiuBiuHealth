package com.example.biubiuhealth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.biubiuhealth.model.BMIData;
import com.example.biubiuhealth.model.User;
import com.example.biubiuhealth.utils.BMILevel;
import com.example.biubiuhealth.utils.LocalStorage;

public class HomeFragment extends Fragment {
    private EditText etWeight;
    private Button btnCalculate;
    private TextView tvLatestBMI, tvLatestStatus, tvLatestAdvice;
    private LocalStorage localStorage;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 初始化视图和数据库
        initViews(view);
        localStorage = new LocalStorage(requireContext());

        // 加载最新记录
        loadLatestRecord();

        // 设置计算按钮点击事件
        setupCalculateButton();
    }

    private void initViews(View view) {
        etWeight = view.findViewById(R.id.weightInput);
        btnCalculate = view.findViewById(R.id.calculateButton);
        tvLatestBMI = view.findViewById(R.id.tvBMIValue);
        tvLatestStatus = view.findViewById(R.id.tvBMIStatus);
        tvLatestAdvice = view.findViewById(R.id.tvBMIAdvice);
    }

    private void loadLatestRecord() {
        BMIData latestBMI = localStorage.getLatestBMI();
        User user = localStorage.getUserInfo();

        if (latestBMI != null && user != null && user.getHeight() != null) {
            // 只在有完整数据时显示记录
            showBMIRecord(latestBMI);
        } else {
            // 没有数据时显示默认值
            tvLatestBMI.setText("--");
            tvLatestStatus.setText("暂无记录");
            tvLatestAdvice.setText("请先设置身高并记录体重");
        }
    }

    private void setupCalculateButton() {
        btnCalculate.setOnClickListener(v -> calculateAndSaveBMI());
    }

    private void calculateAndSaveBMI() {
        String weightStr = etWeight.getText().toString();
        if (weightStr.isEmpty()) {
            Toast.makeText(requireContext(), "请输入体重", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double weight = Double.parseDouble(weightStr);
            if (weight <= 0 || weight > 500) {
                Toast.makeText(requireContext(), "请输入合理的体重", Toast.LENGTH_SHORT).show();
                return;
            }

            // 获取用户身高
            User user = localStorage.getUserInfo();
            if (user == null || user.getHeight() == null) {
                Toast.makeText(requireContext(), "请先在设置页面设置身高", Toast.LENGTH_SHORT).show();
                return;
            }

            // 计算BMI
            double height = user.getHeight() / 100.0; // 转换为米
            double bmi = weight / (height * height);

            // 创建并保存BMI数据
            BMIData bmiData = new BMIData();
            bmiData.setWeight(weight);

            localStorage.saveBMIData(bmiData);

            // 获取BMI等级和建议
            BMILevel bmiLevel = BMILevel.getLevel(bmi);

            // 更新显示（使用新方法）
            updateBMIDisplay(bmi, bmiLevel);

            Toast.makeText(requireContext(), "BMI计算完成！", Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "请输入有效的体重数值", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateBMIDisplay(double bmi, BMILevel bmiLevel) {
        tvLatestBMI.setText(String.format("%.1f", bmi));
        tvLatestStatus.setText(bmiLevel.getStatus());
        tvLatestAdvice.setText(bmiLevel.getSuggest().getAdvice());

        // 根据状态设置颜色
        int colorResId;
        switch (bmiLevel.getSuggest().getColorType()) {
            case "error":
                colorResId = R.color.error;
                break;
            case "warning":
                colorResId = R.color.warning;
                break;
            case "info":
                colorResId = R.color.info;
                break;
            default:
                colorResId = R.color.primary;
        }
        tvLatestBMI.setTextColor(requireContext().getColor(colorResId));
    }

    private void showBMIRecord(BMIData bmiData) {
        User user = localStorage.getUserInfo();
        if (user != null && user.getHeight() != null) {
            double height = user.getHeight() / 100.0;
            double bmi = bmiData.getWeight() / (height * height);
            BMILevel bmiLevel = BMILevel.getLevel(bmi);

            // 使用新方法更新显示
            updateBMIDisplay(bmi, bmiLevel);
        }
    }
}