package com.example.biubiuhealth.adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.biubiuhealth.R;
import com.example.biubiuhealth.model.BMIData;
import com.example.biubiuhealth.model.User;
import com.example.biubiuhealth.utils.BMILevel;
import com.example.biubiuhealth.utils.LocalStorage;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class BMIHistoryAdapter extends RecyclerView.Adapter<BMIHistoryAdapter.ViewHolder> {
    private final Context context;
    private final LocalStorage localStorage;
    private ArrayList<BMIData> dataList = new ArrayList<>();

    public BMIHistoryAdapter(Context context) {
        this.context = context;
        this.localStorage = new LocalStorage(context);
    }

    public void setData(ArrayList<BMIData> data) {
        this.dataList = data;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_bmi_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BMIData data = dataList.get(position);
        User user = localStorage.getUserInfo();

        if (user != null && user.getHeight() != null) {
            try {
                // 确保使用 double 进行所有计算
                double weight = data.getWeight();  // 确保获取的是 double 类型
                double height = user.getHeight() / 100.0;  // 转换为米，使用 double
                double bmi = weight / (height * height);  // 计算 BMI

                // 设置 BMI 值，保留一位小数
                holder.tvBMIValue.setText(String.format(Locale.getDefault(), "%.1f", bmi));

                // 设置状态和建议
                BMILevel bmiLevel = BMILevel.getLevel(bmi);
                holder.tvBMIStatus.setText(bmiLevel.getStatus());
                holder.tvBMIAdvice.setText(bmiLevel.getSuggest().getShortAdvice());

                // 格式化时间显示
                try {
                    SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                    SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
                    inputFormat.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
                    outputFormat.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
                    Date date = inputFormat.parse(data.getTime());
                    String formattedTime = outputFormat.format(date);
                    holder.tvBMIDate.setText(formattedTime);
                } catch (ParseException e) {
                    holder.tvBMIDate.setText(data.getTime());
                }

                // 设置颜色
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
                holder.tvBMIValue.setTextColor(context.getColor(colorResId));

            } catch (Exception e) {
                Log.e("BMIHistoryAdapter", "Error calculating BMI: " + e.getMessage());
                // 出错时显示默认值
                holder.tvBMIValue.setText("--");
                holder.tvBMIStatus.setText("计算错误");
                holder.tvBMIAdvice.setText("请检查数据");
            }
        } else {
            // 用户数据不完整时显示默认值
            holder.tvBMIValue.setText("--");
            holder.tvBMIStatus.setText("数据不完整");
            holder.tvBMIAdvice.setText("请先设置身高");
        }
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBMIValue;
        TextView tvBMIStatus;
        TextView tvBMIAdvice;
        TextView tvBMIDate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBMIValue = itemView.findViewById(R.id.tvBMIValue);
            tvBMIStatus = itemView.findViewById(R.id.tvBMIStatus);
            tvBMIAdvice = itemView.findViewById(R.id.tvBMIAdvice);
            tvBMIDate = itemView.findViewById(R.id.tvBMIDate);
        }
    }
} 