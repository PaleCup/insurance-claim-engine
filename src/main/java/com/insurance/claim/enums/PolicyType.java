package com.insurance.claim.enums;

public enum PolicyType {
    MEDICAL,   // 医疗险
    ACCIDENT,  // 意外险
    CRITICAL;  // 重疾险

    public static boolean isValue(String value) {
        if(value == null){
            return false;
        }
        for (PolicyType Type : values()) {
            if (Type.name().equals(value)) {
                return true;
            }
        }
        return false;
    }

}
