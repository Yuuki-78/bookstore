package bookstore.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

import org.salespointframework.useraccount.UserAccount;

/**
 * Thực thể (Entity) đại diện cho thông tin khách hàng trong hệ thống cửa hàng sách.
 * <p>
 * Do framework Salespoint chỉ quản lý thông tin xác thực và đăng nhập cơ bản thông qua
 * {@link UserAccount}, lớp này được tạo riêng để lưu trữ các thông tin nghiệp vụ mở rộng
 * của khách hàng (như địa chỉ giao hàng) và liên kết một-một ({@code @OneToOne}) với tài khoản tương ứng.
 * </p>
 */
@Entity
public class Customer {

	/** Khóa chính (ID) định danh duy nhất cho mỗi khách hàng, được tự động sinh bởi cơ sở dữ liệu. */
	private @Id @GeneratedValue Long id;

	/** Địa chỉ nhận hàng mặc định của khách hàng. */
	private String address;

	/** Tài khoản đăng nhập của khách hàng trong hệ thống Salespoint (liên kết 1-1). */
	@OneToOne
	private UserAccount userAccount;

	/**
	 * Constructor mặc định không tham số.
	 * Chỉ dành riêng cho JPA/Hibernate sử dụng khi ánh xạ dữ liệu từ cơ sở dữ liệu.
	 */
	@SuppressWarnings("unused")
	private Customer() {}

	/**
	 * Khởi tạo một hồ sơ khách hàng mới gắn với một tài khoản người dùng đã tồn tại.
	 *
	 * @param userAccount Tài khoản đăng nhập {@link UserAccount} của khách hàng.
	 * @param address     Địa chỉ giao hàng của khách hàng.
	 */
	public Customer(UserAccount userAccount, String address) {

		this.userAccount = userAccount;
		this.address = address;
	}

	/**
	 * Lấy mã định danh (ID) của khách hàng.
	 *
	 * @return giá trị {@link Long} là khóa chính của khách hàng.
	 */
	public Long getId() {
		return id;
	}

	/**
	 * Lấy địa chỉ giao hàng của khách hàng.
	 *
	 * @return chuỗi chứa địa chỉ giao hàng.
	 */
	public String getAddress() {
		return address;
	}

	/**
	 * Cập nhật địa chỉ giao hàng mới cho khách hàng.
	 *
	 * @param address Địa chỉ giao hàng mới.
	 */
	public void setAddress(String address) {
		this.address = address;
	}

	/**
	 * Lấy tài khoản người dùng Salespoint liên kết với khách hàng này.
	 *
	 * @return đối tượng {@link UserAccount} tương ứng.
	 */
	public UserAccount getUserAccount() {
		return userAccount;
	}
}