package bookstore.inventory;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Đối tượng truyền dữ liệu (DTO / Form Backing Bean) đại diện cho biểu mẫu quản trị "Thêm sách mới".
 * <p>
 * Dùng để hứng dữ liệu từ giao diện quản trị viên khi nhập thông tin đầu sách mới và số lượng
 * nhập kho ban đầu. Các quy tắc kiểm tra hợp lệ được khai báo qua Bean Validation annotations
 * và kích hoạt bởi {@code @Valid} tại controller.
 * </p>
 */
public class BookForm {

	/** Tiêu đề của cuốn sách (bắt buộc nhập, không được để trống). */
	@NotBlank(message = "Vui lòng nhập tiêu đề")
	private String title;

	/** Tên tác giả của cuốn sách (bắt buộc nhập). */
	@NotBlank(message = "Vui lòng nhập tác giả")
	private String author;

	/** Mã số tiêu chuẩn quốc tế ISBN định danh đầu sách (bắt buộc nhập). */
	@NotBlank(message = "Vui lòng nhập ISBN")
	private String isbn;

	/** Tên nhà xuất bản phát hành sách (không bắt buộc). */
	private String publisher;

	/** Thể loại sách (bắt buộc nhập, ví dụ: Programming, Fiction, Science...). */
	@NotBlank(message = "Vui lòng nhập thể loại")
	private String genre;

	/** Mô tả tóm tắt nội dung cuốn sách (không bắt buộc). */
	private String description;

	/**
	 * Giá bán của cuốn sách.
	 * Bắt buộc nhập và phải có giá trị tối thiểu là {@code 0.01}.
	 */
	@NotNull(message = "Vui lòng nhập giá")
	@DecimalMin(value = "0.01", message = "Giá phải lớn hơn 0")
	private BigDecimal price;

	/**
	 * Số lượng bản sao nhập kho ban đầu cho đầu sách mới.
	 * Bắt buộc nhập, không được nhỏ hơn {@code 0} và mặc định là {@code 10} cuốn.
	 */
	@NotNull(message = "Vui lòng nhập số lượng")
	@Min(value = 0, message = "Số lượng không được âm")
	private Integer stock = 10;

	/**
	 * Lấy tiêu đề sách từ biểu mẫu.
	 *
	 * @return chuỗi tiêu đề sách.
	 */
	public String getTitle() {
		return title;
	}

	/**
	 * Gán giá trị tiêu đề sách cho biểu mẫu.
	 *
	 * @param title Tiêu đề sách mới.
	 */
	public void setTitle(String title) {
		this.title = title;
	}

	/**
	 * Lấy tên tác giả từ biểu mẫu.
	 *
	 * @return chuỗi tên tác giả.
	 */
	public String getAuthor() {
		return author;
	}

	/**
	 * Gán tên tác giả cho biểu mẫu.
	 *
	 * @param author Tên tác giả mới.
	 */
	public void setAuthor(String author) {
		this.author = author;
	}

	/**
	 * Lấy mã số ISBN từ biểu mẫu.
	 *
	 * @return chuỗi mã ISBN.
	 */
	public String getIsbn() {
		return isbn;
	}

	/**
	 * Gán mã số ISBN cho biểu mẫu.
	 *
	 * @param isbn Mã ISBN mới.
	 */
	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}

	/**
	 * Lấy tên nhà xuất bản từ biểu mẫu.
	 *
	 * @return chuỗi tên nhà xuất bản.
	 */
	public String getPublisher() {
		return publisher;
	}

	/**
	 * Gán tên nhà xuất bản cho biểu mẫu.
	 *
	 * @param publisher Tên nhà xuất bản mới.
	 */
	public void setPublisher(String publisher) {
		this.publisher = publisher;
	}

	/**
	 * Lấy thể loại sách từ biểu mẫu.
	 *
	 * @return chuỗi thể loại sách.
	 */
	public String getGenre() {
		return genre;
	}

	/**
	 * Gán thể loại sách cho biểu mẫu.
	 *
	 * @param genre Thể loại sách mới.
	 */
	public void setGenre(String genre) {
		this.genre = genre;
	}

	/**
	 * Lấy nội dung mô tả sách từ biểu mẫu.
	 *
	 * @return chuỗi mô tả nội dung sách.
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * Gán nội dung mô tả sách cho biểu mẫu.
	 *
	 * @param description Nội dung mô tả mới.
	 */
	public void setDescription(String description) {
		this.description = description;
	}

	/**
	 * Lấy giá bán của sách từ biểu mẫu.
	 *
	 * @return giá trị {@link BigDecimal} biểu diễn giá bán.
	 */
	public BigDecimal getPrice() {
		return price;
	}

	/**
	 * Gán giá bán của sách cho biểu mẫu.
	 *
	 * @param price Giá bán mới.
	 */
	public void setPrice(BigDecimal price) {
		this.price = price;
	}

	/**
	 * Lấy số lượng sách nhập kho ban đầu từ biểu mẫu.
	 *
	 * @return số nguyên biểu diễn số lượng tồn kho ban đầu.
	 */
	public Integer getStock() {
		return stock;
	}

	/**
	 * Gán số lượng sách nhập kho ban đầu cho biểu mẫu.
	 *
	 * @param stock Số lượng tồn kho mới.
	 */
	public void setStock(Integer stock) {
		this.stock = stock;
	}
}