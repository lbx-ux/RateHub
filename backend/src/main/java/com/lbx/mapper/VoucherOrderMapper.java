package com.lbx.mapper;

import com.lbx.model.entity.VoucherOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lbx.model.vo.VoucherOrderVO;

import java.util.List;

public interface VoucherOrderMapper extends BaseMapper<VoucherOrder> {

    List<VoucherOrderVO> my(Long id);
}
