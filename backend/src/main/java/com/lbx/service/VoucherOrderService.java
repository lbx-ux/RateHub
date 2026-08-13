package com.lbx.service;

import com.lbx.model.entity.VoucherOrder;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lbx.model.vo.VoucherOrderVO;

import java.util.List;

public interface VoucherOrderService extends IService<VoucherOrder> {

    Long normal(Long id);

    List<VoucherOrderVO> my();
}
