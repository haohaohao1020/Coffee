package com.coffee.dto;

import lombok.Data;

@Data
public class EmployeeDTO {
    private Long id;
    private String username;
    private String realName;
    private String password;
    private String phone;
    private String avatar;
    private Long roleId;
    private Integer status;
    private String remark;
}
