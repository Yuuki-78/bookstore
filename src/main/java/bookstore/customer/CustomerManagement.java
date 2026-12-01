package bookstore.customer;

import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

/**
 * Lớp dịch vụ (Service) xử lý các nghiệp vụ quản lý khách hàng.
 * <p>
 * Đảm nhiệm việc tạo đồng thời tài khoản đăng nhập ({@code UserAccount} của Salespoint)
 * và hồ sơ thông tin khách hàng ({@link Customer}) trong cùng một giao dịch ({@code @Transactional})
 * để đảm bảo tính toàn vẹn dữ liệu. Ngoài ra cung cấp các hàm kiểm tra trùng lặp và truy vấn danh sách.
 * </p>
 */
@Service
@Transactional
public class CustomerManagement {

	/** Quyền hạn mặc định cấp cho tài khoản khách hàng thông thường. */
	public static final Role CUSTOMER_ROLE = Role.of("CUSTOMER");

	/** Quyền hạn cấp cho tài khoản quản trị viên của cửa hàng. */
	public static final Role ADMIN_ROLE = Role.of("BOSS");

	/** Kho lưu trữ dữ liệu hồ sơ khách hàng trong cơ sở dữ liệu. */
	private final CustomerRepository customers;

	/** Dịch vụ quản lý tài khoản xác thực của framework Salespoint. */
	private final UserAccountManagement userAccounts;

	/**
	 * Khởi tạo {@code CustomerManagement} với các kho lưu trữ và dịch vụ tài khoản cần thiết.
	 *
	 * @param customers    Kho lưu trữ khách hàng {@link CustomerRepository} (không được phép {@code null}).
	 * @param userAccounts Dịch vụ quản lý tài khoản Salespoint (không được phép {@code null}).
	 */
	CustomerManagement(CustomerRepository customers, UserAccountManagement userAccounts) {

		Assert.notNull(customers, "CustomerRepository must not be null!");
		Assert.notNull(userAccounts, "UserAccountManagement must not be null!");

		this.customers = customers;
		this.userAccounts = userAccounts;
	}

	/**
	 * Đăng ký mới một khách hàng từ dữ liệu biểu mẫu.
	 * <p>
	 * Quá trình thực hiện bao gồm:
	 * <ol>
	 *   <li>Tạo tài khoản {@code UserAccount} mới trong Salespoint với mật khẩu thô (hệ thống tự động mã hóa)
	 *       và gán quyền {@link #CUSTOMER_ROLE}.</li>
	 *   <li>Tạo thực thể {@link Customer} chứa địa chỉ giao hàng liên kết với tài khoản vừa tạo và lưu xuống cơ sở dữ liệu.</li>
	 * </ol>
	 * </p>
	 *
	 * @param form Đối tượng {@link RegistrationForm} chứa tên đăng nhập, mật khẩu và địa chỉ (không được phép {@code null}).
	 * @return thực thể {@link Customer} vừa được lưu thành công.
	 */
	public Customer createCustomer(RegistrationForm form) {

		Assert.notNull(form, "Registration form must not be null!");

		var password = UnencryptedPassword.of(form.getPassword());
		var userAccount = userAccounts.create(form.getName(), password, CUSTOMER_ROLE);

		return customers.save(new Customer(userAccount, form.getAddress()));
	}

	/**
	 * Kiểm tra xem tên đăng nhập đã được sử dụng trong hệ thống hay chưa.
	 *
	 * @param username Tên đăng nhập cần kiểm tra.
	 * @return {@code true} nếu tên đăng nhập đã tồn tại, ngược lại trả về {@code false}.
	 */
	public boolean isUsernameTaken(String username) {
		return userAccounts.findByUsername(username).isPresent();
	}

	/**
	 * Lấy danh sách toàn bộ khách hàng hiện có trong hệ thống.
	 *
	 * @return tập hợp {@link Streamable} chứa tất cả các thực thể {@link Customer}.
	 */
	public Streamable<Customer> findAll() {
		return customers.findAll();
	}
}