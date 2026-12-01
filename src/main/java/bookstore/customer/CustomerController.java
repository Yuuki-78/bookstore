package bookstore.customer;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.Assert;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Controller xử lý các yêu cầu liên quan đến tài khoản và hồ sơ khách hàng.
 * <p>
 * Bao gồm hai nhóm chức năng chính:
 * <ul>
 *   <li>Cho phép người dùng mới đăng ký tài khoản khách hàng công khai.</li>
 *   <li>Cho phép quản trị viên (vai trò {@code BOSS}) xem danh sách toàn bộ khách hàng trong hệ thống.</li>
 * </ul>
 * </p>
 */
@Controller
class CustomerController {

	/** Dịch vụ nghiệp vụ xử lý tạo mới, kiểm tra và truy vấn dữ liệu khách hàng. */
	private final CustomerManagement customerManagement;

	/**
	 * Khởi tạo {@code CustomerController} với dịch vụ quản lý khách hàng.
	 *
	 * @param customerManagement Dịch vụ nghiệp vụ {@link CustomerManagement} (không được phép {@code null}).
	 */
	CustomerController(CustomerManagement customerManagement) {

		Assert.notNull(customerManagement, "CustomerManagement must not be null!");
		this.customerManagement = customerManagement;
	}

	/**
	 * Hiển thị trang biểu mẫu đăng ký tài khoản mới ({@code /register}).
	 * <p>
	 * Tham số {@code form} được Spring MVC tự động khởi tạo và gắn vào {@link Model}
	 * để phục vụ việc liên kết dữ liệu (data binding) với các trường nhập liệu trên giao diện.
	 * </p>
	 *
	 * @param form Đối tượng {@link RegistrationForm} rỗng dùng để ràng buộc dữ liệu biểu mẫu.
	 * @return tên template giao diện {@code "register"}.
	 */
	@GetMapping("/register")
	String register(RegistrationForm form) {
		return "register";
	}

	/**
	 * Xử lý dữ liệu gửi lên từ biểu mẫu đăng ký tài khoản mới ({@code POST /register}).
	 * <p>
	 * Quy trình xử lý gồm các bước:
	 * <ol>
	 *   <li>Kiểm tra tính hợp lệ cơ bản của dữ liệu đầu vào thông qua {@code @Valid}.</li>
	 *   <li>Kiểm tra xem tên đăng nhập đã tồn tại trong hệ thống chưa; nếu trùng sẽ gắn lỗi vào trường {@code name}.</li>
	 *   <li>Nếu có bất kỳ lỗi xác thực nào, quay lại trang {@code "register"} để hiển thị thông báo lỗi.</li>
	 *   <li>Nếu dữ liệu hợp lệ, tạo tài khoản khách hàng mới và chuyển hướng sang trang đăng nhập ({@code /login}).</li>
	 * </ol>
	 * </p>
	 *
	 * @param form   Dữ liệu đăng ký do người dùng nhập trên biểu mẫu.
	 * @param errors Đối tượng {@link Errors} lưu giữ các lỗi kiểm tra hợp lệ (validation errors).
	 * @return tên template {@code "register"} nếu có lỗi, hoặc chuỗi chuyển hướng {@code "redirect:/login"} nếu thành công.
	 */
	@PostMapping("/register")
	String registerNew(@Valid RegistrationForm form, Errors errors) {

		// Tên đăng nhập phải là duy nhất
		if (!errors.hasFieldErrors("name") && customerManagement.isUsernameTaken(form.getName())) {
			errors.rejectValue("name", "duplicate", "Tên đăng nhập đã tồn tại");
		}

		if (errors.hasErrors()) {
			return "register";
		}

		customerManagement.createCustomer(form);

		return "redirect:/login";
	}

	/**
	 * Hiển thị trang danh sách tất cả khách hàng đã đăng ký ({@code /customers}).
	 * <p>
	 * Chỉ những tài khoản có quyền quản trị viên ({@code BOSS}) mới được phép truy cập đường dẫn này.
	 * </p>
	 *
	 * @param model Đối tượng {@link Model} dùng để truyền danh sách khách hàng ({@code customerList}) sang view.
	 * @return tên template giao diện {@code "customers"}.
	 */
	@GetMapping("/customers")
	@PreAuthorize("hasRole('BOSS')")
	String customers(Model model) {

		model.addAttribute("customerList", customerManagement.findAll());

		return "customers";
	}
}