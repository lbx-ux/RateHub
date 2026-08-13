package com.lbx.service;

import com.lbx.model.entity.BlogComments;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lbx.model.qo.BlogCommentQO;
import com.lbx.model.vo.BlogCommentVO;

import java.util.List;

public interface BlogCommentsService extends IService<BlogComments> {

    void savebc(BlogCommentQO blogCommentQO);

    List<BlogCommentVO> findAll(Long blogId);
}
