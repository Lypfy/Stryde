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
        Size size = size(99L, 42);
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
        assertEquals(SizeResult.SUCCESS, service.update(size(1L, 41)));
        assertEquals(Long.valueOf(1), dao.excludedId);
    }

    @Test
    public void missingAndInvalidIdsNeverMutate() {
        for (Long id : new Long[]{null, 0L, -1L, 99L}) {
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
        assertEquals(SizeResult.HAS_VARIANTS, service.delete(1L));
        assertEquals(0, dao.writes);
        assertEquals(SizeResult.SUCCESS, service.deactivate(1L));
        assertEquals(SizeResult.SUCCESS, service.activate(1L));
        assertEquals(2, dao.writes);
    }

    @Test
    public void unlinkedSizeCanBeDeletedAndDaoFailuresReturnFailed() {
        assertEquals(SizeResult.SUCCESS, service.delete(1L));
        dao.succeeds = false;
        assertEquals(SizeResult.FAILED, service.insert(size(null, 39)));
        assertEquals(SizeResult.FAILED, service.update(size(1L, 39)));
        assertEquals(SizeResult.FAILED, service.deactivate(1L));
        assertEquals(SizeResult.FAILED, service.activate(1L));
        assertEquals(SizeResult.FAILED, service.delete(1L));
    }

    @Test
    public void updatesSizeWithIdAboveIntegerRangeWithoutTruncation() {
        Long sizeId = 4294967299L;
        assertEquals(SizeResult.SUCCESS, service.update(size(sizeId, 41)));
        assertEquals(sizeId, dao.excludedId);
        assertEquals(sizeId, dao.saved.getSizeId());
        assertEquals(1, dao.writes);
    }

    @Test
    public void listFailureRemainsNullAndEmptyListRemainsEmpty() {
        dao.sizes = null;
        assertNull(service.getListSizes());
        dao.sizes = List.of();
        assertTrue(service.getListSizes().isEmpty());
    }

    private Size size(Long id, int value) {
        Size s = new Size();
        s.setSizeId(id);
        s.setSizeValue(value);
        return s;
    }

    private static class TestDAO extends SizeDAO {
        boolean duplicate, linked;
        boolean succeeds = true;
        int writes;
        Long excludedId;
        Size saved;
        List<Size> sizes = List.of();

        @Override public List<Size> getListSizes() { return sizes; }
        @Override public Size getSizeById(Long id) {
            if (!Long.valueOf(1).equals(id) && !Long.valueOf(4294967299L).equals(id)) return null;
            Size s = new Size();
            s.setSizeId(id);
            return s;
        }
        @Override public boolean isExistByValue(int value, Long id) { excludedId = id; return duplicate; }
        @Override public boolean hasVariants(Long id) { return linked; }
        @Override public boolean insert(Size s) { writes++; saved = s; return succeeds; }
        @Override public boolean update(Size s) { writes++; saved = s; return succeeds; }
        @Override public boolean deactivate(Long id) { writes++; return succeeds; }
        @Override public boolean activate(Long id) { writes++; return succeeds; }
        @Override public boolean delete(Long id) { writes++; return succeeds; }
    }
}
