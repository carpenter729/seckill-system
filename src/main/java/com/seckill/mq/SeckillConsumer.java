package com.seckill.mq;
import com.seckill.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(topic = "seckill-topic", consumerGroup = "seckill-consumer-group")
public class SeckillConsumer implements RocketMQListener<SeckillMessage> {

    private final OrderService orderService;
    private final RedissonClient redissonClient;

    @Override
    public void onMessage(SeckillMessage message) {
        Long userId = message.getUserId();
        Long goodsId = message.getGoodsId();

        // Redisson分布式锁兜底，防止MQ重复消费导致并发写DB问题
        String lockKey = "lock:order:" + userId + ":" + goodsId;
        RLock lock = redissonClient.getLock(lockKey);

        try {
            // 尝试加锁，最多等待0秒(没拿到直接放弃说明在处理)，锁10秒后自动释放
            if (lock.tryLock(0, 10, TimeUnit.SECONDS)) {
                orderService.createOrderAndDeductStock(userId, goodsId);
            } else {
                log.warn("正在处理该用户的订单，忽略重复消息: {}", message);
            }
        } catch (InterruptedException e) {
            log.error("获取分布式锁异常", e);
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}