package com.example.seckill.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "product")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Integer stock;

    @Column(nullable = false)
    private Long price;

    @Column(name = "seckill_price", nullable = false)
    private Long seckillPrice;

    @Column(name = "seckill_start_time")
    private Long seckillStartTime;

    @Column(name = "seckill_end_time")
    private Long seckillEndTime;

    @Column(nullable = false)
    private Boolean active = true;
}