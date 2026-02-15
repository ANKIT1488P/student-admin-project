import java.io.IOException;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/CourseSubjectServlet")
public class CourseSubjectServlet extends HttpServlet {

  protected void doPost(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    try (Connection con = DBConnection.getConnection()) {

      // 1️⃣ Insert course
      PreparedStatement psCourse = con.prepareStatement(
        "INSERT INTO courses(course_name, fee) VALUES (?, ?)",
        Statement.RETURN_GENERATED_KEYS
      );
      psCourse.setString(1, req.getParameter("courseName"));
      psCourse.setInt(2, Integer.parseInt(req.getParameter("fee")));
      psCourse.executeUpdate();

      ResultSet rs = psCourse.getGeneratedKeys();
      rs.next();
      int courseId = rs.getInt(1);

      // 2️⃣ Insert subject linked to SAME course
      PreparedStatement psSubject = con.prepareStatement(
        "INSERT INTO subjects(course_id, subject_name) VALUES (?, ?)"
      );
      psSubject.setInt(1, courseId);
      psSubject.setString(2, req.getParameter("subjectName"));
      psSubject.executeUpdate();

      res.sendRedirect("admin-manage.html");

    } catch (Exception e) {
      e.printStackTrace();
      res.getWriter().println("Save failed");
    }
  }
}