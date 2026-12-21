package stryde.service;

import org.junit.Before;
import org.junit.Test;
import stryde.dao.SizeDAO;
import stryde.enums.SizeResult;
import stryde.model.Size;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SizeServiceTest {
    private SizeService service;
    private TestDAO dao;

    @Before
    public void setUp() throws Exception {
        service = new SizeService();
        dao = new TestDAO();
        Field field = SizeService.class.getDeclaredField("sizeDAO");
        field.setAccessible(true);
        field.set(service, dao);
    }

    @Test
    public void insertResetsIdAndAlwaysCreatesActiveSize() {
        Size size = size(99, 42);
        size.setActive(false);
        assertEquals(SizeResult.SUCCESS, service.insert(size));
        assertNull(dao.saved.getSizeId());
        assertEquals(42, dao.saved.getSizeValue());
        assertTrue(dao.saved.isActive());
    }

    @Test
    public void invalidValuesNeverWrite() {
        assertEquals(SizeResult.VALUE_INVALID, service.insert(null));
        for (int value : new int[]{-1, 0, 14, 61, 100}) {
            assertEquals(SizeResult.VALUE_INVALID, service.insert(size(null, value)));
        }
        assertEquals(0, dao.writes);
    }

    @Test
    public void duplicateValueRejectedAndUpdateExcludesSelf() {
        dao.duplicate = true;
        assertEquals(SizeResult.VALUE_EXISTS, service.insert(size(null, 40)));
        assertEquals(0, dao.writes);

        dao.duplicate = false;
        assertEquals(SizeResult.SUCCESS, service.update(size(1, 41)));
        assertEquals(Integer.valueOf(1), dao.excludedId);
    }

    @Test
    public void missingAndInvalidIdsNeverMutate() {
        for (Integer id : new Integer[]{null, 0, -1, 99}) {
            assertEquals(SizeResult.NOT_FOUND, service.update(size(id, 40)));
            assertEquals(SizeResult.NOT_FOUND, service.deactivate(id));
            assertEquals(SizeResult.NOT_FOUND, service.activate(id));
            assertEquals(SizeResult.NOT_FOUND, service.delete(id));
        }
        assertEquals(0, dao.writes);
    }

    @Test
    public void linkedSizeCannotBeDeletedButCanBeDeactivatedAndActivated() {
        dao.linked = true;
        assertEquals(SizeResult.HAS_VARIANTS, service.delete(1));
        assertEquals(0, dao.writes);
        assertEquals(SizeResult.SUCCESS, service.deactivate(1));
        assertEquals(SizeResult.SUCCESS, service.activate(1));
        assertEquals(2, dao.writes);
    }

    @Test
    public void unlinkedSizeCanBeDeletedAndDaoFailuresReturnFailed() {
        assertEquals(SizeResult.SUCCESS, service.delete(1));
        dao.succeeds = false;
        assertEquals(SizeResult.FAILED, service.insert(size(null, 39)));
        assertEquals(SizeResult.FAILED, service.update(size(1, 39)));
        assertEquals(SizeResult.FAILED, service.deactivate(1));
        assertEquals(SizeResult.FAILED, service.activate(1));
        assertEquals(SizeResult.FAILED, service.delete(1));
    }

    @Test
    public void listFailureRemainsNullAndEmptyListRemainsEmpty() {
        dao.sizes = null;
        assertNull(service.getListSizes());
        dao.sizes = List.of();
        assertTrue(service.getListSizes().isEmpty());
    }

    private Size size(Integer id, int value) {
        Size s = new Size();
        s.setSizeId(id);
        s.setSizeValue(value);
        return s;
    }

    private static class TestDAO extends SizeDAO {
        boolean duplicate, linked;
        boolean succeeds = true;
        int writes;
        Integer excludedId;
        Size saved;
        List<Size> sizes = List.of();

        @Override public List<Size> getListSizes() { return sizes; }
        @Override public Size getSizeById(Integer id) {
            if (!Integer.valueOf(1).equals(id)) return null;
            Size s = new Size();
            s.setSizeId(id);
            return s;
        }
        @Override public boolean isExistByValue(int value, Integer id) { excludedId = id; return duplicate; }
        @Override public boolean hasVariants(Integer id) { return linked; }
        @Override public boolean insert(Size s) { writes++; saved = s; return succeeds; }
        @Override public boolean update(Size s) { writes++; saved = s; return succeeds; }
        @Override public boolean deactivate(Integer id) { writes++; return succeeds; }
        @Override public boolean activate(Integer id) { writes++; return succeeds; }
        @Override public boolean delete(Integer id) { writes++; return succeeds; }
    }
}
