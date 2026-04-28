package com.vickllny.zz.app.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vickllny.zz.app.domain.Shop;

public interface IShopService extends IService<Shop> {

    Shop findByIdAndOwnerUserId(Long shopId, Long ownerUserId);
}
