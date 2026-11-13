package xyz.lcq12q.payment;

/**
 * 支付请求。封装一次支付调用所需的全部入参。
 */
public class PaymentRequest {
	private int orderId;      // 订单 id
	private double amount;    // 支付金额
	private int paytype;      // 支付方式 1:支付宝 2:微信支付
	private int userId;       // 发起支付的用户 id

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

	public int getPaytype() {
		return paytype;
	}

	public void setPaytype(int paytype) {
		this.paytype = paytype;
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}
}
