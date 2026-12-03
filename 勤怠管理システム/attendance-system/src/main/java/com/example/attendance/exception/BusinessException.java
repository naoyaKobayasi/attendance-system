package com.example.attendance.exception;

/** 業務例外。type が HTTP ステータスに対応する(詳細設計書: VALIDATION 400 / FORBIDDEN 403 / NOT_FOUND 404 / CONFLICT 409)。 */
public class BusinessException extends RuntimeException {

    public enum Type {
        VALIDATION(400), FORBIDDEN(403), NOT_FOUND(404), CONFLICT(409);

        public final int status;

        Type(int status) {
            this.status = status;
        }
    }

    public final Type type;

    public BusinessException(Type type, String message) {
        super(message);
        this.type = type;
    }
}
