
package com.parimall.bus;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet(urlPatterns={"", "/register", "/login", "/logout", "/search", "/book", "/bookings"})
public class BusServlet extends HttpServlet {

    private static final String VIEWS = "/WEB-INF/views/";

    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        switch (req.getServletPath()) {
            case "/register" -> forward(req, resp, "register.jsp");
            case "/login" -> forward(req, resp, "login.jsp");

            case "/logout" -> {
                HttpSession s = req.getSession(false);
                if (s != null) s.invalidate();
                resp.sendRedirect(req.getContextPath() + "/");
            }

            case "/search" -> search(req, resp);
            case "/bookings" -> bookings(req, resp);
            case "" -> forward(req, resp, "home.jsp");

            default -> resp.sendError(404);
        }
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        switch (req.getServletPath()) {
            case "/register" -> register(req, resp);
            case "/login" -> login(req, resp);
            case "/book" -> book(req, resp);
            default -> resp.sendError(404);
        }
    }

    private void register(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String name = req.getParameter("fullName");
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (blank(name) || blank(email) || password == null || password.length() < 8) {
            req.setAttribute("error",
                    "Enter name, email, and password with at least 8 characters.");
            forward(req, resp, "register.jsp");
            return;
        }

        try (Connection c = DB.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "INSERT INTO users(full_name,email,password_hash) VALUES(?,?,?)")) {

            p.setString(1, name.trim());
            p.setString(2, email.trim().toLowerCase());
            p.setString(3, BCrypt.hashpw(password, BCrypt.gensalt()));
            p.executeUpdate();

            resp.sendRedirect(req.getContextPath() + "/login?registered=1");

        } catch (SQLIntegrityConstraintViolationException e) {
            req.setAttribute("error", "Email already registered.");
            forward(req, resp, "register.jsp");

        } catch (SQLException e) {
            throw new ServletException("Registration failed", e);
        }
    }

    private void login(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String email = req.getParameter("email");
        String password = req.getParameter("password");

        try (Connection c = DB.getConnection();
             PreparedStatement p = c.prepareStatement(
                     "SELECT id,full_name,password_hash FROM users WHERE email=?")) {

            p.setString(1, email == null ? "" : email.trim().toLowerCase());

            try (ResultSet r = p.executeQuery()) {

                if (r.next() && password != null &&
                        BCrypt.checkpw(password, r.getString("password_hash"))) {

                    HttpSession s = req.getSession(true);
                    s.setAttribute("userId", r.getLong("id"));
                    s.setAttribute("userName", r.getString("full_name"));

                    resp.sendRedirect(req.getContextPath() + "/search");

                } else {
                    req.setAttribute("error", "Invalid email or password.");
                    forward(req, resp, "login.jsp");
                }
            }

        } catch (SQLException e) {
            throw new ServletException("Login failed", e);
        }
    }

    private void search(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String from = req.getParameter("from");
        String to = req.getParameter("to");
        String date = req.getParameter("date");

        if (blank(date)) {
            date = java.time.LocalDate.now().plusDays(1).toString();
        }

        req.setAttribute("travelDate", date);

        String sql = "SELECT s.id,b.bus_name,b.bus_number,r.source_city,r.destination_city," +
                "s.departure_time,s.arrival_time,s.fare " +
                "FROM schedules s JOIN buses b ON b.id=s.bus_id " +
                "JOIN routes r ON r.id=s.route_id " +
                "WHERE DATE(s.departure_time)=? " +
                "AND (? IS NULL OR r.source_city LIKE ?) " +
                "AND (? IS NULL OR r.destination_city LIKE ?) " +
                "ORDER BY s.departure_time";

        try (Connection c = DB.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setDate(1, Date.valueOf(date));
            p.setString(2, blank(from) ? null : from.trim());
            p.setString(3, blank(from) ? null : "%" + from.trim() + "%");
            p.setString(4, blank(to) ? null : to.trim());
            p.setString(5, blank(to) ? null : "%" + to.trim() + "%");

            req.setAttribute("buses", p.executeQuery());
            forward(req, resp, "search.jsp");

        } catch (Exception e) {
            req.setAttribute("error",
                    "Search failed. Check date and database setup.");
            forward(req, resp, "search.jsp");
        }
    }

    private void book(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long uid = userId(req);

        if (uid == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String sid = req.getParameter("scheduleId");
        String seat = req.getParameter("seatNumber");

        if (blank(sid) || blank(seat) ||
                !seat.matches("[A-Za-z0-9-]{1,8}")) {
            resp.sendError(400, "Invalid schedule or seat");
            return;
        }

        try (Connection c = DB.getConnection()) {

            c.setAutoCommit(false);

            try {
                java.math.BigDecimal fare;

                try (PreparedStatement p = c.prepareStatement(
                        "SELECT fare FROM schedules WHERE id=? FOR UPDATE")) {

                    p.setLong(1, Long.parseLong(sid));

                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new SQLException("Schedule missing");
                        fare = r.getBigDecimal(1);
                    }
                }

                String ref = "BUS-" + System.currentTimeMillis();
                long bookingId;

                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO bookings(user_id,schedule_id,booking_reference," +
                                "booking_status,total_amount) VALUES(?,?,?,'CONFIRMED',?)",
                        Statement.RETURN_GENERATED_KEYS)) {

                    p.setLong(1, uid);
                    p.setLong(2, Long.parseLong(sid));
                    p.setString(3, ref);
                    p.setBigDecimal(4, fare);
                    p.executeUpdate();

                    try (ResultSet keys = p.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("No booking id");
                        bookingId = keys.getLong(1);
                    }
                }

                try (PreparedStatement p = c.prepareStatement(
                        "INSERT INTO booking_seats(schedule_id,booking_id,seat_number) VALUES(?,?,?)")) {

                    p.setLong(1, Long.parseLong(sid));
                    p.setLong(2, bookingId);
                    p.setString(3, seat.toUpperCase());
                    p.executeUpdate();
                }

                c.commit();

                req.setAttribute("message",
                        "Demo booking confirmed: " + ref +
                                ". No real payment was processed.");

                forward(req, resp, "confirmation.jsp");

            } catch (Exception e) {
                c.rollback();
                req.setAttribute("error",
                        "Booking failed; this seat may already be reserved.");
                search(req, resp);

            } finally {
                c.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new ServletException("Booking failed", e);
        }
    }

    private void bookings(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long uid = userId(req);

        if (uid == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        String sql = "SELECT bk.booking_reference,bk.booking_status,bk.total_amount," +
                "b.bus_name,r.source_city,r.destination_city,s.departure_time," +
                "GROUP_CONCAT(bs.seat_number) seats " +
                "FROM bookings bk JOIN schedules s ON s.id=bk.schedule_id " +
                "JOIN buses b ON b.id=s.bus_id " +
                "JOIN routes r ON r.id=s.route_id " +
                "LEFT JOIN booking_seats bs ON bs.booking_id=bk.id " +
                "WHERE bk.user_id=? GROUP BY bk.id ORDER BY bk.created_at DESC";

        try (Connection c = DB.getConnection();
             PreparedStatement p = c.prepareStatement(sql)) {

            p.setLong(1, uid);
            req.setAttribute("bookings", p.executeQuery());
            forward(req, resp, "bookings.jsp");

        } catch (SQLException e) {
            throw new ServletException("Bookings load failed", e);
        }
    }

    private Long userId(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        Object v = s == null ? null : s.getAttribute("userId");
        return v instanceof Long ? (Long) v : null;
    }

    private boolean blank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp, String page)
            throws ServletException, IOException {

        req.getRequestDispatcher(VIEWS + page).forward(req, resp);
    }
}
