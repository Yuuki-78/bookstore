package bookstore.inventory;

import static org.salespointframework.core.Currencies.*;

import jakarta.validation.Valid;

import bookstore.catalog.Book;
import bookstore.catalog.BookCatalog;

import org.javamoney.moneta.Money;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller xử lý các chức năng quản trị kho hàng và danh mục sách.
 * <p>
 * Toàn bộ các endpoint trong lớp này được bảo vệ bởi {@code @PreAuthorize("hasRole('BOSS')")},
 * chỉ cho phép quản trị viên thực hiện các thao tác: xem báo cáo tồn kho, nhập thêm số lượng
 * cho sách hiện có, và tạo mới đầu sách kèm số lượng nhập kho ban đầu.
 * </p>
 */
@Controller
@PreAuthorize("hasRole('BOSS')")
class InventoryController {

	/** Kho quản lý số lượng tồn kho của từng đầu sách trong Salespoint. */
	private final UniqueInventory<UniqueInventoryItem> inventory;

	/** Kho lưu trữ danh mục thông tin đầu sách. */
	private final BookCatalog catalog;

	/**
	 * Khởi tạo {@code InventoryController} với các kho lưu trữ tồn kho và danh mục sách.
	 *
	 * @param inventory Hệ thống quản lý tồn kho {@link UniqueInventory}.
	 * @param catalog   Kho lưu trữ sách {@link BookCatalog}.
	 */
	InventoryController(UniqueInventory<UniqueInventoryItem> inventory, BookCatalog catalog) {

		this.inventory = inventory;
		this.catalog = catalog;
	}

	/**
	 * Hiển thị trang quản lý danh sách tồn kho của toàn bộ đầu sách ({@code /stock}).
	 *
	 * @param model Đối tượng {@link Model} truyền danh sách mục tồn kho ({@code stock}) sang view.
	 * @return tên template giao diện {@code "stock"}.
	 */
	@GetMapping("/stock")
	String stock(Model model) {

		model.addAttribute("stock", inventory.findAll());

		return "stock";
	}

	/**
	 * Xử lý yêu cầu nhập thêm số lượng tồn kho cho một đầu sách cụ thể ({@code POST /stock/{book}/restock}).
	 * <p>
	 * Kiểm tra số lượng nhập thêm phải nằm trong khoảng hợp lệ từ {@code 1} đến {@code 1000}.
	 * Nếu hợp lệ, hệ thống cộng dồn số lượng vào mục tồn kho hiện tại và gửi thông báo thành công
	 * qua {@link RedirectAttributes}.
	 * </p>
	 *
	 * @param book     Đối tượng {@link Book} được tự động ánh xạ từ ID trên URL.
	 * @param amount   Số lượng sách cần nhập thêm vào kho.
	 * @param redirect Đối tượng {@link RedirectAttributes} dùng để truyền thông báo lỗi hoặc thành công sau khi chuyển hướng.
	 * @return chuỗi chuyển hướng về lại trang quản lý tồn kho ({@code "redirect:/stock"}).
	 */
	@PostMapping("/stock/{book}/restock")
	String restock(@PathVariable Book book, @RequestParam("amount") int amount, RedirectAttributes redirect) {

		if (amount <= 0 || amount > 1000) {
			redirect.addFlashAttribute("error", "Số lượng nhập thêm phải từ 1 đến 1000.");
			return "redirect:/stock";
		}

		inventory.findByProduct(book).ifPresent(item -> {
			item.increaseQuantity(Quantity.of(amount));
			inventory.save(item);
		});

		redirect.addFlashAttribute("success", "Đã nhập thêm " + amount + " cuốn \"" + book.getName() + "\".");

		return "redirect:/stock";
	}

	/**
	 * Hiển thị biểu mẫu thêm đầu sách mới dành cho quản trị viên ({@code /admin/books/new}).
	 *
	 * @param form Đối tượng {@link BookForm} rỗng phục vụ liên kết dữ liệu (data binding) với biểu mẫu.
	 * @return tên template giao diện {@code "book-form"}.
	 */
	@GetMapping("/admin/books/new")
	String newBook(BookForm form) {
		return "book-form";
	}

	/**
	 * Xử lý dữ liệu gửi lên để tạo mới một đầu sách kèm số lượng tồn kho ban đầu ({@code POST /admin/books}).
	 * <p>
	 * Nếu dữ liệu biểu mẫu không hợp lệ, quay lại trang {@code "book-form"} để hiển thị lỗi.
	 * Ngược lại, hệ thống sẽ:
	 * <ol>
	 *   <li>Lưu thông tin sách mới vào {@link BookCatalog} (đơn vị tiền tệ mặc định là {@code EURO}).</li>
	 *   <li>Tạo bản ghi tồn kho {@link UniqueInventoryItem} tương ứng với số lượng ban đầu.</li>
	 *   <li>Chuyển hướng tới trang chi tiết của cuốn sách vừa tạo.</li>
	 * </ol>
	 * </p>
	 *
	 * @param form     Dữ liệu sách mới từ biểu mẫu đã được kiểm tra hợp lệ qua {@code @Valid}.
	 * @param errors   Đối tượng {@link Errors} chứa các lỗi validation (nếu có).
	 * @param redirect Đối tượng {@link RedirectAttributes} truyền thông báo thêm sách thành công.
	 * @return tên template {@code "book-form"} nếu có lỗi, hoặc chuyển hướng tới trang chi tiết sách vừa tạo.
	 */
	@PostMapping("/admin/books")
	String createBook(@Valid BookForm form, Errors errors, RedirectAttributes redirect) {

		if (errors.hasErrors()) {
			return "book-form";
		}

		var book = catalog.save(new Book(form.getTitle().trim(), form.getAuthor().trim(), form.getIsbn().trim(),
				form.getPublisher(), form.getGenre().trim(), form.getDescription(), Money.of(form.getPrice(), EURO)));

		inventory.save(new UniqueInventoryItem(book, Quantity.of(form.getStock())));

		redirect.addFlashAttribute("success", "Đã thêm sách \"" + book.getName() + "\".");

		return "redirect:/books/" + book.getId();
	}
}