package com.lbx.service.impl;

import com.lbx.model.entity.Voucher;
import com.lbx.mapper.VoucherMapper;
import com.lbx.model.vo.VoucherVO;
import com.lbx.service.VoucherService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VoucherServiceImpl extends ServiceImpl<VoucherMapper, Voucher> implements VoucherService {

    private final VoucherMapper voucherMapper;

    public VoucherServiceImpl(VoucherMapper voucherMapper) {
        this.voucherMapper = voucherMapper;
    }

    @Override
    public List<VoucherVO> listByShopId(Long shopId) {
        return voucherMapper.listByShopId(shopId);
    }
}
