package bookstore;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Lớp kiểm thử tích hợp tầng Web (Web Integration Tests) sử dụng {@link MockMvc}.
 * <p>
 * Mô phỏng các yêu cầu HTTP thực tế đi qua chuỗi bộ lọc bảo mật (Spring Security) và các
 * Controller để xác minh:
 * <ul>
 *   <li>Khả năng truy cập công khai của trang danh mục sách cùng các tính năng tìm kiếm, lọc thể loại.</li>
 *   <li>Cơ chế yêu cầu đăng nhập đối với các chức năng dành riêng cho khách hàng.</li>
 *   <li>Cơ chế phân quyền theo vai trò ({@code CUSTOMER} so với {@code BOSS}) trên các trang quản trị.</li>
 * </ul>
 * </p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class WebIntegrationTests {

	/** Đối tượng {@link MockMvc} dùng để gửi yêu cầu HTTP giả lập và kiểm tra phản hồi. */
	@Autowired MockMvc mvc;

	/**
	 * Kiểm tra trang danh mục sách ({@code GET /books}) có thể truy cập công khai mà không cần đăng nhập.
	 * <p>
	 * Xác nhận HTTP trả về mã trạng thái {@code 200 OK}, sử dụng view template {@code "catalog"}
	 * và thuộc tính {@code books} trong model chứa danh sách sách mẫu không rỗng.
	 * </p>
	 *
	 * @throws Exception nếu có lỗi xảy ra trong quá trình thực thi yêu cầu MockMvc.
	 */
	@Test
	void catalogIsPublic() throws Exception {

		mvc.perform(get("/books")) //
				.andExpect(status().isOk()) //
				.andExpect(view().name("catalog")) //
				.andExpect(model().attribute("books", is(not(empty()))));
	}

	/**
	 * Kiểm tra tính năng tìm kiếm theo từ khóa qua tham số truy vấn {@code q} ({@code GET /books?q=hobbit}).
	 * <p>
	 * Xác nhận hệ thống lọc chính xác và trả về đúng 1 cuốn sách khớp với từ khóa {@code "hobbit"}.
	 * </p>
	 *
	 * @throws Exception nếu có lỗi xảy ra trong quá trình thực thi yêu cầu MockMvc.
	 */
	@Test
	void searchFiltersTheCatalog() throws Exception {

		mvc.perform(get("/books").param("q", "hobbit")) //
				.andExpect(status().isOk()) //
				.andExpect(model().attribute("books", hasSize(1)));
	}

	/**
	 * Kiểm tra tính năng lọc sách theo thể loại qua tham số truy vấn {@code genre} ({@code GET /books?genre=History}).
	 * <p>
	 * Xác nhận hệ thống trả về đúng 2 đầu sách mẫu thuộc thể loại {@code "History"}.
	 * </p>
	 *
	 * @throws Exception nếu có lỗi xảy ra trong quá trình thực thi yêu cầu MockMvc.
	 */
	@Test
	void genreFilterFiltersTheCatalog() throws Exception {

		mvc.perform(get("/books").param("genre", "History")) //
				.andExpect(status().isOk()) //
				.andExpect(model().attribute("books", hasSize(2)));
	}

	/**
	 * Kiểm tra cơ chế bảo vệ trang giỏ hàng ({@code GET /cart}) đối với người dùng chưa đăng nhập.
	 * <p>
	 * Xác nhận hệ thống từ chối truy cập trực tiếp và trả về mã chuyển hướng {@code 3xx}
	 * (chuyển hướng sang trang đăng nhập {@code /login}).
	 * </p>
	 *
	 * @throws Exception nếu có lỗi xảy ra trong quá trình thực thi yêu cầu MockMvc.
	 */
	@Test
	void cartRequiresLogin() throws Exception {

		mvc.perform(get("/cart")) //
				.andExpect(status().is3xxRedirection());
	}

	/**
	 * Kiểm tra phân quyền trên trang quản lý kho ({@code GET /stock}) khi đăng nhập với vai trò khách hàng ({@code CUSTOMER}).
	 * <p>
	 * Xác nhận người dùng thông thường bị chặn truy cập với mã lỗi {@code 403 Forbidden}.
	 * </p>
	 *
	 * @throws Exception nếu có lỗi xảy ra trong quá trình thực thi yêu cầu MockMvc.
	 */
	@Test
	@WithMockUser(roles = "CUSTOMER")
	void customerCannotSeeStock() throws Exception {

		mvc.perform(get("/stock")) //
				.andExpect(status().isForbidden());
	}

	/**
	 * Kiểm tra phân quyền trên trang quản lý kho ({@code GET /stock}) khi đăng nhập với vai trò quản trị viên ({@code BOSS}).
	 * <p>
	 * Xác nhận quản trị viên được phép truy cập thành công ({@code 200 OK}) và hiển thị view template {@code "stock"}.
	 * </p>
	 *
	 * @throws Exception nếu có lỗi xảy ra trong quá trình thực thi yêu cầu MockMvc.
	 */
	@Test
	@WithMockUser(roles = "BOSS")
	void adminCanSeeStock() throws Exception {

		mvc.perform(get("/stock")) //
				.andExpect(status().isOk()) //
				.andExpect(view().name("stock"));
	}
}