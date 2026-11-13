package xyz.lcq12q.payment;

/**
 * 支付结果。支付网关返回的统一数据结构。
 */
public class PaymentResult {
	private boolean success;   // 是否支付成功
	private String tradeNo;    // 交易流水号（成功时由网关返回）
	private String message;    // 提示信息
	private int orderId;       // 订单 id（回传便于页面展示）
	private double amount;     // 支付金额（回传便于页面展示）

	public boolean isSuccess() {
		return success;
	}

	public void setSuccess(boolean success) {
		this.success = success;
	}

	public String getTradeNo() {
		return tradeNo;
	}

	public void setTradeNo(String tradeNo) {
		this.tradeNo = tradeNo;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public int getOrderId() {
		return orderId;
	}

	public void setOrderId(int orderId) {
		this.orderId = orderId;
	}

	public double getAmount() {
		return amount;
	}

	public void setAmount(double amount) {
		this.amount = amount;
	}
}
