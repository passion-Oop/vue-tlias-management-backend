package com.itheima.system.auth.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginVO {

    private Integer id;
    private String username;
    private String name;
    private String token;
    private String role;

}
