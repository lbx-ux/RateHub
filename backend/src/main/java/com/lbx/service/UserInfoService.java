package com.lbx.service;

import com.lbx.model.dto.UserInfoDTO;
import com.lbx.model.entity.UserInfo;
import com.baomidou.mybatisplus.extension.service.IService;

public interface UserInfoService extends IService<UserInfo> {

    UserInfoDTO info(Long userId);
}
