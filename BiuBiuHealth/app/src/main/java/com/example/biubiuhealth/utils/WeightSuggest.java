package com.example.biubiuhealth.utils;

public enum WeightSuggest {
    GAIN("建议适当增加营养摄入，规律运动增强体质", "需要增重"),
    MAINTAIN("继续保持健康的生活方式", "继续保持"),
    LOSE("建议控制饮食，增加运动量", "适当减重"),
    LOSE_URGENT("需要加强运动，注意饮食健康", "急需减重");

    private final String advice;
    private final String shortAdvice;
    private final String colorType;

    WeightSuggest(String advice, String shortAdvice) {
        this.advice = advice;
        this.shortAdvice = shortAdvice;
        this.colorType = name().contains("LOSE") ? (name().contains("URGENT") ? "error" : "warning")
                : name().equals("MAINTAIN") ? "primary" : "info";
    }

    public String getAdvice() {
        return advice;
    }

    public String getShortAdvice() {
        return shortAdvice;
    }

    public String getColorType() {
        return colorType;
    }
}
