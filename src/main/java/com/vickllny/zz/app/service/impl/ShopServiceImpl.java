package com.vickllny.zz.app.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vickllny.zz.app.domain.Shop;
import com.vickllny.zz.app.mapper.ShopMapper;
import com.vickllny.zz.app.service.IShopService;
import org.springframework.stereotype.Service;

@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements IShopService {

    @Override
    public Shop findByIdAndOwnerUserId(Long shopId, Long ownerUserId) {
        return getOne(new LambdaQueryWrapper<Shop>()
                .eq(Shop::getId, shopId)
                .eq(Shop::getOwnerUserId, ownerUserId)
                .last("limit 1"), false);
    }
}
