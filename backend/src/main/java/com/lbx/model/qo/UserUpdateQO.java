package com.lbx.model.qo;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UserUpdateQO {
    private LocalDate birthday;
    private String introduce;
    private String city;
    private String gender;
    private String icon;
    private String nickName;
}
