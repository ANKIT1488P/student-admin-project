import java.io.IOException;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/UpdateFeeServlet")
public class UpdateFeeServlet extends HttpServlet {

  protected void doPost(HttpServletRequest req, HttpServletResponse res)
      throws IOException {

    try (Connection con = DBConnection.getConnection()) {

      int studentId = Integer.parseInt(req.getParameter("studentId"));
      int paidNow = Integer.parseInt(req.getParameter("paidAmount"));

      PreparedStatement ps = con.prepareStatement(
        "SELECT total_fee, paid_fee FROM students WHERE id=?"
      );
      ps.setInt(1, studentId);
      ResultSet rs = ps.executeQuery();
      rs.next();

      int total = rs.getInt("total_fee");
      int oldPaid = rs.getInt("paid_fee");

      int newPaid = oldPaid + paidNow;
      if (newPaid > total) {
        res.sendError(400, "Over payment");
        return;
      }

      int remaining = total - newPaid;

      PreparedStatement upd = con.prepareStatement(
        "UPDATE students SET paid_fee=?, remaining_fee=? WHERE id=?"
      );
      upd.setInt(1, newPaid);
      upd.setInt(2, remaining);
      upd.setInt(3, studentId);
      upd.executeUpdate();

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
