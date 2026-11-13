package xyz.lcq12q.service;

import xyz.lcq12q.payment.PaymentResult;

/**
 * 支付业务接口。
 */
public interface IPaymentService {

	/**
	 * 对指定订单发起支付。
	 *
	 * @param orderId 订单 id
	 * @param paytype 支付方式（1:支付宝 2:微信支付）
	 * @param userId  当前登录用户 id（用于校验订单归属）
	 * @return 支付结果
	 */
	PaymentResult pay(int orderId, int paytype, int userId);
}
