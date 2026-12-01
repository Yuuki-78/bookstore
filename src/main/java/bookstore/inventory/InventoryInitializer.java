package bookstore.inventory;

import bookstore.catalog.BookCatalog;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

/**
 * Thành phần khởi tạo số lượng tồn kho mặc định cho các đầu sách khi ứng dụng khởi động.
 * <p>
 * Lớp này triển khai {@link DataInitializer} của framework Salespoint và được đánh dấu
 * {@code @Order(30)} để đảm bảo chỉ thực thi sau khi dữ liệu người dùng ({@code @Order(10)})
 * và danh mục sách ({@code @Order(20)}) đã được nạp đầy đủ vào cơ sở dữ liệu.
 * </p>
 */
@Component
@Order(30)
class InventoryInitializer implements DataInitializer {

	/** Số lượng tồn kho khởi tạo mặc định cho mỗi đầu sách mới (10 cuốn). */
	private static final int INITIAL_STOCK = 10;

	/** Kho quản lý số lượng tồn kho của Salespoint. */
	private final UniqueInventory<UniqueInventoryItem> inventory;

	/** Kho lưu trữ danh mục thông tin đầu sách. */
	private final BookCatalog catalog;

	/**
	 * Khởi tạo {@code InventoryInitializer} với các kho lưu trữ tồn kho và danh mục sách.
	 *
	 * @param inventory Hệ thống quản lý tồn kho {@link UniqueInventory} (không được phép {@code null}).
	 * @param catalog   Kho lưu trữ sách {@link BookCatalog} (không được phép {@code null}).
	 */
	InventoryInitializer(UniqueInventory<UniqueInventoryItem> inventory, BookCatalog catalog) {

		Assert.notNull(inventory, "Inventory must not be null!");
		Assert.notNull(catalog, "BookCatalog must not be null!");

		this.inventory = inventory;
		this.catalog = catalog;
	}

	/**
	 * Thực thi quá trình thiết lập tồn kho ban đầu cho toàn bộ đầu sách trong danh mục.
	 * <p>
	 * Duyệt qua tất cả các cuốn sách hiện có trong {@link BookCatalog}; nếu cuốn sách nào chưa có
	 * bản ghi tồn kho trong {@link UniqueInventory}, hệ thống sẽ tạo mới một {@link UniqueInventoryItem}
	 * với số lượng mặc định là {@value #INITIAL_STOCK} cuốn. Những sách đã có bản ghi tồn kho sẽ được giữ nguyên.
	 * </p>
	 */
	@Override
	public void initialize() {

		catalog.findAll().forEach(book -> {

			if (inventory.findByProduct(book).isEmpty()) {
				inventory.save(new UniqueInventoryItem(book, Quantity.of(INITIAL_STOCK)));
			}
		});
	}
}