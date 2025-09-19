package com.example.biubiuhealth.utils;

public enum BMILevel {
    UNDERWEIGHT(0, 18.5, "偏瘦", WeightSuggest.GAIN),
    NORMAL(18.5, 24.9, "正常", WeightSuggest.MAINTAIN),
    OVERWEIGHT(25.0, 29.9, "超重", WeightSuggest.LOSE),
    OBESE(30.0, Double.MAX_VALUE, "肥胖", WeightSuggest.LOSE_URGENT);

    private final double min;
    private final double max;
    private final String status;
    private final WeightSuggest suggest;

    BMILevel(double min, double max, String status, WeightSuggest suggest) {
        this.min = min;
        this.max = max;
        this.status = status;
        this.suggest = suggest;
    }

    public static BMILevel getLevel(double bmi) {
        for (BMILevel level : values()) {
            if (bmi >= level.min && bmi < level.max) {
                return level;
            }
        }
        return OBESE;
    }

    public String getStatus() {
        return status;
    }

    public WeightSuggest getSuggest() {
        return suggest;
    }
} 