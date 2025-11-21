import java.io.File;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 1, // 1MB
        maxFileSize = 1024 * 1024 * 50,      // 50MB
        maxRequestSize = 1024 * 1024 * 55    // 55MB
)
@WebServlet("/ProfileServlet")
public class ProfileServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "uploads";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // --- Get Form Fields ---
        String fullName = request.getParameter("fullName").toUpperCase();
        String studentId = request.getParameter("studentId");
        String program = request.getParameter("program").toUpperCase();
        String email = request.getParameter("email");
        String hobbies = request.getParameter("hobbies");
        String intro = request.getParameter("intro");
        String[] hobbiesArray = hobbies.split(",");

        String fileName = null;
        String profileImagePath = "default.jpg"; // fallback image

        try {
            Part filePart = request.getPart("profileImage");
            fileName = filePart.getSubmittedFileName();

            if (fileName != null && !fileName.isEmpty()) {

                // ✅ FIXED: Correct GlassFish upload path
                String uploadFilePath = getServletContext().getRealPath("/") 
                                        + File.separator + UPLOAD_DIR;

                // Debug print
                System.out.println("UPLOAD DIR = " + uploadFilePath);

                // Create directory if missing
                File uploadDir = new File(uploadFilePath);
                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }

                // Save uploaded file
                filePart.write(uploadFilePath + File.separator + fileName);

                // Path for JSP to display image
                profileImagePath = request.getContextPath() + "/" + UPLOAD_DIR + "/" + fileName;
            }

        } catch (Exception e) {
            System.err.println("File upload failed: " + e.getMessage());
        }

        // --- Send data to JSP ---
        request.setAttribute("fullName", fullName);
        request.setAttribute("studentId", studentId);
        request.setAttribute("program", program);
        request.setAttribute("email", email);
        request.setAttribute("hobbiesArray", hobbiesArray);
        request.setAttribute("intro", intro);
        request.setAttribute("profileImagePath", profileImagePath);

        request.getRequestDispatcher("profile.jsp").forward(request, response);
    }
}
