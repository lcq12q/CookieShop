package xyz.lcq12q.payment;

/**
 * 支付网关接口（预留接口）。
 *
 * <p>定义系统与第三方支付平台交互的统一契约。当前商城仅提供
 * {@link MockPaymentGateway} 模拟实现；后续接入支付宝、微信支付时，
 * 只需新增对应的网关实现类（如 AlipayGateway / WechatGateway）并替换
 * PaymentServiceImpl 中持有的网关实例即可，业务层与页面均无需改动。</p>
 */
public interface PaymentGateway {

	/**
	 * 发起支付。
	 *
	 * @param request 支付请求（订单号、金额、支付方式、用户）
	 * @return 支付结果（是否成功、交易流水号、提示信息）
	 */
	PaymentResult pay(PaymentRequest request);
}
