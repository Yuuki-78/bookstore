package bookstore;

import org.salespointframework.EnableSalespoint;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Lớp khởi chạy chính (Entry Point) của ứng dụng quản lý cửa hàng sách BookStore.
 * <p>
 * Annotation {@link EnableSalespoint} kích hoạt toàn bộ cơ sở hạ tầng và các mô-đun cốt lõi
 * của framework Salespoint (bao gồm danh mục sản phẩm, quản lý kho, đơn hàng, tài khoản người dùng,
 * thanh toán, v.v.) cùng cấu hình tự động của Spring Boot.
 * </p>
 */
@EnableSalespoint
public class BookStore {

	/** Đường dẫn URL mặc định dành cho trang đăng nhập hệ thống. */
	private static final String LOGIN_ROUTE = "/login";

	/**
	 * Phương thức {@code main} khởi động máy chủ nhúng và ngữ cảnh ứng dụng Spring Boot.
	 *
	 * @param args Các tham số dòng lệnh truyền vào khi chạy ứng dụng.
	 */
	public static void main(String[] args) {
		SpringApplication.run(BookStore.class, args);
	}

	/**
	 * Lớp cấu hình Spring Web MVC bổ sung cho ứng dụng.
	 * <p>
	 * Dùng để ánh xạ trực tiếp các đường dẫn tĩnh tới template giao diện mà không cần viết
	 * một lớp Controller xử lý riêng biệt.
	 * </p>
	 */
	@Configuration
	static class BookStoreWebConfiguration implements WebMvcConfigurer {

		/**
		 * Đăng ký ánh xạ trực tiếp đường dẫn đăng nhập ({@code /login}) sang view template {@code "login"}.
		 *
		 * @param registry Đối tượng đăng ký các ViewController của Spring MVC.
		 */
		@Override
		public void addViewControllers(ViewControllerRegistry registry) {
			registry.addViewController(LOGIN_ROUTE).setViewName("login");
		}
	}

	/**
	 * Lớp cấu hình bảo mật HTTP (Spring Security) cho ứng dụng web.
	 * <p>
	 * Thiết lập quy trình đăng nhập bằng biểu mẫu (Form Login), đăng xuất và chính sách bảo vệ khung trang.
	 * Quyền truy cập chi tiết trên từng chức năng được kiểm soát trực tiếp tại các lớp Controller
	 * thông qua annotation {@code @PreAuthorize}. Bảo vệ chống giả mạo yêu cầu liên trang (CSRF)
	 * được giữ ở trạng thái bật mặc định và tự động tích hợp với các biểu mẫu Thymeleaf.
	 * </p>
	 */
	@Configuration
	@ConditionalOnWebApplication
	static class WebSecurityConfiguration {

		/**
		 * Khởi tạo chuỗi bộ lọc bảo mật ({@link SecurityFilterChain}) định nghĩa quy tắc xử lý yêu cầu HTTP.
		 * <p>
		 * Cụ thể cấu hình:
		 * <ul>
		 *   <li>Cho phép hiển thị trang trong {@code <iframe>} cùng nguồn gốc ({@code sameOrigin}), hữu ích cho giao diện quản trị H2 Console.</li>
		 *   <li>Thiết lập trang đăng nhập tùy chỉnh và URL tiếp nhận thông tin đăng nhập tại {@value BookStore#LOGIN_ROUTE}.</li>
		 *   <li>Cấu hình đường dẫn đăng xuất tại {@code /logout} và chuyển hướng về trang chủ ({@code /}) sau khi đăng xuất thành công.</li>
		 * </ul>
		 * </p>
		 *
		 * @param http Đối tượng {@link HttpSecurity} dùng để xây dựng cấu hình bảo mật web.
		 * @return đối tượng {@link SecurityFilterChain} đã được cấu hình hoàn chỉnh.
		 */
		@Bean
		SecurityFilterChain bookStoreSecurity(HttpSecurity http) {

			return http
					.headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin))
					.formLogin(login -> login.loginPage(LOGIN_ROUTE).loginProcessingUrl(LOGIN_ROUTE))
					.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/"))
					.build();
		}
	}
}