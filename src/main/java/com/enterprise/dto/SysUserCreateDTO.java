package com.enterprise.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SysUserCreateDTO {

    @NotBlank(message = "username不能为空")
    @Size(max = 64, message = "username最长64位")
    private String username;

    @NotBlank(message = "password不能为空")
    @Size(max = 128, message = "password最长128位")
    private String password;

    @Size(max = 64, message = "nickname最长64位")
    private String nickname;

    private Integer status; // 不填就默认1，我们在代码里处理
}
