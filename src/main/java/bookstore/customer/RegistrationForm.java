package bookstore.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Đối tượng truyền dữ liệu (DTO / Form Backing Bean) đại diện cho biểu mẫu đăng ký tài khoản khách hàng.
 * <p>
 * Các quy tắc kiểm tra tính hợp lệ (Validation) được khai báo trực tiếp bằng Bean Validation annotations
 * ({@code @NotBlank}, {@code @Size}) và được kích hoạt tự động khi controller nhận tham số gắn {@code @Valid}.
 * </p>
 */
public class RegistrationForm {

	/**
	 * Tên đăng nhập của khách hàng.
	 * Bắt buộc nhập (không được để trống hoặc chỉ chứa khoảng trắng) và giới hạn tối đa 50 ký tự.
	 */
	@NotBlank(message = "Vui lòng nhập tên đăng nhập")
	@Size(max = 50, message = "Tên đăng nhập tối đa 50 ký tự")
	private String name;

	/**
	 * Mật khẩu đăng nhập của khách hàng.
	 * Bắt buộc nhập và phải có độ dài tối thiểu 4 ký tự.
	 */
	@NotBlank(message = "Vui lòng nhập mật khẩu")
	@Size(min = 4, message = "Mật khẩu tối thiểu 4 ký tự")
	private String password;

	/**
	 * Địa chỉ nhận hàng mặc định của khách hàng.
	 * Bắt buộc nhập, không được để trống.
	 */
	@NotBlank(message = "Vui lòng nhập địa chỉ giao hàng")
	private String address;

	/**
	 * Constructor mặc định không tham số.
	 * Cần thiết để Spring MVC khởi tạo đối tượng rỗng khi hiển thị biểu mẫu và thực hiện liên kết dữ liệu (data binding).
	 */
	public RegistrationForm() {}

	/**
	 * Khởi tạo đối tượng {@code RegistrationForm} với đầy đủ thông tin đăng ký.
	 *
	 * @param name     Tên đăng nhập.
	 * @param password Mật khẩu thô (chưa mã hóa).
	 * @param address  Địa chỉ giao hàng.
	 */
	public RegistrationForm(String name, String password, String address) {

		this.name = name;
		this.password = password;
		this.address = address;
	}

	/**
	 * Lấy tên đăng nhập từ biểu mẫu.
	 *
	 * @return chuỗi tên đăng nhập.
	 */
	public String getName() {
		return name;
	}

	/**
	 * Gán giá trị tên đăng nhập cho biểu mẫu.
	 *
	 * @param name Tên đăng nhập mới.
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * Lấy mật khẩu từ biểu mẫu.
	 *
	 * @return chuỗi mật khẩu.
	 */
	public String getPassword() {
		return password;
	}

	/**
	 * Gán giá trị mật khẩu cho biểu mẫu.
	 *
	 * @param password Mật khẩu mới.
	 */
	public void setPassword(String password) {
		this.password = password;
	}

	/**
	 * Lấy địa chỉ giao hàng từ biểu mẫu.
	 *
	 * @return chuỗi địa chỉ giao hàng.
	 */
	public String getAddress() {
		return address;
	}

	/**
	 * Gán giá trị địa chỉ giao hàng cho biểu mẫu.
	 *
	 * @param address Địa chỉ giao hàng mới.
	 */
	public void setAddress(String address) {
		this.address = address;
	}
}