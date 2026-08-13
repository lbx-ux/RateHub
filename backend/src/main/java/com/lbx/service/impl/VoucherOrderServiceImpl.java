package com.lbx.service.impl;

import com.lbx.common.exception.BusinessException;
import com.lbx.mapper.VoucherMapper;
import com.lbx.model.dto.UserDTO;
import com.lbx.model.entity.Voucher;
import com.lbx.model.entity.VoucherOrder;
import com.lbx.mapper.VoucherOrderMapper;
import com.lbx.model.vo.VoucherOrderVO;
import com.lbx.service.VoucherOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lbx.utils.UserHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VoucherOrderServiceImpl extends ServiceImpl<VoucherOrderMapper, VoucherOrder> implements VoucherOrderService {
    private final VoucherMapper voucherMapper;
    private final VoucherOrderMapper voucherOrderMapper;


    @Override
    public Long normal(Long id) {
        Voucher voucher = voucherMapper.selectById(id);
        if(voucher == null){
            throw new BusinessException("优惠卷不存在");
        }
        if(voucher.getType() != null && voucher.getType() != 0){
            throw new BusinessException("该优惠券非普通代金券，请前往对应入口购买！");
        }
        UserDTO userDTO = UserHolder.getUser();
        if(userDTO == null){
            throw new BusinessException("请先登录");
        }
        VoucherOrder voucherOrder = VoucherOrder.builder()
                .voucherId(voucher.getId())
                .userId(userDTO.getId())
                .build();
        this.save(voucherOrder);
        return voucherOrder.getId();
    }

    @Override
    public List<VoucherOrderVO> my() {
        UserDTO userDTO = UserHolder.getUser();
        if(userDTO==null){
            throw new BusinessException("请先登录");
        }
        List<VoucherOrderVO> list=voucherOrderMapper.my(userDTO.getId());
        return list;
    }
}
