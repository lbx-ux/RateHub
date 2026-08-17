package com.lbx.service;

import com.lbx.model.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lbx.model.qo.PasswordQO;
import com.lbx.model.qo.UserQO;
import com.lbx.model.qo.UserUpdateQO;

public interface UserService extends IService<User> {

    void code(String phone);

    String login(UserQO userQO);

    void logout();

    void password(PasswordQO passwordQO);

    void update(UserUpdateQO userUpdateQO);

    void sign();

    Long total();

    Long signCount();

    Boolean isSignToday();
}
