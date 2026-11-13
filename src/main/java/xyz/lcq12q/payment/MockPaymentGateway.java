package xyz.lcq12q.payment;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 模拟支付网关（预留接口的占位实现）。
 *
 * <p>不连接任何真实支付渠道，直接判定支付成功并生成一个模拟的交易流水号，
 * 用于本地开发、联调与演示。生产环境应替换为真实网关实现。</p>
 */
public class MockPaymentGateway implements PaymentGateway {

	private static final AtomicLong SEQ = new AtomicLong(0);

	@Override
	public PaymentResult pay(PaymentRequest request) {
		PaymentResult result = new PaymentResult();

		// 模拟网络耗时，让支付过程更真实
		try {
			Thread.sleep(300);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}

		// 模拟生成交易流水号：MOCK + 时间戳 + 自增序号
		String tradeNo = "MOCK"
				+ new SimpleDateFormat("yyyyMMddHHmmss").format(new Date())
				+ String.format("%04d", SEQ.incrementAndGet() % 10000);

		result.setSuccess(true);
		result.setTradeNo(tradeNo);
		result.setMessage("模拟支付成功");
		result.setOrderId(request.getOrderId());
		result.setAmount(request.getAmount());
		return result;
	}
}
