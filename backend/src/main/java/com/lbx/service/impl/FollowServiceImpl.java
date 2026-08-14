package com.lbx.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lbx.mapper.UserMapper;
import com.lbx.model.entity.Follow;
import com.lbx.mapper.FollowMapper;
import com.lbx.model.entity.User;
import com.lbx.model.vo.UserVO;
import com.lbx.service.FollowService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lbx.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements FollowService {
    private final StringRedisTemplate stringRedisTemplate;
    private final UserMapper userMapper;

    @Override
    public void follow(Long followUserId, Boolean isFollow) {
        Long userId = UserHolder.getUser().getId();
        String key = "follow:" + userId;
        if(BooleanUtils.isTrue(isFollow)){
            LambdaQueryWrapper<Follow> eq = new LambdaQueryWrapper<Follow>()
                    .eq(Follow::getFollowUserId, followUserId)
                    .eq(Follow::getUserId, userId);
            Follow one = this.getOne(eq);
            if(one==null){
                Follow follow = new Follow();
                follow.setFollowUserId(followUserId);
                follow.setUserId(userId);
                boolean save = this.save(follow);
                if(save){
                    stringRedisTemplate.opsForSet().add(key,followUserId.toString());
                }
            }
        }else{
            LambdaQueryWrapper<Follow> eq = new LambdaQueryWrapper<Follow>()
                    .eq(Follow::getFollowUserId, followUserId)
                    .eq(Follow::getUserId, userId);
            boolean remove = this.remove(eq);
            if(remove){
                stringRedisTemplate.opsForSet().remove(key,followUserId.toString());
            }
        }
    }

    @Override
    public Boolean isFollow(Long followUserId) {
        Long userId = UserHolder.getUser().getId();
        String key = "follow:" + userId;
        return stringRedisTemplate.opsForSet().isMember(key, followUserId.toString());
    }

    @Override
    public List<UserVO> queryFollow() {
        Long userId = UserHolder.getUser().getId();
        List<Follow> list = this.lambdaQuery()
                .eq(Follow::getUserId, userId)
                .list();
        return getUsers(list);
    }

    @Override
    public List<UserVO> queryFan() {
        Long UserId = UserHolder.getUser().getId();
        List<Follow> list = this.lambdaQuery()
                .eq(Follow::getFollowUserId, UserId)
                .list();
        if(list==null|| list.isEmpty()){
            return Collections.emptyList();
        }
        List<Long> userId = list.stream()
                .map(Follow::getUserId)
                .toList();
        List<User> users = userMapper.selectBatchIds(userId);
        return BeanUtil.copyToList(users, UserVO.class);
    }

    @Override
    public List<UserVO> queryCommon(Long id) {
        Long userId = UserHolder.getUser().getId();
        String key1 = "follow:" + userId;
        String key2 = "follow:" + id;
        Set<String> users = stringRedisTemplate.opsForSet().intersect(key1, key2);
        if(users==null||users.isEmpty()){
            return Collections.emptyList();
        }
        List<String> list = users.stream().toList();
        List<User> users1 = userMapper.selectBatchIds(list);
        return BeanUtil.copyToList(users1, UserVO.class);
    }

    public List<UserVO> getUsers(List<Follow> list){
        if(list==null|| list.isEmpty()){
            return Collections.emptyList();
        }
        List<Long> userId = list.stream()
                .map(Follow::getFollowUserId)
                .toList();
        List<User> users = userMapper.selectBatchIds(userId);
        return BeanUtil.copyToList(users, UserVO.class);
    }
}
