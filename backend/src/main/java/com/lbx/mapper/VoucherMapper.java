package com.lbx.mapper;

import com.lbx.model.entity.Voucher;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lbx.model.vo.VoucherVO;

import java.util.List;

public interface VoucherMapper extends BaseMapper<Voucher> {

    List<VoucherVO> listByShopId(Long shopId);
}
