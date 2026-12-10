package com.itheima.common.enums;

import java.util.Locale;

/**
 * 账号角色：描述“能做什么”，与 emp.job（职位：班主任 / 讲师 / 主管…）解耦。
 *
 * <p>权限判定只认本枚举；job 仅保留人事与展示语义，以及新增员工时的默认推导。
 * 数据库 emp.role 存枚举名（VARCHAR），MyBatis 默认 EnumTypeHandler 可直接映射。
 */
public enum Role {

    /** 管理员：job 3 学工主管、4 教研主管，全量读写 */
    ADMIN,

    /** 老师：job 1 班主任、2 讲师，业务读写（仅限本人带的班） */
    TEACHER,

    /** 只读：job 5 咨询师，可看班级 / 学生 / 作业 / 统计，不可看报告明细 */
    VIEWER,

    /** 无权限：未匹配职位或数据缺失时的兜底，一律拒绝 */
    NONE;

    /**
     * 按 emp.job 推导角色，用于新增 / 修改员工时前端未显式选择角色的兜底。
     *
     * <p>映射规则必须与 db/permission-migration.sql 中的 CASE 保持一致：
     * <ul>
     *     <li>1 班主任、2 讲师 → TEACHER</li>
     *     <li>3 学工主管、4 教研主管 → ADMIN</li>
     *     <li>5 咨询师 → VIEWER</li>
     *     <li>其他 / null → NONE</li>
     * </ul>
     */
    public static Role fromJob(Integer job) {
        if (job == null) {
            return NONE;
        }
        return switch (job) {
            case 1, 2 -> TEACHER;
            case 3, 4 -> ADMIN;
            case 5 -> VIEWER;
            default -> NONE;
        };
    }

    /**
     * 宽松解析：非法值统一返回 NONE，避免 token 被篡改时在鉴权链路抛出异常。
     */
    public static Role parse(String value) {
        if (value == null || value.isBlank()) {
            return NONE;
        }
        try {
            return Role.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return NONE;
        }
    }

    public boolean isAdmin() {
        return this == ADMIN;
    }
}
