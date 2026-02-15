import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Base64;

import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/StudentServlet")
@MultipartConfig
public class StudentServlet extends HttpServlet {

 protected void doPost(HttpServletRequest req, HttpServletResponse res)
 throws IOException {

  try(Connection con = DBConnection.getConnection()){

   HttpSession session = req.getSession(false);
   int userId = (int) session.getAttribute("userId");

   String photoName = "default.png";

   /* 🔥 FINAL FIX → REAL PROJECT FOLDER PATH */
   String uploadPath = getServletContext().getRealPath("/images");
File uploadDir = new File(uploadPath);
if(!uploadDir.exists()) uploadDir.mkdirs();

System.out.println("🔥 IMAGE PATH = "+uploadPath);
   /* ================= FILE UPLOAD ================= */
   Part photo = req.getPart("photo");

   if(photo != null && photo.getSize() > 0){
     photoName = System.currentTimeMillis()+"_"+photo.getSubmittedFileName();
     photo.write(uploadPath + File.separator + photoName);
     System.out.println("🔥 UPLOAD PHOTO SAVED = "+photoName);
   }

   /* ================= CAMERA PHOTO ================= */
   String cameraPhoto = req.getParameter("cameraPhoto");

   if(cameraPhoto != null && cameraPhoto.startsWith("data:image")){
     String base64 = cameraPhoto.split(",")[1];
     byte[] img = Base64.getDecoder().decode(base64);

     photoName = "cam_"+System.currentTimeMillis()+".png";
     File file = new File(uploadPath,photoName);
     Files.write(file.toPath(),img);

     System.out.println("🔥 CAMERA PHOTO SAVED = "+photoName);
   }

   /* ================= INSERT DB ================= */
   PreparedStatement ps = con.prepareStatement(
   "INSERT INTO students (user_id,first_name,middle_name,last_name,phone,address,course_id,subject_id,total_fee,paid_fee,remaining_fee,photo) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)");

   ps.setInt(1,userId);
   ps.setString(2,req.getParameter("firstName"));
   ps.setString(3,req.getParameter("middleName"));
   ps.setString(4,req.getParameter("lastName"));
   ps.setString(5,req.getParameter("phone"));
   ps.setString(6,req.getParameter("address"));
   ps.setInt(7,Integer.parseInt(req.getParameter("course")));
   ps.setInt(8,Integer.parseInt(req.getParameter("subject")));
   ps.setInt(9,Integer.parseInt(req.getParameter("totalFee")));
   ps.setInt(10,Integer.parseInt(req.getParameter("paidFee")));
   ps.setInt(11,Integer.parseInt(req.getParameter("remainingFee")));
   ps.setString(12,photoName);

   ps.executeUpdate();

   System.out.println("🔥 STUDENT SAVED SUCCESS");
   res.sendRedirect("student-form.html?success=true");

  }catch(Exception e){
   e.printStackTrace();
   res.getWriter().println("Student save failed: "+e.getMessage());
  }
 }
}
