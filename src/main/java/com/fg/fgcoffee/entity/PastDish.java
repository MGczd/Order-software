package com.fg.fgcoffee.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;

@TableName("pastdish")
public class PastDish {

    @TableId(type = IdType.AUTO)
    private Integer id;

    @TableField("orderid")
    private String orderid;

    @TableField("bill_id")
    private Integer billId;

    @TableField("seatid")
    private Integer seatid;

    @TableField("dishid")
    private Integer dishid;

    @TableField("dishprice")
    private BigDecimal dishprice;

    @TableField("dishsum")
    private Integer dishsum;

    @TableField("comment")
    private String comment;

    public PastDish() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getOrderid() {
        return orderid;
    }

    public void setOrderid(String orderid) {
        this.orderid = orderid;
    }

    public Integer getBillId() {
        return billId;
    }

    public void setBillId(Integer billId) {
        this.billId = billId;
    }

    public Integer getSeatid() {
        return seatid;
    }

    public void setSeatid(Integer seatid) {
        this.seatid = seatid;
    }

    public Integer getDishid() {
        return dishid;
    }

    public void setDishid(Integer dishid) {
        this.dishid = dishid;
    }

    public BigDecimal getDishprice() {
        return dishprice;
    }

    public void setDishprice(BigDecimal dishprice) {
        this.dishprice = dishprice;
    }

    public Integer getDishsum() {
        return dishsum;
    }

    public void setDishsum(Integer dishsum) {
        this.dishsum = dishsum;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
