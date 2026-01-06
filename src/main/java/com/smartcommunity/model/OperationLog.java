package com.smartcommunity.model;

/**
 * 操作日志实体类
 * 用于记录用户的操作行为
 */
public class OperationLog extends BaseEntity {
    private static final long serialVersionUID = 1L;

    // 操作类型常量
    public static final String OPERATION_TYPE_SELECT = "SELECT";
    public static final String OPERATION_TYPE_INSERT = "INSERT";
    public static final String OPERATION_TYPE_UPDATE = "UPDATE";
    public static final String OPERATION_TYPE_DELETE = "DELETE";
    public static final String OPERATION_TYPE_LOGIN = "LOGIN";
    public static final String OPERATION_TYPE_LOGOUT = "LOGOUT";
    public static final String OPERATION_TYPE_OTHER = "OTHER";

    // 操作状态常量
    public static final Integer STATUS_SUCCESS = 1;
    public static final Integer STATUS_FAILURE = 0;

    // 用户ID
    private Long userId;

    // 用户名
    private String userName;

    // 操作类型
    private String operationType;

    // 操作内容
    private String operationContent;

    // 请求URL
    private String requestUrl;

    // 请求方法
    private String requestMethod;

    // 请求参数
    private String requestParams;

    // 客户端IP
    private String clientIp;

    // 操作状态
    private Integer status;

    // 错误信息
    private String errorMessage;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public String getOperationContent() {
        return operationContent;
    }

    public void setOperationContent(String operationContent) {
        this.operationContent = operationContent;
    }

    public String getRequestUrl() {
        return requestUrl;
    }

    public void setRequestUrl(String requestUrl) {
        this.requestUrl = requestUrl;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String requestMethod) {
        this.requestMethod = requestMethod;
    }

    public String getRequestParams() {
        return requestParams;
    }

    public void setRequestParams(String requestParams) {
        this.requestParams = requestParams;
    }

    public String getClientIp() {
        return clientIp;
    }

    public void setClientIp(String clientIp) {
        this.clientIp = clientIp;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return "OperationLog{" +
                "id=" + getId() +
                ", userId=" + userId +
                ", userName='" + userName + '\'' +
                ", operationType='" + operationType + '\'' +
                ", operationContent='" + operationContent + '\'' +
                ", requestUrl='" + requestUrl + '\'' +
                ", requestMethod='" + requestMethod + '\'' +
                ", requestParams='" + requestParams + '\'' +
                ", clientIp='" + clientIp + '\'' +
                ", status=" + status +
                ", errorMessage='" + errorMessage + '\'' +
                ", createTime=" + getCreateTime() +
                ", updateTime=" + getUpdateTime() +
                ", creatorId=" + getCreatorId() +
                ", updaterId=" + getUpdaterId() +
                ", deleted=" + getDeleted() +
                ", version=" + getVersion() +
                '}' + super.toString();
    }
}