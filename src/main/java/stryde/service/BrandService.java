package stryde.service;

import stryde.dao.BrandDAO;
import stryde.model.Brand;

import java.util.List;

public class BrandService {
    private final BrandDAO brandDAO = new BrandDAO();
    private String cleanAndValidateBrandName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên thương hiệu không được để trống!");
        }
        return name.trim();
    }
    public void insertBrand(String name, String logoUrl) {
        String cleanName = cleanAndValidateBrandName(name);
        if (brandDAO.isExistByName(cleanName)){
            throw new IllegalArgumentException("Thương hiệu " + cleanName + " đã tồn tại!");
        }
        Brand brand = new Brand();
        brand.setName(cleanName);
        brand.setLogoUrl(logoUrl != null ? logoUrl.trim() : null);
        brandDAO.insert(brand);
    }
    public void updateBrand(Long brandId, String name, String logoUrl) {
        if (brandId == null || brandId <= 0) {
            throw new IllegalArgumentException("ID thương hiệu không hợp lệ!");
        }
        String cleanName = cleanAndValidateBrandName(name);
        Brand existing =  brandDAO.findById(brandId);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy thương hiệu!");
        }
        if (!cleanName.equalsIgnoreCase(existing.getName()) && brandDAO.isExistByName(cleanName)) {
            throw new IllegalArgumentException("Thương hiệu " + cleanName + " đã tồn tại!");
        }
        existing.setName(cleanName);
        existing.setLogoUrl(logoUrl != null ? logoUrl.trim() : null);
        brandDAO.update(existing);
    }
    public List<Brand> getBrands(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return brandDAO.findAll();
        } else {
            return brandDAO.searchByName(keyword.trim());
        }
    }

//  Lấy thương hiệu theo ID để Admin mở biểu mẫu chỉnh sửa
    public  Brand getBrandById(Long brandId) {
        return brandDAO.findById(brandId);
    }

//  Lấy thương hiệu đang hoạt động cho bộ lọc của người dùng
    public List<Brand> getActiveBrands() {
        return brandDAO.findAllActiveBrands();
    }

//  Ẩn/ Mở Brand
    public void changeBrandStatus(Long brandId, boolean active) {
        if (brandId == null || brandId <= 0) {
            throw new IllegalArgumentException("ID thương hiệu không hợp lệ!");
        }
        Brand existing = brandDAO.findById(brandId);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy thương hiệu!");
        }
        existing.setActive(active);
        brandDAO.update(existing);
    }
}
