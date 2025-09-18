package com.hmap.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InviteCodeRequest {
    @NotBlank(message = "邀请码不能为空")
    private String inviteCode;
}
