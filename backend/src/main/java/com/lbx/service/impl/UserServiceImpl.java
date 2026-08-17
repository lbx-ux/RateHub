package com.lbx.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lbx.common.exception.BusinessException;
import com.lbx.mapper.UserMapper;
import com.lbx.model.dto.UserDTO;
import com.lbx.model.entity.User;
import com.lbx.model.entity.UserInfo;
import com.lbx.model.qo.PasswordQO;
import com.lbx.model.qo.UserQO;
import com.lbx.model.qo.UserUpdateQO;
import com.lbx.service.UserInfoService;
import com.lbx.service.UserService;
import com.lbx.utils.AliyunSmsHelper;
import com.lbx.utils.RegexUtils;
import com.lbx.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.data.redis.connection.BitFieldSubCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.lbx.common.constant.RedisConstants.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    private final AliyunSmsHelper aliyunSmsHelper;
    private final StringRedisTemplate stringRedisTemplate;
    private final UserInfoService userInfoService;

    @Override
    public void code(String phone) {
        if(RegexUtils.isPhoneInvalid(phone)){
            throw new BusinessException("手机号格式错误");
        }
        aliyunSmsHelper.sendSmsCode(phone);
    }


    @Override
    public String login(UserQO userQO) {
        String phone=userQO.getPhone();
        if(RegexUtils.isPhoneInvalid(phone)){
            throw new BusinessException("手机号格式错误");
        }
        String code=userQO.getCode();
        String password=userQO.getPassword();
        User user = this.lambdaQuery().
                eq(User::getPhone, phone).
                one();

        if(StrUtil.isNotBlank(password)) {
            if(user==null){
                throw new BusinessException("该手机号尚未注册，请使用验证码登录");
            }
            String md5Password= DigestUtils.md5Hex(password);
            if(!md5Password.equals(user.getPassword())) {
                throw new BusinessException("密码输入错误，请重新输入");
            }
        } else{
            if(!aliyunSmsHelper.verifySmsCode(phone, code)){
                throw new BusinessException("验证码核验失败");
            }
            if(user==null){
                user =new User();
                user.setPhone(phone);
                user.setPassword(DigestUtils.md5Hex("123456"));
                user.setNickName("user_" + RandomUtil.randomNumbers(10));
                user.setIcon("/ratehub-bucket/edc059d8ae0c484c9625cc695ba0fbca.jpg");
                this.save(user);
            }
        }

        String userToken = LOGIN_USER_KEY + user.getId();
        String oldtoken = stringRedisTemplate.opsForValue().get(userToken);
        if(StrUtil.isNotBlank(oldtoken)){
            stringRedisTemplate.delete(LOGIN_TOKEN_KEY + oldtoken);
        }

        String token = IdUtil.fastSimpleUUID();
        UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
        stringRedisTemplate.opsForValue().set(LOGIN_TOKEN_KEY+token,
                JSONUtil.toJsonStr(userDTO),
                LOGIN_TOKEN_TTL,
                TimeUnit.MINUTES);
        stringRedisTemplate.opsForValue().set(userToken,
                token,
                LOGIN_USER_TTL,
                TimeUnit.MINUTES);
        return token;
    }

    @Override
    public void logout() {
        UserDTO user = UserHolder.getUser();
        if(user==null){
            throw new BusinessException("当前用户不存在");
        }
        String userkey=LOGIN_USER_KEY+user.getId();
        String token=stringRedisTemplate.opsForValue().get(userkey);

        stringRedisTemplate.delete(userkey);
        if(StrUtil.isNotBlank(token)){
            stringRedisTemplate.delete(LOGIN_TOKEN_KEY+token);
        }

    }

    @Override
    public void password(PasswordQO passwordQO) {
        UserDTO userDTO = UserHolder.getUser();
        if(userDTO==null){
            throw new BusinessException("用户尚未登录");
        }

        User user = this.getById(userDTO.getId());
        if(user==null){
            throw new BusinessException("用户不存在");
        }

        if (!DigestUtils.md5Hex(passwordQO.getOldPassword()).equals(user.getPassword())) {
            throw new BusinessException("原密码输入错误,请重新输入");
        }

        String md5Password = DigestUtils.md5Hex(passwordQO.getNewPassword());

        if(md5Password.equals(user.getPassword())){
            throw new BusinessException("新密码不能与原密码相同,请重新输入");
        }

        this.lambdaUpdate().
                set(User::getPassword,md5Password).
                eq(User::getId,user.getId()).
                update();

        String userkey=LOGIN_USER_KEY+user.getId();
        String token=stringRedisTemplate.opsForValue().get(userkey);

        stringRedisTemplate.delete(userkey);
        if(StrUtil.isNotBlank(token)){
            stringRedisTemplate.delete(LOGIN_TOKEN_KEY+token);
        }
    }

    @Override
    public void update(UserUpdateQO userUpdateQO) {
        UserDTO userDTO = UserHolder.getUser();
        User user = new User().
                setId(userDTO.getId()).
                setIcon(userUpdateQO.getIcon()).
                setNickName(userUpdateQO.getNickName());
        log.info("修改用户{}",user);
        Integer gender=0;
        if ("男".equals(userUpdateQO.getGender())) gender = 1;
        else if ("女".equals(userUpdateQO.getGender())) gender = 0;
        UserInfo userInfo = new UserInfo().
                setUserId(userDTO.getId()).
                setIntroduce(userUpdateQO.getIntroduce()).
                setCity(userUpdateQO.getCity()).
                setGender(gender).
                setBirthday(userUpdateQO.getBirthday());
        log.info("修改用户的详细信息{}",userInfo);
        this.updateById(user);
        userInfoService.saveOrUpdate(userInfo);

        String userkey=LOGIN_USER_KEY+userDTO.getId();
        String token=stringRedisTemplate.opsForValue().get(userkey);
        UserDTO newuserDTO=UserDTO.builder().
                id(userDTO.getId()).nickName(userUpdateQO.getNickName()).icon(userUpdateQO.getIcon()).build();
        stringRedisTemplate.opsForValue().set(LOGIN_TOKEN_KEY+token,JSONUtil.toJsonStr(newuserDTO),LOGIN_TOKEN_TTL,TimeUnit.MINUTES);
    }

    @Override
    public void sign() {
        Long userId = UserHolder.getUser().getId();
        LocalDateTime now = LocalDateTime.now();
        String key = "sign:"+userId + now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        int day = now.getDayOfMonth();
        Boolean isSign = stringRedisTemplate.opsForValue().setBit(key, day - 1, true);
        if(Boolean.TRUE.equals(isSign)){
            throw new BusinessException("您今天已经签到过了");
        }
    }

    @Override
    public Long total() {
        Long userId = UserHolder.getUser().getId();
        LocalDateTime now = LocalDateTime.now();
        String key = "sign:"+userId + now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        return stringRedisTemplate.execute((RedisCallback<Long>) connection ->
            connection.stringCommands().bitCount(key.getBytes())
        );
    }

    @Override
    public Long signCount() {
        Long userId = UserHolder.getUser().getId();
        LocalDateTime now = LocalDateTime.now();
        String key = "sign:"+userId + now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        int day = now.getDayOfMonth();
        List<Long> res = stringRedisTemplate.opsForValue().bitField(
                key,
                BitFieldSubCommands.create().get(BitFieldSubCommands.BitFieldType.unsigned(day)).valueAt(0)
        );
        if(res==null||res.isEmpty()){
            return 0L;
        }
        Long num=res.get(0);
        if(num==null || num==0){
            return 0L;
        }
        int count=0;
        // 如果今天没有签到，但也允许继续算昨天的连续签到天数
        if ((num & 1) == 0) {
            num >>>= 1;
        }
        while(true){
            if((num&1)==0){
                break;
            }else{
                count++;
            }
            num>>>=1;
        }
        return (long) count;
    }

    @Override
    public Boolean isSignToday() {
        Long userId = UserHolder.getUser().getId();
        LocalDateTime now = LocalDateTime.now();
        String key = "sign:"+userId + now.format(DateTimeFormatter.ofPattern(":yyyyMM"));
        int day = now.getDayOfMonth();
        Boolean isSign = stringRedisTemplate.opsForValue().getBit(key, day - 1);
        return Boolean.TRUE.equals(isSign);
    }
}