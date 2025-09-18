package com.hmap.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InviteCodeResponse {
    private String inviteCode;
    private LocalDateTime expiresAt;
    private String teamName;
}
