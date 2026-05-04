package com.survey.entity;

/**
 * 问题类型枚举
 */
public enum QuestionType {
    
    /**
     * 单选题
     */
    SINGLE_CHOICE("single", "单选题"),
    
    /**
     * 多选题
     */
    MULTIPLE_CHOICE("multiple", "多选题"),
    
    /**
     * 填空题
     */
    FILL_BLANK("fill", "填空题");

    private final String code;
    private final String desc;

    QuestionType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static QuestionType getByCode(String code) {
        for (QuestionType type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
