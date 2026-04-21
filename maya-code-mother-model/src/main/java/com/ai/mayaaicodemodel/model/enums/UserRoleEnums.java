package com.ai.mayaaicodemodel.model.enums;

import lombok.Getter;
import org.apache.commons.lang3.ObjectUtils;

/**
 * @author 小曾
 * @version 1.0
 * @className UserEnums
 * @since 1.0
 */
@Getter
public enum UserRoleEnums {

    USER("用户","user"),
    ADMIN("管理员","admin");;
    private String text;
    private String value;

    UserRoleEnums(String text, String value) {
        this.text = text;
        this.value = value;
    }

    /**
     * 根据值获取对应的枚举对象
     * @param value 枚举值的字符串表示
     * @return 匹配的枚举对象，如果没有匹配则返回null
     */
    public static UserRoleEnums getEnumByValue(String value) {
    // 如果传入的值为空，则直接返回null
        if (ObjectUtils.isEmpty(value)) {
            return null;
        }
    // 遍历所有枚举值
        for (UserRoleEnums userRoleEnums : UserRoleEnums.values()) {
        // 检查当前枚举的值是否与传入的值相等
            if (userRoleEnums.getValue().equals(value)) {
            // 如果匹配，则返回当前枚举对象
                return userRoleEnums;
            }
        }
    // 如果没有找到匹配的枚举，则返回null
        return null;
    }

}
