package stryde.service;

import stryde.dao.BrandDAO;
import stryde.model.Brand;

public class BrandService {
    private final BrandDAO brandDAO = new BrandDAO();
    public void insertBrand(String name, String logoUrl) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên thương hiệu không được để trống!");
        }
        String cleanName = name.trim();
        if (brandDAO.isExistByName(cleanName)){
            throw new IllegalArgumentException("Thương hiệu " + cleanName + " đã tồn tại!");
        }
        Brand brand = new Brand();
        brand.setName(cleanName);
        brand.setLogoUrl(logoUrl != null ? logoUrl.trim() : null);
        brandDAO.insert(brand);
    }
    public void updateBrand(Long brandId, String name, String logoUrl) {
        BrandDAO brandDAO = new BrandDAO();
        if (brandId == null || brandId.intValue() <= 0) {
            throw new IllegalArgumentException("ID thương hiệu không hợp lệ!");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tên thương hiệu không được để trống");
        }
        Brand existing =  brandDAO.findById(brandId);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy thương hiệu!");
        }
        String cleanName = name.trim();
        if (!cleanName.equalsIgnoreCase(existing.getName()) && brandDAO.isExistByName(cleanName)) {
            throw new IllegalArgumentException("Thương hiệu " + cleanName + " đã tồn tại!");
        }
        existing.setName(cleanName);
        existing.setLogoUrl(logoUrl != null ? logoUrl.trim() : null);
        brandDAO.update(existing);
    }
}
