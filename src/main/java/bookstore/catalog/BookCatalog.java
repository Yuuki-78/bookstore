package bookstore.catalog;

import org.salespointframework.catalog.Catalog;
import org.springframework.data.util.Streamable;

/**
 * Kho lưu trữ (Repository) quản lý dữ liệu các đầu sách ({@link Book}) trong cơ sở dữ liệu.
 * <p>
 * Chỉ cần khai báo interface này, Spring Data JPA sẽ tự động sinh phần mã thực thi (implementation)
 * dựa trên quy ước đặt tên phương thức. Các thao tác CRUD cơ bản như {@code findAll()},
 * {@code save(...)}, {@code findById(...)} đã được kế thừa sẵn từ {@link Catalog}.
 * </p>
 */
public interface BookCatalog extends Catalog<Book> {

	/**
	 * Truy vấn danh sách các cuốn sách thuộc một thể loại cụ thể.
	 *
	 * @param genre Tên thể loại cần lọc (so khớp chính xác).
	 * @return tập hợp {@link Streamable} chứa các đầu sách thuộc thể loại tương ứng.
	 */
	Streamable<Book> findByGenre(String genre);

	/**
	 * Tìm kiếm sách có tiêu đề ({@code name}) hoặc tên tác giả ({@code author})
	 * chứa chuỗi từ khóa chỉ định, không phân biệt chữ hoa hay chữ thường.
	 *
	 * @param title  Chuỗi từ khóa dùng để đối chiếu với tiêu đề sách.
	 * @param author Chuỗi từ khóa dùng để đối chiếu với tên tác giả.
	 * @return tập hợp {@link Streamable} chứa các đầu sách thỏa mãn điều kiện tìm kiếm.
	 */
	Streamable<Book> findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(String title, String author);

	/**
	 * Phương thức tiện ích giúp tìm kiếm sách nhanh bằng một từ khóa duy nhất.
	 * <p>
	 * Hệ thống sẽ tự động dùng từ khóa này để tìm đồng thời trên cả tiêu đề sách và tên tác giả.
	 * </p>
	 *
	 * @param keyword Từ khóa tìm kiếm do người dùng nhập.
	 * @return tập hợp {@link Streamable} chứa các đầu sách khớp với từ khóa.
	 */
	default Streamable<Book> search(String keyword) {
		return findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(keyword, keyword);
	}
}