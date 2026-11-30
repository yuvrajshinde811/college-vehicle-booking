package com.college.booking.servlet;

import com.college.booking.dao.UserDao;
import com.college.booking.filter.AuthFilter;
import com.college.booking.model.User;
import com.college.booking.util.PasswordUtil;
import com.college.booking.util.WebUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class StaffServletTest {

    static class InMemoryUserDao extends UserDao {
        private final List<User> store = new ArrayList<>();
        private int seq = 1;

        @Override
        public List<User> findAllStaff() {
            return store.stream().filter(u -> "STAFF".equals(u.getRole())).toList();
        }

        @Override
        public User findStaffById(int userId) {
            return store.stream()
                    .filter(u -> u.getUserId() == userId && "STAFF".equals(u.getRole()))
                    .findFirst().orElse(null);
        }

        @Override
        public boolean existsByUsername(String username, Integer excludeUserId) {
            return store.stream().anyMatch(u ->
                    u.getUsername().equalsIgnoreCase(username)
                            && (excludeUserId == null || u.getUserId() != excludeUserId));
        }

        @Override
        public boolean existsByEmail(String email, Integer excludeUserId) {
            if (email == null) return false;
            return store.stream().anyMatch(u ->
                    email.equalsIgnoreCase(u.getEmail())
                            && (excludeUserId == null || u.getUserId() != excludeUserId));
        }

        @Override
        public void createStaff(User staff) {
            staff.setUserId(seq++);
            store.add(staff);
        }

        @Override
        public boolean updateStaff(User updated, String newPasswordHashOrNull) {
            User existing = findStaffById(updated.getUserId());
            if (existing == null) return false;
            existing.setFullName(updated.getFullName());
            existing.setDepartment(updated.getDepartment());
            existing.setUsername(updated.getUsername());
            existing.setEmail(updated.getEmail());
            existing.setActive(updated.isActive());
            if (newPasswordHashOrNull != null) {
                existing.setPasswordHash(newPasswordHashOrNull);
            }
            return true;
        }

        @Override
        public boolean updateStaffActiveStatus(int userId, boolean active) {
            User existing = findStaffById(userId);
            if (existing == null) return false;
            existing.setActive(active);
            return true;
        }
    }

    @Test
    void adminCanAddStaffWithHashedPasswordAndForcedStaffRole() throws Exception {
        InMemoryUserDao dao = new InMemoryUserDao();
        StaffServlet servlet = new StaffServlet(dao);

        Map<String, Object> sessionMap = new HashMap<>();
        sessionMap.put(WebUtil.SESSION_USER, userWithRole("ADMIN"));

        Map<String, String> params = new HashMap<>();
        params.put("action", "create");
        params.put("fullName", "Prof. Priya Kulkarni");
        params.put("department", "MCA Department");
        params.put("username", "staff_priya");
        params.put("password", "secret123");
        params.put("email", "");
        params.put("role", "ADMIN"); // Attempted role escalation must be ignored

        AtomicInteger status = new AtomicInteger(200);
        HttpServletRequest req = mockRequest("POST", "/staff", params, sessionMap, new HashMap<>());
        HttpServletResponse res = mockResponse(status);

        servlet.doPost(req, res);

        assertEquals(1, dao.findAllStaff().size());
        User created = dao.findAllStaff().get(0);
        assertEquals("STAFF", created.getRole());
        assertNull(created.getEmail());
        assertTrue(created.isActive());
        assertTrue(PasswordUtil.verifyPassword("secret123", created.getPasswordHash()));
        assertNotNull(sessionMap.get(WebUtil.FLASH_SUCCESS));
    }

    @Test
    void duplicateUsernameIsRejected() throws Exception {
        InMemoryUserDao dao = new InMemoryUserDao();
        User existing = new User();
        existing.setUsername("staff1");
        existing.setRole("STAFF");
        dao.createStaff(existing);

        StaffServlet servlet = new StaffServlet(dao);
        Map<String, Object> sessionMap = new HashMap<>();
        sessionMap.put(WebUtil.SESSION_USER, userWithRole("ADMIN"));

        Map<String, String> params = Map.of(
                "action", "create",
                "fullName", "Duplicate User",
                "department", "CS",
                "username", "staff1",
                "password", "secret123"
        );

        servlet.doPost(mockRequest("POST", "/staff", params, sessionMap, new HashMap<>()),
                mockResponse(new AtomicInteger(200)));

        assertEquals(1, dao.findAllStaff().size());
        assertTrue(String.valueOf(sessionMap.get(WebUtil.FLASH_ERROR)).contains("already taken"));
    }

    @Test
    void adminCanEditAndDeactivateStaffAccount() throws Exception {
        InMemoryUserDao dao = new InMemoryUserDao();
        StaffServlet servlet = new StaffServlet(dao);
        Map<String, Object> sessionMap = new HashMap<>();
        sessionMap.put(WebUtil.SESSION_USER, userWithRole("ADMIN"));

        servlet.doPost(mockRequest("POST", "/staff", Map.of(
                "action", "create",
                "fullName", "Initial Name",
                "department", "IT",
                "username", "staff_it",
                "password", "pass123"
        ), sessionMap, new HashMap<>()), mockResponse(new AtomicInteger(200)));

        int staffId = dao.findAllStaff().get(0).getUserId();

        servlet.doPost(mockRequest("POST", "/staff", Map.of(
                "action", "update",
                "userId", String.valueOf(staffId),
                "fullName", "Updated Name",
                "department", "Data Science",
                "username", "staff_ds",
                "email", "ds@college.edu",
                "password", "",
                "active", "true"
        ), sessionMap, new HashMap<>()), mockResponse(new AtomicInteger(200)));

        User updated = dao.findStaffById(staffId);
        assertEquals("Updated Name", updated.getFullName());
        assertEquals("Data Science", updated.getDepartment());
        assertEquals("staff_ds", updated.getUsername());
        assertEquals("ds@college.edu", updated.getEmail());
        assertTrue(PasswordUtil.verifyPassword("pass123", updated.getPasswordHash()));

        servlet.doPost(mockRequest("POST", "/staff", Map.of(
                "action", "toggleStatus",
                "userId", String.valueOf(staffId),
                "active", "false"
        ), sessionMap, new HashMap<>()), mockResponse(new AtomicInteger(200)));

        assertFalse(dao.findStaffById(staffId).isActive());
    }

    @Test
    void staffCannotAccessAdminStaffManagementRouteOrServlet() throws Exception {
        InMemoryUserDao dao = new InMemoryUserDao();
        StaffServlet servlet = new StaffServlet(dao);
        AuthFilter filter = new AuthFilter();

        Map<String, Object> sessionMap = new HashMap<>();
        sessionMap.put(WebUtil.SESSION_USER, userWithRole("STAFF"));

        AtomicInteger filterStatus = new AtomicInteger(200);
        AtomicBoolean chainCalled = new AtomicBoolean(false);
        FilterChain chain = (r, s) -> chainCalled.set(true);

        filter.doFilter(
                mockRequest("GET", "/staff", Map.of(), sessionMap, new HashMap<>()),
                mockResponse(filterStatus),
                chain
        );
        assertFalse(chainCalled.get());
        assertEquals(403, filterStatus.get());

        AtomicInteger postStatus = new AtomicInteger(200);
        servlet.doPost(mockRequest("POST", "/staff", Map.of(
                "action", "create",
                "fullName", "Blocked",
                "department", "MCA",
                "username", "blocked_user",
                "password", "secret123"
        ), sessionMap, new HashMap<>()), mockResponse(postStatus));

        assertEquals(403, postStatus.get());
        assertTrue(dao.findAllStaff().isEmpty());
    }

    private User userWithRole(String role) {
        User u = new User();
        u.setUserId(99);
        u.setUsername(role.toLowerCase());
        u.setRole(role);
        u.setActive(true);
        return u;
    }

    private HttpServletRequest mockRequest(String method, String path, Map<String, String> params,
                                           Map<String, Object> sessionMap, Map<String, Object> attrs) {
        HttpSession session = (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                (proxy, m, args) -> switch (m.getName()) {
                    case "getAttribute" -> sessionMap.get(args[0]);
                    case "setAttribute" -> { sessionMap.put((String) args[0], args[1]); yield null; }
                    case "removeAttribute" -> { sessionMap.remove(args[0]); yield null; }
                    default -> null;
                });

        RequestDispatcher dispatcher = (RequestDispatcher) Proxy.newProxyInstance(
                RequestDispatcher.class.getClassLoader(),
                new Class<?>[]{RequestDispatcher.class},
                (proxy, m, args) -> null);

        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, m, args) -> switch (m.getName()) {
                    case "getMethod" -> method;
                    case "getContextPath" -> "/college-vehicle-booking";
                    case "getRequestURI" -> "/college-vehicle-booking" + path;
                    case "getServletPath" -> path;
                    case "getParameter" -> params.get(args[0]);
                    case "getSession" -> session;
                    case "getAttribute" -> attrs.get(args[0]);
                    case "setAttribute" -> { attrs.put((String) args[0], args[1]); yield null; }
                    case "getRequestDispatcher" -> dispatcher;
                    default -> null;
                });
    }

    private HttpServletResponse mockResponse(AtomicInteger statusHolder) {
        return (HttpServletResponse) Proxy.newProxyInstance(
                HttpServletResponse.class.getClassLoader(),
                new Class<?>[]{HttpServletResponse.class},
                (proxy, m, args) -> {
                    if ("setStatus".equals(m.getName())) {
                        statusHolder.set((Integer) args[0]);
                    } else if ("sendError".equals(m.getName())) {
                        statusHolder.set((Integer) args[0]);
                    }
                    return null;
                });
    }
}
