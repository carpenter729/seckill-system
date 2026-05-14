package com.seckill.controller;
import com.github.benmanes.caffeine.cache.Cache;
import com.google.common.util.concurrent.RateLimiter;
import com.seckill.entity.SeckillGoods;
import com.seckill.mapper.GoodsMapper;
import com.seckill.service.SeckillService;
import com.seckill.vo.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import javax.annotation.PostConstruct;

@RestController
@RequestMapping("/seckill")
@RequiredArgsConstructor
public class SeckillController {

    private final SeckillService seckillService;
    private final Cache<Long, SeckillGoods> goodsCache;
    private final GoodsMapper goodsMapper;
    private final StringRedisTemplate stringRedisTemplate;

    // Guava 令牌桶限流：限制单机最高 200 QPS
    private final RateLimiter rateLimiter = RateLimiter.create(200.0);

    /**
     * 测试用：预热库存数据到 Redis
     */
    @GetMapping("/init")
    public String initStock() {
        // 将商品ID=1的库存100存入Redis
        stringRedisTemplate.opsForValue().set("seckill:stock:1", "100");
        // 清理一下可能存在的旧的购买记录集
        stringRedisTemplate.delete("seckill:users:1");
        return "Redis库存预热成功!";
    }

    /**
     * 获取商品详情 (展示多级缓存)
     */
    @GetMapping("/goods/{id}")
    public Result<SeckillGoods> getGoodsInfo(@PathVariable Long id) {
        // 1. 查本地缓存 (Caffeine)
        SeckillGoods goods = goodsCache.getIfPresent(id);
        if (goods != null) {
            return Result.success(goods);
        }
        // 2. 缓存未命中，查数据库 (实战中这里中间还会加一层 Redis 缓存，这里为了简洁略过)
        goods = goodsMapper.selectById(id);
        if (goods != null) {
            goodsCache.put(id, goods); // 放入本地缓存
        }
        return Result.success(goods);
    }

    /**
     * 秒杀核心接口
     */
    @PostMapping("/{goodsId}")
    public Result<String> doSeckill(@PathVariable Long goodsId, @RequestParam Long userId) {
        // 1. 【限流降级】尝试获取令牌，非阻塞。拿不到说明流量超了，直接打回
        if (!rateLimiter.tryAcquire()) {
            return Result.error("当前活动太火爆，请稍后再试！");
        }

        // 2. 进入秒杀主逻辑
        return seckillService.doSeckill(userId, goodsId);
    }
}