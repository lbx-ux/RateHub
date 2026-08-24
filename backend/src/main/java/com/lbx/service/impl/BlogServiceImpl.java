package com.lbx.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lbx.common.exception.BusinessException;
import com.lbx.mapper.FollowMapper;
import com.lbx.mapper.UserMapper;
import com.lbx.model.entity.Blog;
import com.lbx.mapper.BlogMapper;
import com.lbx.model.entity.Follow;
import com.lbx.model.entity.User;
import com.lbx.model.qo.BlogQO;
import com.lbx.model.vo.BlogOfMe;
import com.lbx.model.vo.BlogVO;
import com.lbx.model.vo.ScrollResult;
import com.lbx.model.vo.UserVO;
import com.lbx.service.BlogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lbx.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.lbx.common.constant.RedisConstants.BLOG_LIKE_KEY;
import static com.lbx.common.constant.SystemConstants.DEFAULT_PAGE_SIZE;

@Service
@RequiredArgsConstructor
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog> implements BlogService {
    private final StringRedisTemplate stringRedisTemplate;
    private final UserMapper userMapper;
    private final FollowMapper followMapper;
    private final BlogMapper blogMapper;

    @Override
    public List<BlogVO> hot(Integer current) {
        Page<Blog> page = new Page<>(current, 6);
        page.addOrder(OrderItem.desc("liked"));
        Page<Blog> resultPage = this.page(page, null);

        return buildBlogVOList(resultPage.getRecords());
    }

    @Override
    public void like(Integer id) {
        String key = BLOG_LIKE_KEY + id;
        Long userId = UserHolder.getUser().getId();
        Double score = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        if (score == null) {
            boolean update = this.lambdaUpdate()
                    .setSql("liked=liked+1")
                    .eq(Blog::getId, id)
                    .update();
            if (update) {
                stringRedisTemplate.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
            }
        } else {
            boolean update = this.lambdaUpdate()
                    .setSql("liked=liked-1")
                    .eq(Blog::getId, id)
                    .update();
            if (update) {
                stringRedisTemplate.opsForZSet().remove(key, userId.toString());
            }
        }
    }

    @Override
    public List<UserVO> likes(Integer id) {
        String key = BLOG_LIKE_KEY + id;
        Set<String> range = stringRedisTemplate.opsForZSet().range(key, 0, 4);
        if (range == null || range.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> ids = range.stream().map(Long::valueOf).collect(Collectors.toList());
        List<User> users = userMapper.selectBatchIds(ids);
        Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, user -> user));
        return ids.stream()
                .map(userMap::get)
                .filter(Objects::nonNull)
                .map(user -> BeanUtil.copyProperties(user, UserVO.class))
                .collect(Collectors.toList());
    }

    @Override
    public BlogVO blog(Integer id) {
        Blog blog = this.getById(id);
        if (blog == null) {
            throw new BusinessException("当前博客不存在");
        }
        BlogVO blogVO = BeanUtil.copyProperties(blog, BlogVO.class);
        User user = userMapper.selectById(blog.getUserId());
        if (user != null) {
            blogVO.setName(user.getNickName());
            blogVO.setIcon(user.getIcon());
        }
        var currentUser = UserHolder.getUser();
        if (currentUser != null) {
            Double score = stringRedisTemplate.opsForZSet().score(BLOG_LIKE_KEY + id, currentUser.getId().toString());
            blogVO.setIsLike(score != null);
        } else {
            blogVO.setIsLike(false);
        }
        return blogVO;
    }

    @Override
    public void postBlog(BlogQO blogQO) {
        Long userId = UserHolder.getUser().getId();
        Blog blog = BeanUtil.copyProperties(blogQO, Blog.class);
        blog.setUserId(userId);
        blog.setLiked(0);
        blog.setComments(0);
        this.save(blog);

        LambdaQueryWrapper<Follow> eq = new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowUserId, userId);
        List<Follow> follows = followMapper.selectList(eq);
        if (follows == null || follows.isEmpty()) {
            return;
        }
        List<Long> ids = follows.stream()
                .map(Follow::getUserId)
                .toList();
        for (Long id : ids) {
            String key = "feed:blog:" + id;
            stringRedisTemplate.opsForZSet().add(key, blog.getId().toString(), System.currentTimeMillis());
        }
    }

    @Override
    public List<BlogOfMe> me(Integer current) {
        Page<Blog> page = new Page<>(current, DEFAULT_PAGE_SIZE);
        Long userId = UserHolder.getUser().getId();
        LambdaQueryWrapper<Blog> eq = new LambdaQueryWrapper<Blog>()
                .eq(Blog::getUserId, userId);
        Page<Blog> blogPage = this.page(page, eq);

        return blogPage.getRecords().stream()
                .map(blog -> BeanUtil.copyProperties(blog, BlogOfMe.class))
                .collect(Collectors.toList());
    }

    @Override
    public List<BlogOfMe> user(Integer current, Long id) {
        Page<Blog> page = new Page<>(current, DEFAULT_PAGE_SIZE);
        LambdaQueryWrapper<Blog> eq = new LambdaQueryWrapper<Blog>()
                .eq(Blog::getUserId, id);
        Page<Blog> blogPage = this.page(page, eq);

        return blogPage.getRecords().stream()
                .map(blog -> BeanUtil.copyProperties(blog, BlogOfMe.class))
                .collect(Collectors.toList());
    }

    @Override
    public Void delete(Integer id) {
        Long userId = UserHolder.getUser().getId();
        LambdaUpdateWrapper<Blog> eq = new LambdaUpdateWrapper<Blog>()
                .eq(Blog::getUserId, userId)
                .eq(Blog::getId, id);
        this.remove(eq);
        stringRedisTemplate.delete(BLOG_LIKE_KEY + id);

        LambdaQueryWrapper<Follow> eq1 = new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowUserId, userId);
        List<Follow> follows = followMapper.selectList(eq1);
        if (follows == null || follows.isEmpty()) {
            return null;
        }
        List<Long> ids = follows.stream()
                .map(Follow::getUserId)
                .toList();
        for (Long userid : ids) {
            String key = "feed:blog:" + userid;
            stringRedisTemplate.opsForZSet().remove(key, id.toString());
        }
        return null;
    }

    @Override
    public ScrollResult queryBlogOfFollow(Long max, Integer offset) {
        Long userId = UserHolder.getUser().getId();
        String key = "feed:blog:" + userId;
        Set<ZSetOperations.TypedTuple<String>> typedTuples = stringRedisTemplate.opsForZSet().
                reverseRangeByScoreWithScores(key, 0, max, offset, 3);
        if (typedTuples == null || typedTuples.isEmpty()) {
            return null;
        }
        List<Long> ids = new ArrayList<>(typedTuples.size());
        long minTime = 0;
        int os = 1;
        for (ZSetOperations.TypedTuple<String> tuple : typedTuples) {
            String blogId = tuple.getValue();
            ids.add(Long.valueOf(blogId));
            long time = tuple.getScore().longValue();
            if (time == minTime) {
                os++;
            } else {
                minTime = time;
                os = 1;
            }
        }
        List<Blog> unsortedBlogs = blogMapper.selectBatchIds(ids);
        Map<Long, Blog> blogMap = unsortedBlogs.stream()
                .collect(Collectors.toMap(Blog::getId, blog -> blog));
        List<Blog> blogs = ids.stream()
                .map(blogMap::get)
                .filter(Objects::nonNull)
                .toList();
        List<BlogVO> blogVOList = buildBlogVOList(blogs);
        ScrollResult scrollResult = ScrollResult.builder()
                .list(blogVOList)
                .minTime(minTime)
                .offset(os)
                .build();
        return scrollResult;
    }

    private List<BlogVO> buildBlogVOList(List<Blog> blogs) {
        if (blogs == null || blogs.isEmpty()) {
            return Collections.emptyList();
        }
        List<BlogVO> blogVOList = blogs.stream()
                .map(blog -> BeanUtil.copyProperties(blog, BlogVO.class))
                .collect(Collectors.toList());

        // 1. 批量查询用户信息并填充 name, icon
        Set<Long> userIds = blogVOList.stream()
                .map(BlogVO::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);
            Map<Long, User> userMap = users.stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
            blogVOList.forEach(vo -> {
                User user = userMap.get(vo.getUserId());
                if (user != null) {
                    vo.setName(user.getNickName());
                    vo.setIcon(user.getIcon());
                }
            });
        }

        // 2. 检查当前登录用户是否已点赞
        var currentUser = UserHolder.getUser();
        if (currentUser != null) {
            Long currentUserId = currentUser.getId();
            for (BlogVO vo : blogVOList) {
                String key = BLOG_LIKE_KEY + vo.getId();
                Double score = stringRedisTemplate.opsForZSet().score(key, currentUserId.toString());
                vo.setIsLike(score != null);
            }
        } else {
            blogVOList.forEach(vo -> vo.setIsLike(false));
        }

        return blogVOList;
    }


}
