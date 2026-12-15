package com.dms.deverytime.domain.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequest(

        @Email(message = "올바른 이메일 형식을 입력해주세요.")
        @Pattern(regexp = "^[\\x21-\\x3F\\x41-\\x7E]+@(?i:dsm\\.hs\\.kr)$",
                message = "학교 이메일(@dsm.hs.kr)만 사용할 수 있습니다.")
        @NotBlank(message = "이메일을 입력해주세요.")
        String email,

        @NotBlank(message = "비밀번호를 입력해주세요.")
        String password
) {
}
