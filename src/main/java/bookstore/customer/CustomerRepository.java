package bookstore.customer;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

/**
 * Kho lưu trữ (Repository) quản lý truy xuất dữ liệu cho thực thể {@link Customer} trong cơ sở dữ liệu.
 * <p>
 * Kế thừa {@link CrudRepository} của Spring Data để tự động cung cấp các thao tác CRUD cơ bản
 * (thêm, đọc, sửa, xóa) thông qua khóa chính kiểu {@link Long}.
 * </p>
 */
interface CustomerRepository extends CrudRepository<Customer, Long> {

	/**
	 * Truy vấn danh sách toàn bộ khách hàng hiện có trong cơ sở dữ liệu.
	 * <p>
	 * Phương thức này ghi đè {@link CrudRepository#findAll()} để chuyển kiểu dữ liệu trả về
	 * từ {@link Iterable} sang {@link Streamable}, giúp hỗ trợ xử lý luồng (stream) và biến đổi
	 * dữ liệu thuận tiện hơn.
	 * </p>
	 *
	 * @return tập hợp {@link Streamable} chứa tất cả các bản ghi {@link Customer}.
	 */
	@Override
	Streamable<Customer> findAll();
}