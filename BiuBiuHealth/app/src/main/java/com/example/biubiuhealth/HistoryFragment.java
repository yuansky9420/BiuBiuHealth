package com.example.biubiuhealth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.biubiuhealth.adapter.BMIHistoryAdapter;
import com.example.biubiuhealth.model.BMIData;
import com.example.biubiuhealth.utils.LocalStorage;

import java.util.ArrayList;

public class HistoryFragment extends Fragment {
    private RecyclerView rvHistory;
    private BMIHistoryAdapter adapter;
    private LocalStorage localStorage;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 初始化
        localStorage = new LocalStorage(requireContext());
        rvHistory = view.findViewById(R.id.rvHistory);

        // 设置RecyclerView
        setupRecyclerView();

        // 加载数据
        loadBMIHistory();
    }

    @Override
    public void onResume() {
        super.onResume();
        // 每次Fragment可见时刷新数据
        loadBMIHistory();
    }

    private void setupRecyclerView() {
        adapter = new BMIHistoryAdapter(requireContext());
        rvHistory.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvHistory.setAdapter(adapter);
    }

    public void loadBMIHistory() {
        ArrayList<BMIData> historyList = localStorage.getBMIInfo();
        adapter.setData(historyList);
    }
}