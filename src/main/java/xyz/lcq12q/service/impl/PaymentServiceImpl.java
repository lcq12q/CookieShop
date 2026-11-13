package xyz.lcq12q.service.impl;

import xyz.lcq12q.bean.Order;
import xyz.lcq12q.dao.IOrderDao;
import xyz.lcq12q.dao.impl.OrderDaoImpl;
import xyz.lcq12q.payment.MockPaymentGateway;
import xyz.lcq12q.payment.PaymentGateway;
import xyz.lcq12q.payment.PaymentRequest;
import xyz.lcq12q.payment.PaymentResult;
import xyz.lcq12q.service.IPaymentService;

/**
 * 支付业务实现。
 *
 * <p>流程：校验订单存在 → 校验订单归属当前用户 → 仅未付款订单可支付 →
 * 调用支付网关（当前为模拟网关）→ 支付成功则把订单状态置为「已付款」。</p>
 *
 * <p>预留接入点：{@code gateway} 字段当前为 {@link MockPaymentGateway}。
 * 接入真实支付时，仅把此字段替换为具体网关实现（如 new AlipayGateway()），
 * 其余逻辑与页面均无需改动。</p>
 */
public class PaymentServiceImpl implements IPaymentService {

	private IOrderDao orderDao = new OrderDaoImpl();

	/** 当前使用的支付网关（预留接口点，可替换为真实网关实现）。 */
	private PaymentGateway gateway = new MockPaymentGateway();

	@Override
	public PaymentResult pay(int orderId, int paytype, int userId) {
		PaymentResult result = new PaymentResult();

		// 1. 订单必须存在
		Order order = orderDao.getOrderById(orderId);
		if (order == null) {
			result.setSuccess(false);
			result.setMessage("订单不存在");
			return result;
		}
		// 2. 校验订单归属当前用户
		if (order.getUser() == null || order.getUser().getId() != userId) {
			result.setSuccess(false);
			result.setMessage("无权操作该订单");
			return result;
		}
		// 3. 仅未付款订单可支付，避免重复支付
		if (order.getStatus() != 1) {
			result.setSuccess(false);
			result.setMessage("订单状态不可支付（已支付或已发货）");
			return result;
		}

		// 4. 调用支付网关（当前为模拟网关）
		PaymentRequest req = new PaymentRequest();
		req.setOrderId(orderId);
		req.setAmount(order.getTotal());
		req.setPaytype(paytype);
		req.setUserId(userId);
		PaymentResult gwResult = gateway.pay(req);

		// 5. 支付成功则更新订单状态为「已付款」
		if (gwResult.isSuccess()) {
			int rows = orderDao.updateOrderStatus(orderId, 2, paytype, userId);
			if (rows > 0) {
				result.setSuccess(true);
				result.setTradeNo(gwResult.getTradeNo());
				result.setMessage("支付成功");
				result.setOrderId(orderId);
				result.setAmount(order.getTotal());
			} else {
				result.setSuccess(false);
				result.setMessage("更新订单状态失败，请联系客服");
			}
		} else {
			result.setSuccess(false);
			result.setMessage(gwResult.getMessage());
		}
		return result;
	}
}
