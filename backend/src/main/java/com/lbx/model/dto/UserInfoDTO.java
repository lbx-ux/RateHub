package com.lbx.model.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDate;

@Data
@Accessors(chain = true)
public class UserInfoDTO {

    private Long userId;

    private String city;

    private String introduce;

    private Integer gender;

    private LocalDate birthday;

}
