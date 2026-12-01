package bookstore.catalog;

import static org.salespointframework.core.Currencies.*;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

/**
 * Thành phần khởi tạo dữ liệu mẫu cho danh mục sách ({@link BookCatalog}) khi ứng dụng bắt đầu chạy.
 * <p>
 * Lớp này triển khai {@link DataInitializer} của framework Salespoint và được đánh dấu
 * {@code @Order(20)} để đảm bảo chỉ thực thi sau khi dữ liệu người dùng/tài khoản đã được khởi tạo trước đó.
 * </p>
 */
@Component
@Order(20)
class CatalogDataInitializer implements DataInitializer {

	/** Đối tượng ghi nhật ký (log) phục vụ theo dõi quá trình nạp dữ liệu mẫu. */
	private static final Logger LOG = LoggerFactory.getLogger(CatalogDataInitializer.class);

	/** Kho lưu trữ dùng để lưu các đầu sách mẫu vào cơ sở dữ liệu. */
	private final BookCatalog catalog;

	/**
	 * Khởi tạo {@code CatalogDataInitializer} với kho lưu trữ sách tương ứng.
	 *
	 * @param catalog Kho lưu trữ {@link BookCatalog} (không được phép {@code null}).
	 */
	CatalogDataInitializer(BookCatalog catalog) {

		Assert.notNull(catalog, "BookCatalog must not be null!");
		this.catalog = catalog;
	}

	/**
	 * Thực thi quá trình nạp danh sách các đầu sách mặc định vào hệ thống.
	 * <p>
	 * Phương thức sẽ kiểm tra trước xem cơ sở dữ liệu đã tồn tại dữ liệu sách hay chưa.
	 * Nếu đã có (ví dụ khi chạy với cơ sở dữ liệu lưu trữ bền vững trên ổ đĩa), quá trình nạp
	 * sẽ được bỏ qua để tránh tạo dữ liệu trùng lặp. Ngược lại, hệ thống sẽ tạo sẵn các đầu sách
	 * thuộc các nhóm thể loại: Lập trình, Tiểu thuyết, Khoa học và Lịch sử.
	 * </p>
	 */
	@Override
	public void initialize() {

		// Bỏ qua nếu CSDL đã có dữ liệu (trường hợp dùng CSDL lưu trên đĩa)
		if (catalog.findAll().iterator().hasNext()) {
			return;
		}

		LOG.info("Creating default book catalog.");

		// Lập trình
		save("Clean Code", "Robert C. Martin", "9780132350884", "Prentice Hall", "Programming",
				"Nguyên tắc và thực hành viết mã nguồn sạch, dễ đọc, dễ bảo trì.", 34.99);
		save("The Pragmatic Programmer", "David Thomas, Andrew Hunt", "9780135957059", "Addison-Wesley", "Programming",
				"Tập hợp các lời khuyên thực tế cho người lập trình chuyên nghiệp.", 39.99);
		save("Design Patterns", "Erich Gamma et al.", "9780201633610", "Addison-Wesley", "Programming",
				"Danh mục các mẫu thiết kế hướng đối tượng kinh điển.", 44.99);
		save("Effective Java", "Joshua Bloch", "9780134685991", "Addison-Wesley", "Programming",
				"Các chỉ dẫn để viết chương trình Java đúng đắn và hiệu quả.", 42.50);
		save("Refactoring", "Martin Fowler", "9780134757599", "Addison-Wesley", "Programming",
				"Cải thiện cấu trúc mã nguồn hiện có mà không làm đổi hành vi.", 41.00);
		save("Domain-Driven Design", "Eric Evans", "9780321125217", "Addison-Wesley", "Programming",
				"Cách mô hình hóa nghiệp vụ phức tạp thành mô hình miền rõ ràng.", 49.90);

		// Tiểu thuyết
		save("1984", "George Orwell", "9780451524935", "Signet Classics", "Fiction",
				"Tiểu thuyết viễn tưởng chính trị về một xã hội bị giám sát toàn diện.", 9.99);
		save("The Hobbit", "J. R. R. Tolkien", "9780547928227", "Mariner Books", "Fiction",
				"Cuộc phiêu lưu của Bilbo Baggins cùng đoàn người lùn đến Ngọn núi Cô độc.", 12.50);
		save("To Kill a Mockingbird", "Harper Lee", "9780061120084", "Harper Perennial", "Fiction",
				"Câu chuyện về công lý và định kiến ở miền Nam nước Mỹ.", 11.99);
		save("Pride and Prejudice", "Jane Austen", "9780141439518", "Penguin Classics", "Fiction",
				"Tiểu thuyết tình cảm - xã hội kinh điển của văn học Anh.", 7.99);

		// Khoa học - lịch sử
		save("A Brief History of Time", "Stephen Hawking", "9780553380163", "Bantam", "Science",
				"Giới thiệu dễ hiểu về vũ trụ, thời gian và lỗ đen.", 14.99);
		save("Cosmos", "Carl Sagan", "9780345539434", "Ballantine Books", "Science",
				"Hành trình khám phá vũ trụ và vị trí của loài người trong đó.", 15.99);
		save("Sapiens", "Yuval Noah Harari", "9780062316097", "Harper", "History",
				"Lược sử loài người từ thời săn bắt hái lượm đến hiện đại.", 18.99);
		save("Guns, Germs, and Steel", "Jared Diamond", "9780393317558", "W. W. Norton", "History",
				"Vì sao các nền văn minh phát triển khác nhau trên thế giới.", 16.50);

		LOG.info("Default book catalog created.");
	}

	/**
	 * Phương thức hỗ trợ tạo nhanh một đối tượng {@link Book} mới với đơn vị tiền tệ mặc định là {@code EURO}
	 * và lưu vào {@link BookCatalog}.
	 *
	 * @param title       Tiêu đề sách.
	 * @param author      Tên tác giả.
	 * @param isbn        Mã số ISBN.
	 * @param publisher   Tên nhà xuất bản.
	 * @param genre       Thể loại sách.
	 * @param description Mô tả nội dung sách.
	 * @param price       Giá bán (tính bằng đồng Euro).
	 */
	private void save(String title, String author, String isbn, String publisher, String genre, String description,
			double price) {
		catalog.save(new Book(title, author, isbn, publisher, genre, description, Money.of(price, EURO)));
	}
}