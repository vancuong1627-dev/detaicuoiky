package server.servlet;

import common.model.Court;
import server.db.CourtDAO;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class CourtServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final CourtDAO courtDAO = new CourtDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        try {
            List<Court> courts = courtDAO.getAllCourts();
            request.setAttribute("courts", courts);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Không thể tải danh sách sân từ cơ sở dữ liệu!");
        }
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }
}
