package stryde.service;

import stryde.dao.BrandDAO;
import stryde.model.Brand;

import java.util.List;

public class BrandService {
    private final BrandDAO brandDAO = new BrandDAO();
    private String cleanAndValidateBrandName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        return name.trim();
    }
    public boolean insertBrand(String name, String logoUrl) {
        String cleanName = cleanAndValidateBrandName(name);
        if (cleanName == null || brandDAO.isExistByName(cleanName)){
            return false;
        }
        Brand brand = new Brand();
        brand.setName(cleanName);
        brand.setLogoUrl(logoUrl != null ? logoUrl.trim() : null);
        return brandDAO.insert(brand);
    }
    public boolean updateBrand(Long brandId, String name, String logoUrl) {
        if (brandId == null || brandId <= 0) {
            return false;
        }
        String cleanName = cleanAndValidateBrandName(name);
        Brand existing =  brandDAO.findById(brandId);
        if (existing == null || cleanName == null) {
            return false;
        }
        if (!cleanName.equalsIgnoreCase(existing.getName()) && brandDAO.isExistByName(cleanName)) {
            return false;
        }
        existing.setName(cleanName);
        existing.setLogoUrl(logoUrl != null ? logoUrl.trim() : null);
        return  brandDAO.update(existing);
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
    public boolean changeBrandStatus(Long brandId, boolean active) {
        if (brandId == null || brandId <= 0) {
            return false;
        }
        Brand existing = brandDAO.findById(brandId);
        if (existing == null) {
            return false;
        }
        existing.setActive(active);
        return brandDAO.update(existing);
    }
}
