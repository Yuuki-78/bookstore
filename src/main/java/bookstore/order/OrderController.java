package bookstore.order;

import bookstore.catalog.Book;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.CartItem;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccount.UserAccountIdentifier;
import org.salespointframework.useraccount.UserAccountManagement;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller xử lý toàn bộ nghiệp vụ giỏ hàng, đặt hàng và theo dõi đơn hàng.
 * <p>
 * Phân chia chức năng theo hai vai trò:
 * <ul>
 *   <li><b>Khách hàng ({@code CUSTOMER}):</b> quản lý giỏ hàng (thêm, xóa sản phẩm), thực hiện thanh toán
 *       đặt hàng và xem lịch sử đơn hàng cá nhân.</li>
 *   <li><b>Quản trị viên ({@code BOSS}):</b> xem danh sách toàn bộ đơn hàng đã hoàn tất trong hệ thống.</li>
 * </ul>
 * Đối tượng giỏ hàng ({@link Cart}) của Salespoint được lưu giữ xuyên suốt phiên làm việc HTTP nhờ {@link SessionAttributes}.
 * </p>
 */
@Controller
@SessionAttributes("cart")
class OrderController {

	/** Giới hạn số lượng tối đa cho mỗi lần thêm một đầu sách vào giỏ hàng. */
	private static final int MAX_PER_ADD = 10;

	/** Dịch vụ quản lý vòng đời đơn hàng (tạo, thanh toán, hoàn tất, hủy đơn) của Salespoint. */
	private final OrderManagement<Order> orderManagement;

	/** Kho quản lý số lượng tồn kho dùng để kiểm tra khả năng đáp ứng khi thanh toán. */
	private final UniqueInventory<UniqueInventoryItem> inventory;

	/** Dịch vụ quản lý tài khoản dùng để tra cứu tên đăng nhập của khách hàng đặt đơn. */
	private final UserAccountManagement userAccounts;

	/**
	 * Khởi tạo {@code OrderController} với các dịch vụ quản lý đơn hàng, tồn kho và tài khoản.
	 *
	 * @param orderManagement Dịch vụ quản lý đơn hàng {@link OrderManagement} (không được phép {@code null}).
	 * @param inventory       Hệ thống quản lý tồn kho {@link UniqueInventory} (không được phép {@code null}).
	 * @param userAccounts    Dịch vụ quản lý tài khoản {@link UserAccountManagement} (không được phép {@code null}).
	 */
	OrderController(OrderManagement<Order> orderManagement, UniqueInventory<UniqueInventoryItem> inventory,
			UserAccountManagement userAccounts) {

		Assert.notNull(orderManagement, "OrderManagement must not be null!");
		Assert.notNull(inventory, "Inventory must not be null!");
		Assert.notNull(userAccounts, "UserAccountManagement must not be null!");

		this.orderManagement = orderManagement;
		this.inventory = inventory;
		this.userAccounts = userAccounts;
	}

	/**
	 * Khởi tạo một giỏ hàng ({@link Cart}) rỗng mới và lưu vào HTTP Session nếu chưa tồn tại.
	 *
	 * @return đối tượng {@link Cart} mới.
	 */
	@ModelAttribute("cart")
	Cart initializeCart() {
		return new Cart();
	}

	/**
	 * Hiển thị trang giỏ hàng hiện tại của khách hàng ({@code /cart}).
	 *
	 * @return tên template giao diện {@code "cart"}.
	 */
	@GetMapping("/cart")
	@PreAuthorize("hasRole('CUSTOMER')")
	String cart() {
		return "cart";
	}

	/**
	 * Thêm một đầu sách với số lượng chỉ định vào giỏ hàng ({@code POST /cart}).
	 * <p>
	 * Nếu số lượng gửi lên nằm ngoài khoảng hợp lệ ({@code <= 0} hoặc {@code > MAX_PER_ADD}),
	 * hệ thống tự động điều chỉnh về {@code 1} cuốn để đảm bảo an toàn dữ liệu phía máy chủ.
	 * </p>
	 *
	 * @param book     Đối tượng {@link Book} được tự động ánh xạ từ tham số {@code pid}.
	 * @param number   Số lượng sách khách hàng muốn thêm vào giỏ.
	 * @param cart     Giỏ hàng hiện tại trong session.
	 * @param redirect Đối tượng {@link RedirectAttributes} truyền thông báo thêm giỏ hàng thành công.
	 * @return chuỗi chuyển hướng quay lại trang chi tiết của cuốn sách vừa thêm.
	 */
	@PostMapping("/cart")
	@PreAuthorize("hasRole('CUSTOMER')")
	String addBook(@RequestParam("pid") Book book, @RequestParam("number") int number, @ModelAttribute Cart cart,
			RedirectAttributes redirect) {

		// Luôn kiểm tra lại ở phía server dù giao diện đã giới hạn ô nhập
		int amount = number <= 0 || number > MAX_PER_ADD ? 1 : number;

		cart.addOrUpdateItem(book, Quantity.of(amount));

		redirect.addFlashAttribute("success", "Đã thêm " + amount + " cuốn \"" + book.getName() + "\" vào giỏ hàng.");

		return "redirect:/books/" + book.getId();
	}

	/**
	 * Xóa một mục sản phẩm khỏi giỏ hàng theo mã định danh của mục đó ({@code POST /cart/remove}).
	 *
	 * @param itemId Mã định danh của {@link CartItem} trong giỏ hàng cần xóa.
	 * @param cart   Giỏ hàng hiện tại trong session.
	 * @return chuỗi chuyển hướng về lại trang giỏ hàng ({@code "redirect:/cart"}).
	 */
	@PostMapping("/cart/remove")
	@PreAuthorize("hasRole('CUSTOMER')")
	String removeItem(@RequestParam("itemId") String itemId, @ModelAttribute Cart cart) {

		cart.removeItem(itemId);

		return "redirect:/cart";
	}

	/**
	 * Xử lý thanh toán và đặt hàng từ giỏ hàng hiện tại ({@code POST /checkout}).
	 * <p>
	 * Quy trình thực hiện gồm các bước:
	 * <ol>
	 *   <li>Kiểm tra người dùng đã đăng nhập và giỏ hàng không rỗng.</li>
	 *   <li>Duyệt qua từng mục trong giỏ để xác minh số lượng tồn kho đủ đáp ứng; nếu thiếu sẽ báo lỗi và quay lại giỏ hàng.</li>
	 *   <li>Khởi tạo đơn hàng ({@link Order}) với phương thức thanh toán tiền mặt ({@link Cash#CASH}), chuyển toàn bộ
	 *       sản phẩm từ giỏ sang đơn hàng, xác nhận thanh toán và hoàn tất đơn (Salespoint tự động khấu trừ tồn kho).</li>
	 *   <li>Nếu xảy ra lỗi hoàn tất ({@link OrderCompletionFailure}), tự động hủy đơn và thông báo cho khách hàng.</li>
	 *   <li>Làm trống giỏ hàng và chuyển hướng sang trang lịch sử đơn hàng cá nhân ({@code /my-orders}).</li>
	 * </ol>
	 * </p>
	 *
	 * @param cart        Giỏ hàng hiện tại trong session.
	 * @param userAccount Tài khoản khách hàng đang đăng nhập (tiêm tự động qua {@code @LoggedIn}).
	 * @param redirect    Đối tượng {@link RedirectAttributes} truyền thông báo kết quả đặt hàng.
	 * @return chuỗi chuyển hướng tới {@code "/my-orders"} nếu thành công, hoặc {@code "/cart"} nếu thất bại.
	 */
	@PostMapping("/checkout")
	@PreAuthorize("hasRole('CUSTOMER')")
	String checkout(@ModelAttribute Cart cart, @LoggedIn Optional<UserAccount> userAccount,
			RedirectAttributes redirect) {

		if (userAccount.isEmpty() || cart.isEmpty()) {
			return "redirect:/cart";
		}

		// 1. Kiểm tra tồn kho trước khi tạo đơn để báo lỗi rõ ràng cho khách
		for (CartItem item : cart) {

			boolean enough = inventory.findByProductIdentifier(item.getProduct().getId()) //
					.map(stock -> stock.hasSufficientQuantity(item.getQuantity())) //
					.orElse(false);

			if (!enough) {
				redirect.addFlashAttribute("error",
						"Không đủ hàng trong kho cho \"" + item.getProductName() + "\". Vui lòng giảm số lượng.");
				return "redirect:/cart";
			}
		}

		// 2. Chuyển giỏ hàng thành đơn hàng, thanh toán (tiền mặt) rồi hoàn tất.
		// Khi đơn hoàn tất, Salespoint tự động trừ tồn kho.
		var order = new Order(userAccount.get().getId(), Cash.CASH);
		cart.addItemsTo(order);

		orderManagement.payOrder(order);

		try {
			orderManagement.completeOrder(order);
		} catch (OrderCompletionFailure e) {
			orderManagement.cancelOrder(order, "Không hoàn tất được đơn hàng: " + e.getMessage());
			redirect.addFlashAttribute("error", "Không thể hoàn tất đơn hàng, vui lòng thử lại.");
			return "redirect:/cart";
		}

		cart.clear();

		redirect.addFlashAttribute("success", "Đặt hàng thành công! Cảm ơn bạn đã mua sách.");

		return "redirect:/my-orders";
	}

	/**
	 * Hiển thị trang lịch sử các đơn hàng của khách hàng đang đăng nhập ({@code /my-orders}).
	 *
	 * @param userAccount Tài khoản khách hàng đang đăng nhập.
	 * @param model       Đối tượng {@link Model} truyền danh sách đơn hàng cá nhân ({@code orders}) sang view.
	 * @return tên template giao diện {@code "my-orders"}.
	 */
	@GetMapping("/my-orders")
	@PreAuthorize("hasRole('CUSTOMER')")
	String myOrders(@LoggedIn Optional<UserAccount> userAccount, Model model) {

		model.addAttribute("orders", userAccount //
				.map(account -> orderManagement.findBy(account).toList()) //
				.orElse(List.of()));

		return "my-orders";
	}

	/**
	 * Hiển thị trang quản lý toàn bộ đơn hàng đã hoàn tất dành cho quản trị viên ({@code /orders}).
	 * <p>
	 * Do đối tượng {@link Order} chỉ lưu định danh tài khoản ({@link UserAccountIdentifier}),
	 * phương thức này thực hiện ánh xạ thêm bản đồ {@code usernames} để hiển thị tên đăng nhập tương ứng trên giao diện.
	 * </p>
	 *
	 * @param model Đối tượng {@link Model} truyền danh sách đơn hàng hoàn tất ({@code ordersCompleted}) và bản đồ tên đăng nhập ({@code usernames}).
	 * @return tên template giao diện {@code "orders"}.
	 */
	@GetMapping("/orders")
	@PreAuthorize("hasRole('BOSS')")
	String orders(Model model) {

		var completed = orderManagement.findBy(OrderStatus.COMPLETED).toList();

		// Đơn hàng chỉ lưu định danh tài khoản, nên tra tên đăng nhập để hiển thị
		Map<UserAccountIdentifier, String> usernames = new HashMap<>();
		completed.forEach(order -> usernames.computeIfAbsent(order.getUserAccountIdentifier(),
				id -> userAccounts.get(id).map(UserAccount::getUsername).orElse("?")));

		model.addAttribute("ordersCompleted", completed);
		model.addAttribute("usernames", usernames);

		return "orders";
	}
}