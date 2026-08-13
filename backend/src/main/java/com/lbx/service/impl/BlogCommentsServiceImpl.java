package com.lbx.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lbx.model.entity.BlogComments;
import com.lbx.mapper.BlogCommentsMapper;
import com.lbx.model.qo.BlogCommentQO;
import com.lbx.model.vo.BlogCommentVO;
import com.lbx.service.BlogCommentsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lbx.utils.UserHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BlogCommentsServiceImpl extends ServiceImpl<BlogCommentsMapper, BlogComments> implements BlogCommentsService {


    @Override
    public void savebc(BlogCommentQO blogCommentQO) {
        Long userId = UserHolder.getUser().getId();
        BlogComments build = BlogComments.builder()
                .blogId(blogCommentQO.getBlogId())
                .content(blogCommentQO.getContent())
                .userId(userId)
                .build();
        this.save(build);
    }

    @Override
    public List<BlogCommentVO> findAll(Long blogId) {
        LambdaQueryWrapper<BlogComments> eq = new LambdaQueryWrapper<BlogComments>()
                .eq(BlogComments::getBlogId,blogId);

        return this.list(eq).stream()
                .map(blogComments -> BeanUtil.copyProperties(blogComments,BlogCommentVO.class))
                .collect(Collectors.toList());
    }
}
