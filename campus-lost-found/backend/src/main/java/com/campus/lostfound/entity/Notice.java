package com.campus.lostfound.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notices", indexes = @Index(name = "idx_notice_recipient", columnList = "recipient"))
public class Notice {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public Long recipient;
    public Long actor;
    public Long itemId;
    public Long claimId;
    @Column(length = 1000)
    public String message;
    public LocalDateTime createdAt = LocalDateTime.now();
    public boolean seen;
}
