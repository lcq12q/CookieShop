package xyz.lcq12q.bean;

public class OrderItem {
	private int id;
	private double price;       // 单价
	private int amount;         // 数量
//	private String goodsName;   // 商品名称
	private Goods goods;        // 商品对象 1对1
	private Order order;        // 订单对象 1对多

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public int getAmount() {
		return amount;
	}

	public void setAmount(int amount) {
		this.amount = amount;
	}

	public Goods getGoods() {
		return goods;
	}

	public void setGoods(Goods goods) {
		this.goods = goods;
	}

	public Order getOrder() {
		return order;
	}

	public void setOrder(Order order) {
		this.order = order;
	}

	/**
	 * 格式化后的单价（两位小数）。
	 * 项目里 fmt 标签库的 pattern 属性不生效，故在 bean 层格式化。
	 */
	public String getPriceText() {
		return String.format("%.2f", price);
	}

	/**
	 * 订单项小计 = 单价 × 数量。
	 */
	public double getSubtotal() {
		return price * amount;
	}

	/**
	 * 格式化后的小计金额（两位小数）。
	 */
	public String getSubtotalText() {
		return String.format("%.2f", getSubtotal());
	}

	@Override
	public String toString() {
		return "OrderItem{" +
				"id=" + id +
				", price=" + price +
				", amount=" + amount +
				", goods=" + goods +
				", order=" + order +
				'}';
	}
}
