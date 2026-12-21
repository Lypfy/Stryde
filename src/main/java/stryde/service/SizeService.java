package stryde.service;

import stryde.dao.SizeDAO;
import stryde.enums.SizeResult;
import stryde.model.Size;

import java.util.List;

public class SizeService {
    public static final int MIN_SIZE = 15;
    public static final int MAX_SIZE = 60;

    private final SizeDAO sizeDAO = new SizeDAO();

    public List<Size> getListSizes() {
        return sizeDAO.getListSizes();
    }

    public List<Size> getActiveSizes() {
        return sizeDAO.getActiveSizes();
    }

    public Size getSizeById(Integer sizeId) {
        if (sizeId == null || sizeId <= 0) {
            return null;
        }
        return sizeDAO.getSizeById(sizeId);
    }

    public SizeResult validate(Size size) {
        if (size == null) {
            return SizeResult.VALUE_INVALID;
        }
        int value = size.getSizeValue();
        if (value < MIN_SIZE || value > MAX_SIZE) {
            return SizeResult.VALUE_INVALID;
        }
        if (sizeDAO.isExistByValue(value, size.getSizeId())) {
            return SizeResult.VALUE_EXISTS;
        }
        return SizeResult.SUCCESS;
    }

    public SizeResult insert(Size size) {
        if (size == null) {
            return SizeResult.VALUE_INVALID;
        }
        size.setSizeId(null);
        SizeResult result = validate(size);
        if (result != SizeResult.SUCCESS) {
            return result;
        }
        size.setActive(true);
        return sizeDAO.insert(size) ? SizeResult.SUCCESS : SizeResult.FAILED;
    }

    public SizeResult update(Size size) {
        if (size == null || getSizeById(size.getSizeId()) == null) {
            return SizeResult.NOT_FOUND;
        }
        SizeResult result = validate(size);
        if (result != SizeResult.SUCCESS) {
            return result;
        }
        return sizeDAO.update(size) ? SizeResult.SUCCESS : SizeResult.FAILED;
    }

    public SizeResult deactivate(Integer sizeId) {
        if (getSizeById(sizeId) == null) {
            return SizeResult.NOT_FOUND;
        }
        return sizeDAO.deactivate(sizeId) ? SizeResult.SUCCESS : SizeResult.FAILED;
    }

    public SizeResult activate(Integer sizeId) {
        if (getSizeById(sizeId) == null) {
            return SizeResult.NOT_FOUND;
        }
        return sizeDAO.activate(sizeId) ? SizeResult.SUCCESS : SizeResult.FAILED;
    }

    public SizeResult delete(Integer sizeId) {
        if (getSizeById(sizeId) == null) {
            return SizeResult.NOT_FOUND;
        }
        if (sizeDAO.hasVariants(sizeId)) {
            return SizeResult.HAS_VARIANTS;
        }
        return sizeDAO.delete(sizeId) ? SizeResult.SUCCESS : SizeResult.FAILED;
    }
}
