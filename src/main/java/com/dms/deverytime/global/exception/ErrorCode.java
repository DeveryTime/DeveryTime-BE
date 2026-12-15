package com.dms.deverytime.global.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "입력 값이 올바르지 않습니다."),
    INVALID_PARAMETER_TYPE(HttpStatus.BAD_REQUEST, "INVALID_PARAMETER_TYPE", "유효하지 않은 요청입니다."),
    PASSWORD_MISMATCH(HttpStatus.BAD_REQUEST, "PASSWORD_MISMATCH", "비밀번호가 일치하지 않습니다."),
    INVALID_VERIFICATION_CODE(HttpStatus.BAD_REQUEST, "INVALID_VERIFICATION_CODE", "인증 코드가 올바르지 않습니다."),
    EMAIL_NOT_VERIFIED(HttpStatus.BAD_REQUEST, "EMAIL_NOT_VERIFIED", "이메일 인증이 필요합니다."),
    INVALID_IMAGE_FILE(HttpStatus.BAD_REQUEST, "INVALID_IMAGE_FILE", "올바른 이미지 파일을 업로드해주세요."),
    INVALID_IMAGE_TYPE(HttpStatus.BAD_REQUEST, "INVALID_IMAGE_TYPE", "지원하지 않는 이미지 형식입니다."),
    POST_IMAGE_LIMIT_EXCEEDED(HttpStatus.BAD_REQUEST, "POST_IMAGE_LIMIT_EXCEEDED", "게시글 이미지는 최대 3장까지 첨부할 수 있습니다."),
    SIGNUP_FAILED(HttpStatus.BAD_REQUEST, "SIGNUP_FAILED", "이미 사용 중인 정보가 있습니다. 아이디와 학번을 다시 확인해 주세요."),

    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "로그인이 필요한 서비스입니다."),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRED", "만료된 토큰입니다."),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "TOKEN_INVALID", "유효하지 않은 토큰입니다."),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "이메일 또는 비밀번호가 일치하지 않습니다."),

    FORBIDDEN(HttpStatus.FORBIDDEN, "FORBIDDEN", "해당 작업을 수행할 권한이 없습니다."),
    COMMENT_ACCESS_DENIED(HttpStatus.FORBIDDEN,"COMMENT_ACCESS_DENIED","댓글을 수정하거나 삭제할 권한이 없습니다."),

    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "존재하지 않는 사용자입니다."),
    POST_NOT_FOUND(HttpStatus.NOT_FOUND, "POST_NOT_FOUND", "존재하지 않는 게시글입니다."),
    POST_IMAGE_NOT_FOUND(HttpStatus.NOT_FOUND, "POST_IMAGE_NOT_FOUND", "해당 게시글의 이미지를 찾을 수 없습니다."),
    COMMENT_NOT_FOUND(HttpStatus.NOT_FOUND, "COMMENT_NOT_FOUND", "존재하지 않는 댓글입니다."),
    CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "CATEGORY_NOT_FOUND", "존재하지 않는 카테고리입니다."),
    NOT_LIKED(HttpStatus.NOT_FOUND, "NOT_LIKED","좋아요를 누르지 않은 게시글입니다."),

    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "EMAIL_ALREADY_EXISTS", "이미 사용중인 이메일입니다."),
    USERNAME_ALREADY_EXISTS(HttpStatus.CONFLICT, "USERNAME_ALREADY_EXISTS", "이미 사용중인 아이디입니다."),
    EMAIL_ALREADY_VERIFIED(HttpStatus.CONFLICT, "EMAIL_ALREADY_VERIFIED", "이미 인증된 이메일 입니다."),
    USERNAME_CHANGE_LIMIT_EXCEEDED(HttpStatus.CONFLICT, "USERNAME_CHANGE_LIMIT_EXCEEDED", "아이디는 24시간에 한 번만 변경할 수 있습니다."),
    ALREADY_LIKED(HttpStatus.CONFLICT,"ALREADY_LIKED","이미 좋아요를 누른 게시글입니다."),
    POST_IMAGE_CONTENT_CONFLICT(HttpStatus.CONFLICT, "POST_IMAGE_CONTENT_CONFLICT", "이전 이미지가 포함된 본문입니다. 게시글을 다시 조회한 후 수정해주세요."),

    VERIFICATION_CODE_EXPIRED(HttpStatus.GONE, "VERIFICATION_CODE_EXPIRED", "인증 코드가 만료되었습니다. 다시 요청해주세요."),

    IMAGE_FILE_TOO_LARGE(HttpStatus.CONTENT_TOO_LARGE, "IMAGE_FILE_TOO_LARGE", "이미지 파일 크기가 너무 큽니다."),

    TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "TOO_MANY_REQUESTS", "요청이 너무 많습니다. 잠시 후 다시 시도해 주세요."),
    EMAIL_VERIFICATION_TOO_MANY_REQUESTS(HttpStatus.TOO_MANY_REQUESTS, "EMAIL_VERIFICATION_TOO_MANY_REQUESTS", "인증 코드는 1분 후 다시 요청할 수 있습니다."),
    VERIFICATION_ATTEMPT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "VERIFICATION_ATTEMPT_EXCEEDED", "인증 시도 횟수를 초과했습니다. 인증 코드를 다시 요청해주세요."),
    LOGIN_ATTEMPT_EXCEEDED(HttpStatus.TOO_MANY_REQUESTS, "LOGIN_ATTEMPT_EXCEEDED", "로그인 시도가 너무 많습니다. 잠시 후 다시 시도해 주세요."),

    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR", "서버 측 오류가 발생했습니다."),
    TOKEN_HASHING_FAILED(HttpStatus.INTERNAL_SERVER_ERROR, "TOKEN_HASHING_FAILED", "토큰 해시 처리에 실패했습니다."),

    SERVICE_UNAVAILABLE(HttpStatus.SERVICE_UNAVAILABLE, "SERVICE_UNAVAILABLE", "현재 서비스를 이용할 수 없습니다. 잠시 후 다시 시도해 주세요."),
    IMAGE_DELETE_FAILED(HttpStatus.SERVICE_UNAVAILABLE, "IMAGE_DELETE_FAILED", "이미지 삭제에 실패했습니다."),
    IMAGE_UPLOAD_FAILED(HttpStatus.SERVICE_UNAVAILABLE, "IMAGE_UPLOAD_FAILED", "이미지 업로드에 실패했습니다.");

    private final HttpStatus httpStatus;
    private final String code;
    private final String message;
}
