package com.ruoyi.system.domain;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author 支付宝支付实体
 * @date 2023/05/10
 */
@ApiModel(description = "支付宝支付实体")
public class PaymentModel {

    /**
     * 订单ID
     */
    @ApiModelProperty("订单ID")
    private Long orderId;

    /**
     * 付款金额
     */
    @ApiModelProperty("付款金额")
    private String totalAmount;

    /**
     * 支付方式： 1微信 2支付宝
     */
    @ApiModelProperty("支付方式： 1微信 2支付宝")
    private Integer paymentMethod;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(String totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(Integer paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
