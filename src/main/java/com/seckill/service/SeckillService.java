package com.seckill.service;
import com.seckill.vo.Result;
import com.seckill.mq.SeckillMessage;
import lombok.RequiredArgsConstructor;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import javax.annotation.PostConstruct;
import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class SeckillService {
    private final StringRedisTemplate stringRedisTemplate;
    private final RocketMQTemplate rocketMQTemplate;

    private DefaultRedisScript<Long> seckillScript;

    @PostConstruct
    public void init() {
        seckillScript = new DefaultRedisScript<>();
        seckillScript.setLocation(new ClassPathResource("seckill.lua"));
        seckillScript.setResultType(Long.class);
    }

    public Result<String> doSeckill(Long userId, Long goodsId) {
        String stockKey = "seckill:stock:" + goodsId;
        String usersKey = "seckill:users:" + goodsId;

        // 1. 执行 Lua 脚本，保证原子性
        Long res = stringRedisTemplate.execute(seckillScript,
                Arrays.asList(stockKey, usersKey),
                String.valueOf(userId));

        // 2. 判断结果
        if (res != null && res == -1) {
            return Result.error("您已参与过该活动");
        }
        if (res != null && res == 0) {
            return Result.error("手慢了，商品已被抢空");
        }

        // 3. 秒杀成功，异步发送 MQ 消息削峰
        SeckillMessage msg = new SeckillMessage(userId, goodsId);
        rocketMQTemplate.convertAndSend("seckill-topic", msg);

        return Result.success("抢购成功，排队出库中...");
    }
}