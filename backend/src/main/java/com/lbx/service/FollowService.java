package com.lbx.service;

import com.lbx.model.entity.Follow;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lbx.model.vo.UserVO;

import java.util.List;

public interface FollowService extends IService<Follow> {

    void follow(Long followUserId, Boolean isFollow);

    Boolean isFollow(Long followUserId);

    List<UserVO> queryFollow();

    List<UserVO> queryFan();

    List<UserVO> queryCommon(Long id);
}
