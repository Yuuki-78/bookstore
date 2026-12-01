package bookstore.order;

import static org.assertj.core.api.Assertions.*;

import bookstore.catalog.Book;
import bookstore.catalog.BookCatalog;

import org.junit.jupiter.api.Test;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lớp kiểm thử tích hợp (Integration Test) cho luồng nghiệp vụ cốt lõi của đơn hàng và tồn kho.
 * <p>
 * Xác minh sự phối hợp tự động giữa mô-đun quản lý đơn hàng ({@link OrderManagement}) và
 * mô-đun kho hàng ({@link UniqueInventory}) của framework Salespoint:
 * <ul>
 *   <li>Hoàn tất đơn hàng hợp lệ sẽ tự động khấu trừ đúng số lượng tồn kho tương ứng.</li>
 *   <li>Đơn hàng có số lượng vượt quá tồn kho hiện tại sẽ phát sinh lỗi {@link OrderCompletionFailure}.</li>
 * </ul>
 * Annotation {@code @Transactional} đảm bảo mọi thay đổi dữ liệu sẽ được hoàn tác (rollback) sau mỗi test case.
 * </p>
 */
@SpringBootTest
@Transactional
class OrderFlowIntegrationTests {

	/** Kho lưu trữ danh mục đầu sách. */
	@Autowired BookCatalog catalog;

	/** Hệ thống quản lý số lượng tồn kho của Salespoint. */
	@Autowired UniqueInventory<UniqueInventoryItem> inventory;

	/** Dịch vụ quản lý vòng đời đơn hàng của Salespoint. */
	@Autowired OrderManagement<Order> orders;

	/** Dịch vụ quản lý tài khoản người dùng của Salespoint. */
	@Autowired UserAccountManagement users;

	/**
	 * Kiểm tra kịch bản đặt mua và hoàn tất đơn hàng thành công.
	 * <p>
	 * Tạo đơn hàng mua 2 cuốn sách cho tài khoản mẫu {@code "alice"}, tiến hành thanh toán
	 * và hoàn tất đơn. Sau đó xác nhận số lượng tồn kho giảm đi đúng 2 cuốn và đơn hàng
	 * chuyển sang trạng thái {@link OrderStatus#COMPLETED}.
	 * </p>
	 */
	@Test
	void completingAnOrderReducesStock() {

		Book book = catalog.findAll().iterator().next();
		int before = stockOf(book);

		var customer = users.findByUsername("alice").orElseThrow();
		var order = new Order(customer.getId(), Cash.CASH);
		order.addOrderLine(book, Quantity.of(2));

		orders.payOrder(order);
		orders.completeOrder(order);

		assertThat(stockOf(book)).isEqualTo(before - 2);
		assertThat(orders.findBy(OrderStatus.COMPLETED)).contains(order);
	}

	/**
	 * Kiểm tra kịch bản đặt mua với số lượng vượt quá lượng hàng hiện có trong kho.
	 * <p>
	 * Tạo đơn hàng cho tài khoản {@code "bob"} với số lượng lớn hơn tồn kho hiện tại 1 đơn vị
	 * ({@code before + 1}), tiến hành thanh toán và xác nhận khi gọi {@link OrderManagement#completeOrder(Order)}
	 * hệ thống sẽ ném ra ngoại lệ {@link OrderCompletionFailure}.
	 * </p>
	 */
	@Test
	void orderExceedingStockCannotBeCompleted() {

		Book book = catalog.findAll().iterator().next();
		int before = stockOf(book);

		var customer = users.findByUsername("bob").orElseThrow();
		var order = new Order(customer.getId(), Cash.CASH);
		order.addOrderLine(book, Quantity.of(before + 1));

		orders.payOrder(order);

		assertThatExceptionOfType(OrderCompletionFailure.class) //
				.isThrownBy(() -> orders.completeOrder(order));
	}

	/**
	 * Phương thức trợ giúp lấy số lượng tồn kho hiện tại (dạng số nguyên) của một đầu sách cụ thể.
	 *
	 * @param book Đầu sách {@link Book} cần kiểm tra tồn kho.
	 * @return số lượng cuốn sách hiện còn trong kho.
	 */
	private int stockOf(Book book) {
		return inventory.findByProduct(book).orElseThrow().getQuantity().getAmount().intValue();
	}
}