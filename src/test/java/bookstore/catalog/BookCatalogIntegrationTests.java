package bookstore.catalog;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lớp kiểm thử tích hợp (Integration Test) cho kho lưu trữ {@link BookCatalog}.
 * <p>
 * Sử dụng {@code @SpringBootTest} để nạp toàn bộ ngữ cảnh ứng dụng cùng dữ liệu mẫu
 * do {@link CatalogDataInitializer} khởi tạo. Annotation {@code @Transactional} đảm bảo
 * mọi thay đổi dữ liệu (nếu có) sẽ được tự động hoàn tác (rollback) sau mỗi test case.
 * </p>
 */
@SpringBootTest
@Transactional
class BookCatalogIntegrationTests {

	/** Kho lưu trữ danh mục sách được tiêm tự động từ Spring Context. */
	@Autowired BookCatalog catalog;

	/**
	 * Kiểm tra xem dữ liệu sách mẫu đã được nạp thành công vào cơ sở dữ liệu khi khởi động hay chưa.
	 */
	@Test
	void sampleDataIsLoaded() {
		assertThat(catalog.findAll()).isNotEmpty();
	}

	/**
	 * Kiểm tra chức năng lọc sách theo thể loại ({@link BookCatalog#findByGenre(String)}).
	 * <p>
	 * Xác nhận danh sách trả về không rỗng và tất cả các cuốn sách đều thuộc đúng thể loại
	 * {@code "Programming"}.
	 * </p>
	 */
	@Test
	void findsBooksByGenre() {

		assertThat(catalog.findByGenre("Programming")) //
				.isNotEmpty() //
				.allMatch(book -> book.getGenre().equals("Programming"));
	}

	/**
	 * Kiểm tra chức năng tìm kiếm sách bằng từ khóa ({@link BookCatalog#search(String)}).
	 * <p>
	 * Xác nhận phương thức tìm kiếm hoạt động không phân biệt chữ hoa/thường và khớp chính xác
	 * trên cả hai trường: tiêu đề sách (ví dụ {@code "clean code"}) và tên tác giả (ví dụ {@code "TOLKIEN"}).
	 * </p>
	 */
	@Test
	void searchIgnoresCaseAndMatchesTitleOrAuthor() {

		// theo tiêu đề
		assertThat(catalog.search("clean code")) //
				.extracting(Book::getName) //
				.contains("Clean Code");

		// theo tác giả
		assertThat(catalog.search("TOLKIEN")) //
				.extracting(Book::getName) //
				.contains("The Hobbit");
	}

	/**
	 * Kiểm tra trường hợp tìm kiếm với từ khóa không tồn tại trong hệ thống.
	 * <p>
	 * Xác nhận phương thức trả về tập kết quả rỗng thay vì phát sinh ngoại lệ hoặc {@code null}.
	 * </p>
	 */
	@Test
	void searchWithoutMatchReturnsEmptyResult() {
		assertThat(catalog.search("khong-co-cuon-sach-nay")).isEmpty();
	}
}