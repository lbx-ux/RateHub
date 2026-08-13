package com.lbx.service;

import com.lbx.model.entity.SeckillVoucher;
import com.baomidou.mybatisplus.extension.service.IService;

public interface SeckillVoucherService extends IService<SeckillVoucher> {

    Long seckill(Long id);
}
