package com.lbx.service;

import com.lbx.model.entity.Blog;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lbx.model.qo.BlogQO;
import com.lbx.model.vo.BlogOfMe;
import com.lbx.model.vo.BlogVO;
import com.lbx.model.vo.ScrollResult;
import com.lbx.model.vo.UserVO;

import java.util.List;

public interface BlogService extends IService<Blog> {

    List<BlogVO> hot(Integer current);

    void like(Integer id);

    List<UserVO> likes(Integer id);

    BlogVO blog(Integer id);

    void postBlog(BlogQO blogQO);

    List<BlogOfMe> me(Integer current);

    List<BlogOfMe> user(Integer current, Long id);

    Void delete(Integer id);

    ScrollResult queryBlogOfFollow(Long max, Integer offest);
}
