package com.lbx.service;

import com.lbx.model.entity.Voucher;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lbx.model.vo.VoucherVO;

import java.util.List;

public interface VoucherService extends IService<Voucher> {
    List<VoucherVO> listByShopId(Long shopId);
}
