package bookstore.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

/**
 * Thực thể (Entity) đại diện cho một đầu sách trong hệ thống cửa hàng sách.
 * <p>
 * Lớp này kế thừa từ {@link Product} của framework Salespoint, do đó tự động sở hữu
 * các thuộc tính cơ bản như: mã định danh (ID), tên sản phẩm (dùng làm tiêu đề sách) và giá bán.
 * </p>
 */
@Entity
public class Book extends Product {

	/** Tên tác giả của cuốn sách. */
	private String author;

	/** Mã số tiêu chuẩn quốc tế (ISBN) dùng để định danh duy nhất đầu sách. */
	private String isbn;

	/** Tên nhà xuất bản phát hành cuốn sách. */
	private String publisher;

	/** Thể loại sách (ví dụ: Tiểu thuyết, Khoa học, Lịch sử...). */
	private String genre;

	/**
	 * Mô tả tóm tắt nội dung cuốn sách.
	 * Giới hạn tối đa 2000 ký tự trong cơ sở dữ liệu.
	 */
	@Column(length = 2000)
	private String description;

	/**
	 * Constructor mặc định không tham số.
	 * Chỉ dành riêng cho JPA/Hibernate sử dụng khi khởi tạo đối tượng từ cơ sở dữ liệu.
	 */
	@SuppressWarnings({ "unused", "deprecation" })
	private Book() {}

	/**
	 * Khởi tạo một đối tượng sách mới với đầy đủ thông tin chi tiết.
	 *
	 * @param title       Tiêu đề của cuốn sách (lưu vào thuộc tính {@code name} của lớp cha {@link Product}).
	 * @param author      Tên tác giả.
	 * @param isbn        Mã số định danh sách ISBN.
	 * @param publisher   Tên nhà xuất bản.
	 * @param genre       Thể loại sách.
	 * @param description Nội dung mô tả tóm tắt (tối đa 2000 ký tự).
	 * @param price       Giá bán của cuốn sách (sử dụng kiểu {@link Money} của thư viện JavaMoney).
	 */
	public Book(String title, String author, String isbn, String publisher, String genre, String description,
			Money price) {

		super(title, price);

		this.author = author;
		this.isbn = isbn;
		this.publisher = publisher;
		this.genre = genre;
		this.description = description;
	}

	/**
	 * Lấy tên tác giả của cuốn sách.
	 *
	 * @return chuỗi chứa tên tác giả.
	 */
	public String getAuthor() {
		return author;
	}

	/**
	 * Lấy mã số ISBN của cuốn sách.
	 *
	 * @return chuỗi mã ISBN.
	 */
	public String getIsbn() {
		return isbn;
	}

	/**
	 * Lấy tên nhà xuất bản của cuốn sách.
	 *
	 * @return chuỗi tên nhà xuất bản.
	 */
	public String getPublisher() {
		return publisher;
	}

	/**
	 * Lấy thể loại của cuốn sách.
	 *
	 * @return chuỗi tên thể loại.
	 */
	public String getGenre() {
		return genre;
	}

	/**
	 * Lấy nội dung mô tả chi tiết của cuốn sách.
	 *
	 * @return chuỗi mô tả sách.
	 */
	public String getDescription() {
		return description;
	}
}