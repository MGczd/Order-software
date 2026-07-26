package com.fg.fgcoffee.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("bill")
public class Bill {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("seatid")
    private Integer seatid;

    @TableField("accounts_receivable")
    private BigDecimal accountsReceivable;

    @TableField("actual_revenue")
    private BigDecimal actualRevenue;

    @TableField("date")
    private LocalDateTime date;

    public Bill() {
    }

    public Bill(Integer id, Integer seatid, BigDecimal accountsReceivable, BigDecimal actualRevenue, LocalDateTime date) {
        this.id = id;
        this.seatid = seatid;
        this.accountsReceivable = accountsReceivable;
        this.actualRevenue = actualRevenue;
        this.date = date;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getSeatid() {
        return seatid;
    }

    public void setSeatid(Integer seatid) {
        this.seatid = seatid;
    }

    public BigDecimal getAccountsReceivable() {
        return accountsReceivable;
    }

    public void setAccountsReceivable(BigDecimal accountsReceivable) {
        this.accountsReceivable = accountsReceivable;
    }

    public BigDecimal getActualRevenue() {
        return actualRevenue;
    }

    public void setActualRevenue(BigDecimal actualRevenue) {
        this.actualRevenue = actualRevenue;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}
