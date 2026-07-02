package com.aitrain.platform.common.core.exception;

import lombok.Getter;

/**
 * 统一错误码枚举。
 */
@Getter
public enum ErrorCode {

    SUCCESS(0, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无访问权限"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "资源冲突"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    BUSINESS_ERROR(1000, "业务处理失败"),
    TENANT_NOT_FOUND(1001, "租户不存在或已禁用"),
    TENANT_REQUIRED(1002, "缺少租户信息"),
    USER_NOT_FOUND(1101, "用户不存在"),
    USER_DISABLED(1102, "用户已禁用"),
    PASSWORD_ERROR(1103, "用户名或密码错误"),
    TOKEN_INVALID(1104, "令牌无效"),
    TOKEN_EXPIRED(1105, "令牌已过期"),
    ROLE_NOT_FOUND(1201, "角色不存在"),
    DEPT_NOT_FOUND(1301, "部门不存在"),
    CAMPUS_NOT_FOUND(1302, "校区不存在"),
    COMPLIANCE_BLOCKED(2001, "内容包含违规信息"),
    LEAD_NOT_FOUND(3001, "线索不存在"),
    LEAD_DUPLICATE(3002, "线索已存在跟进人"),
    LEAD_STATUS_INVALID(3003, "线索状态不允许此操作"),
    CHANNEL_NOT_FOUND(3101, "渠道不存在"),
    OPPORTUNITY_NOT_FOUND(3201, "商机不存在"),
    ORDER_NOT_FOUND(3301, "报名单不存在"),
    ORDER_STATUS_INVALID(3302, "报名单状态不允许此操作"),
    STUDENT_NOT_FOUND(4001, "学员不存在"),
    STUDENT_ALREADY_EXISTS(4002, "该订单已创建学员档案"),
    CLASS_NOT_FOUND(4101, "班级不存在"),
    CLASS_FULL(4102, "班级已满"),
    COURSE_NOT_FOUND(4201, "课程不存在"),
    SCHEDULE_CONFLICT(4301, "排课时间冲突"),
    SCHEDULE_NOT_FOUND(4302, "课表不存在"),
    ATTENDANCE_EXISTS(4401, "考勤记录已存在"),
    ESCROW_ACCOUNT_NOT_FOUND(4501, "资金账户不存在"),
    INSUFFICIENT_REFUNDABLE_BALANCE(4502, "可退余额不足"),
    REVENUE_ALREADY_RECOGNIZED(4503, "该课消已确认收入"),
    REFUND_POLICY_NOT_FOUND(4601, "退费政策不存在"),
    REFUND_REQUEST_NOT_FOUND(4602, "退费申请不存在"),
    REFUND_REQUEST_INVALID(4603, "退费申请状态不允许此操作"),
    JOB_NOT_FOUND(4701, "岗位不存在"),
    JOB_APPLICATION_NOT_FOUND(4702, "投递记录不存在"),
    JOB_APPLICATION_INVALID(4703, "投递状态不允许此操作"),
    EMPLOYMENT_RECORD_NOT_FOUND(4801, "就业登记不存在"),
    STUDENT_NOT_GRADUATED(4802, "学员尚未结业，不可投递"),
    DICT_NOT_FOUND(4901, "字典不存在"),
    CONFIG_NOT_FOUND(4902, "系统参数不存在"),
    COMPLIANCE_RULE_NOT_FOUND(4903, "合规规则不存在"),
    INTERNAL_ERROR(5000, "系统内部错误");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
