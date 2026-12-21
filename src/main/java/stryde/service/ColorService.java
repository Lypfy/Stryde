package stryde.service;

import stryde.dao.ColorDAO;
import stryde.enums.ColorResult;
import stryde.model.Color;

import java.util.List;
import java.util.regex.Pattern;

public class ColorService {
    private static final Pattern HEX_PATTERN = Pattern.compile("^#[0-9A-Fa-f]{6}$");
    private final ColorDAO colorDAO = new ColorDAO();

    public List<Color> getListColors() {
        return colorDAO.getListColors();
    }

    public List<Color> getActiveColors() {
        return colorDAO.getActiveColors();
    }

    public Color getColorById(Integer colorId) {
        if (colorId == null || colorId <= 0) {
            return null;
        }
        return colorDAO.getColorById(colorId);
    }

    public ColorResult validate(Color color) {
        if (color == null) {
            return ColorResult.NAME_INVALID;
        }
        String name = color.getName() == null ? "" : color.getName().trim();
        String hex = color.getHexCode() == null ? "" : color.getHexCode().trim().toUpperCase();
        color.setName(name);
        color.setHexCode(hex);

        if (name.isEmpty() || name.length() > 255) {
            return ColorResult.NAME_INVALID;
        }

        if (!HEX_PATTERN.matcher(hex).matches()) {
            return ColorResult.HEX_INVALID;
        }

        if (colorDAO.isExistByName(name, color.getColorId())) {
            return ColorResult.NAME_EXISTS;
        }
        return ColorResult.SUCCESS;
    }

    public ColorResult insert(Color color) {
        if (color == null) {
            return ColorResult.NAME_INVALID;
        }

        color.setColorId(null);
        ColorResult result = validate(color);
        if (result != ColorResult.SUCCESS) {
            return result;
        }

        color.setActive(true);
        return colorDAO.insert(color) ? ColorResult.SUCCESS : ColorResult.FAILED;
    }

    public ColorResult update(Color color) {
        if (color == null || getColorById(color.getColorId()) == null) {
            return ColorResult.NOT_FOUND;
        }
        ColorResult result = validate(color);
        if (result != ColorResult.SUCCESS) {
            return result;
        }
        return colorDAO.update(color) ? ColorResult.SUCCESS : ColorResult.FAILED;
    }

    public ColorResult deactivate(Integer colorId) {
        if (getColorById(colorId) == null) {
            return ColorResult.NOT_FOUND;
        }
        return colorDAO.deactivate(colorId) ? ColorResult.SUCCESS : ColorResult.FAILED;
    }

    public ColorResult activate(Integer colorId) {
        if (getColorById(colorId) == null) {
            return ColorResult.NOT_FOUND;
        }
        return colorDAO.activate(colorId) ? ColorResult.SUCCESS : ColorResult.FAILED;
    }

    public ColorResult delete(Integer colorId) {
        if (getColorById(colorId) == null) {
            return ColorResult.NOT_FOUND;
        }
        if (colorDAO.hasVariants(colorId)) {
            return ColorResult.HAS_VARIANTS;
        }
        return colorDAO.delete(colorId) ? ColorResult.SUCCESS : ColorResult.FAILED;
    }
}
