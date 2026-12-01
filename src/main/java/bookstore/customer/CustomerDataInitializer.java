package bookstore.customer;

import java.util.List;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.UserAccountManagement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

/**
 * Thành phần khởi tạo dữ liệu người dùng và khách hàng mẫu khi ứng dụng khởi động.
 * <p>
 * Lớp này triển khai {@link DataInitializer} của framework Salespoint và được đánh dấu
 * {@code @Order(10)} để đảm bảo chạy sớm nhất, tạo sẵn tài khoản quản trị viên
 * ({@code admin / admin123}) cùng hai tài khoản khách hàng mẫu ({@code alice} và {@code bob})
 * trước khi các dữ liệu khác (như danh mục sách, tồn kho) được nạp.
 * </p>
 */
@Component
@Order(10)
class CustomerDataInitializer implements DataInitializer {

	/** Đối tượng ghi nhật ký (log) phục vụ theo dõi quá trình khởi tạo tài khoản mẫu. */
	private static final Logger LOG = LoggerFactory.getLogger(CustomerDataInitializer.class);

	/** Dịch vụ quản lý tài khoản xác thực của framework Salespoint. */
	private final UserAccountManagement userAccountManagement;

	/** Dịch vụ nghiệp vụ quản lý hồ sơ khách hàng của ứng dụng. */
	private final CustomerManagement customerManagement;

	/**
	 * Khởi tạo {@code CustomerDataInitializer} với các dịch vụ quản lý tài khoản và khách hàng.
	 *
	 * @param userAccountManagement Dịch vụ quản lý tài khoản Salespoint (không được phép {@code null}).
	 * @param customerManagement    Dịch vụ quản lý khách hàng (không được phép {@code null}).
	 */
	CustomerDataInitializer(UserAccountManagement userAccountManagement, CustomerManagement customerManagement) {

		Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
		Assert.notNull(customerManagement, "CustomerManagement must not be null!");

		this.userAccountManagement = userAccountManagement;
		this.customerManagement = customerManagement;
	}

	/**
	 * Thực thi quá trình tạo tài khoản quản trị viên và danh sách khách hàng mặc định.
	 * <p>
	 * Phương thức sẽ kiểm tra trước xem tài khoản {@code admin} đã tồn tại trong cơ sở dữ liệu hay chưa.
	 * Nếu đã tồn tại, toàn bộ quá trình nạp dữ liệu sẽ được bỏ qua để tránh trùng lặp.
	 * Ngược lại, hệ thống sẽ tạo:
	 * <ul>
	 *   <li>1 tài khoản quản trị viên ({@code admin / admin123}) với vai trò {@link CustomerManagement#ADMIN_ROLE}.</li>
	 *   <li>2 hồ sơ khách hàng mẫu ({@code alice / alice123} và {@code bob / bob123}) kèm địa chỉ giao hàng.</li>
	 * </ul>
	 * </p>
	 */
	@Override
	public void initialize() {

		// Bỏ qua nếu CSDL đã có dữ liệu
		if (userAccountManagement.findByUsername("admin").isPresent()) {
			return;
		}

		LOG.info("Creating default users and customers.");

		userAccountManagement.create("admin", UnencryptedPassword.of("admin123"), CustomerManagement.ADMIN_ROLE);

		List.of( //
				new RegistrationForm("alice", "alice123", "12 Nguyen Hue, Quy Nhon, Gia Lai"),
				new RegistrationForm("bob", "bob123", "45 Tran Hung Dao, Quy Nhon, Gia Lai") //
		).forEach(customerManagement::createCustomer);
	}
}