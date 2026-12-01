package bookstore.customer;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lớp kiểm thử tích hợp (Integration Test) cho dịch vụ nghiệp vụ {@link CustomerManagement}.
 * <p>
 * Sử dụng {@code @SpringBootTest} để nạp toàn bộ ngữ cảnh ứng dụng cùng dữ liệu tài khoản mẫu
 * do {@link CustomerDataInitializer} khởi tạo. Annotation {@code @Transactional} đảm bảo
 * mọi dữ liệu tạo mới trong quá trình chạy test sẽ được hoàn tác (rollback) sau mỗi kịch bản.
 * </p>
 */
@SpringBootTest
@Transactional
class CustomerManagementIntegrationTests {

	/** Dịch vụ quản lý hồ sơ khách hàng được tiêm tự động từ Spring Context. */
	@Autowired CustomerManagement customers;

	/** Dịch vụ quản lý tài khoản Salespoint dùng để đối chiếu thông tin tài khoản xác thực được sinh ra. */
	@Autowired UserAccountManagement userAccounts;

	/**
	 * Kiểm tra luồng đăng ký khách hàng mới ({@link CustomerManagement#createCustomer(RegistrationForm)}).
	 * <p>
	 * Xác nhận hệ thống lưu đúng địa chỉ giao hàng vào thực thể {@link Customer}, đồng thời
	 * khởi tạo tài khoản đăng nhập tương ứng trong Salespoint với quyền {@link CustomerManagement#CUSTOMER_ROLE}.
	 * </p>
	 */
	@Test
	void registrationCreatesAccountWithCustomerRole() {

		var customer = customers.createCustomer(new RegistrationForm("charlie", "secret123", "Ha Noi"));

		assertThat(customer.getAddress()).isEqualTo("Ha Noi");
		assertThat(userAccounts.findByUsername("charlie")).hasValueSatisfying(
				account -> assertThat(account.hasRole(CustomerManagement.CUSTOMER_ROLE)).isTrue());
	}

	/**
	 * Kiểm tra chức năng phát hiện trùng tên đăng nhập ({@link CustomerManagement#isUsernameTaken(String)}).
	 * <p>
	 * Xác nhận phương thức trả về {@code true} đối với tài khoản mẫu đã tồn tại ({@code "alice"})
	 * và trả về {@code false} đối với tên đăng nhập chưa từng được đăng ký.
	 * </p>
	 */
	@Test
	void detectsExistingUsername() {

		assertThat(customers.isUsernameTaken("alice")).isTrue();
		assertThat(customers.isUsernameTaken("nobody-by-this-name")).isFalse();
	}
}