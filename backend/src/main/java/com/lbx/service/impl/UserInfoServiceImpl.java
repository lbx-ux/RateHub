package com.lbx.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.lbx.model.dto.UserInfoDTO;
import com.lbx.model.entity.UserInfo;
import com.lbx.mapper.UserInfoMapper;
import com.lbx.service.UserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {

    @Override
    public UserInfoDTO info(Long userId) {
        UserInfo userInfo = this.getById(userId);
        if(userInfo == null){
            return null;
        }
        return BeanUtil.copyProperties(userInfo, UserInfoDTO.class);
    }
}
