package com.seckill.service;
import com.seckill.entity.SeckillOrder;
import com.seckill.mapper.GoodsMapper;
import com.seckill.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    private final GoodsMapper goodsMapper;
    private final OrderMapper orderMapper;

    @Transactional(rollbackFor = Exception.class)
    public void createOrderAndDeductStock(Long userId, Long goodsId) {
        try {
            // 1. 扣减数据库库存 (利用行锁和 stock > 0 防止超卖)
            int res = goodsMapper.deductStock(goodsId);
            if (res > 0) {
                // 2. 创建订单
                SeckillOrder order = new SeckillOrder();
                order.setUserId(userId);
                order.setGoodsId(goodsId);
                order.setStatus(1);
                orderMapper.insert(order);
                log.info("用户[{}]秒杀商品[{}]成功，订单已落库", userId, goodsId);
            }
        } catch (DuplicateKeyException e) {
            log.warn("用户[{}]重复下单，已被唯一索引拦截", userId);
        }
    }
}