package bookstore.catalog;

import java.util.Comparator;
import java.util.List;

import org.salespointframework.inventory.InventoryItem;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller xử lý các yêu cầu công khai liên quan đến danh mục sách.
 * <p>
 * Cung cấp các chức năng cho khách truy cập như: xem toàn bộ danh sách sách,
 * tìm kiếm theo từ khóa, lọc sách theo thể loại và xem thông tin chi tiết cùng
 * tình trạng tồn kho của từng đầu sách.
 * </p>
 */
@Controller
class CatalogController {

	/** Giới hạn số lượng sách tối đa khách hàng được phép thêm vào giỏ trong một lần (khớp với giao diện). */
	static final int MAX_PER_ORDER = 10;

	/** Kho lưu trữ truy vấn thông tin đầu sách. */
	private final BookCatalog catalog;

	/** Hệ thống quản lý tồn kho của Salespoint dùng để kiểm tra số lượng sách còn lại. */
	private final UniqueInventory<UniqueInventoryItem> inventory;

	/**
	 * Khởi tạo {@code CatalogController} với các dependency cần thiết thông qua Constructor Injection.
	 *
	 * @param catalog   Kho lưu trữ dữ liệu sách ({@link BookCatalog}).
	 * @param inventory Kho quản lý số lượng tồn kho ({@link UniqueInventory}).
	 */
	CatalogController(BookCatalog catalog, UniqueInventory<UniqueInventoryItem> inventory) {

		this.catalog = catalog;
		this.inventory = inventory;
	}

	/**
	 * Hiển thị trang danh sách sách (trang chủ {@code /} hoặc {@code /books}).
	 * <p>
	 * Hỗ trợ tìm kiếm theo từ khóa ({@code q}) hoặc lọc theo thể loại ({@code genre}).
	 * Nếu không có tham số nào được truyền vào, hệ thống sẽ hiển thị toàn bộ danh sách sách,
	 * sắp xếp theo thứ tự bảng chữ cái của tiêu đề (không phân biệt hoa thường).
	 * </p>
	 *
	 * @param q     Từ khóa tìm kiếm theo tiêu đề hoặc tác giả (không bắt buộc).
	 * @param genre Tên thể loại sách cần lọc (không bắt buộc).
	 * @param model Đối tượng {@link Model} dùng để truyền dữ liệu danh sách sách, thể loại và bộ lọc sang view.
	 * @return tên template giao diện {@code "catalog"}.
	 */
	@GetMapping({ "/", "/books" })
	String books(@RequestParam(name = "q", required = false) String q,
			@RequestParam(name = "genre", required = false) String genre, Model model) {

		Streamable<Book> result;

		if (StringUtils.hasText(q)) {
			result = catalog.search(q.trim());
		} else if (StringUtils.hasText(genre)) {
			result = catalog.findByGenre(genre);
		} else {
			result = catalog.findAll();
		}

		List<Book> books = result.stream() //
				.sorted(Comparator.comparing(Book::getName, String.CASE_INSENSITIVE_ORDER)) //
				.toList();

		List<String> genres = catalog.findAll().stream() //
				.map(Book::getGenre) //
				.distinct() //
				.sorted() //
				.toList();

		model.addAttribute("books", books);
		model.addAttribute("genres", genres);
		model.addAttribute("q", q);
		model.addAttribute("selectedGenre", genre);

		return "catalog";
	}

	/**
	 * Hiển thị trang thông tin chi tiết của một đầu sách cụ thể ({@code /books/{book}}).
	 * <p>
	 * Tự động ánh xạ ID từ đường dẫn URL thành đối tượng {@link Book} nhờ Spring Data DomainClassConverter,
	 * đồng thời tra cứu số lượng tồn kho hiện tại để xác định trạng thái còn hàng và giới hạn đặt mua.
	 * </p>
	 *
	 * @param book  Đối tượng {@link Book} được tự động tìm thấy từ ID trên URL.
	 * @param model Đối tượng {@link Model} truyền thông tin sách, số lượng tồn kho và giới hạn đặt hàng sang view.
	 * @return tên template giao diện {@code "detail"}.
	 */
	@GetMapping("/books/{book}")
	String detail(@PathVariable Book book, Model model) {

		Quantity quantity = inventory.findByProductIdentifier(book.getId()) //
				.map(InventoryItem::getQuantity) //
				.orElse(Quantity.NONE);

		int inStock = quantity.getAmount().intValue();

		model.addAttribute("book", book);
		model.addAttribute("inStock", inStock);
		model.addAttribute("orderable", inStock > 0);
		model.addAttribute("maxPerOrder", Math.min(inStock, MAX_PER_ORDER));

		return "detail";
	}
}