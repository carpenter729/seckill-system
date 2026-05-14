package com.seckill.entity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

@Data
public class SeckillGoods {
    @TableId(type = IdType.AUTO)//id字段是自增主键
    private Long id;
    private String goodsName;
    private Integer stock;
}