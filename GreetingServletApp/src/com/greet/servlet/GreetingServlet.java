package com.greet.servlet;

import com.greet.model.Greeting;
import com.greet.model.User;
import com.greet.service.GreetingService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import org.springframework.web.context.support.WebApplicationContextUtils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

/**
 * Handles greeting CRUD plus multipart image upload.
 *
 * <p>Mapped to {@code /greetings}, {@code /greetings/new}, {@code /greetings/edit}
 * and {@code /greetings/delete}. The {@code <multipart-config>} that enables
 * {@link HttpServletRequest#getPart(String)} is declared in {@code web.xml}.</p>
 *
 * <p>Uploaded files are written to {@link #UPLOAD_DIR} on disk and referenced in
 * the database by a relative {@code /uploads/...} path. A matching virtual
 * directory must be configured in Tomcat (see README) so the browser can load
 * the images.</p>
 */
public class GreetingServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private GreetingService greetingService;

    /** Absolute directory on disk where uploaded images are stored. */
    private static final String UPLOAD_DIR = "C:/greeting-app-uploads/";

    @Override
    public void init() throws ServletException {
        var context = WebApplicationContextUtils
                .getRequiredWebApplicationContext(getServletContext());
        this.greetingService = context.getBean(GreetingService.class);

        // Ensure the upload directory exists.
        File uploadFolder = new File(UPLOAD_DIR);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getRequestURI().substring(request.getContextPath().length());

        if (path.equals("/greetings")) {
            List<Greeting> greetingsList = greetingService.getAllGreetings();
            request.setAttribute("greetings", greetingsList);
            request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);

        } else if (path.equals("/greetings/new")) {
            request.setAttribute("title", "Create Greeting");
            request.setAttribute("actionUrl", "greetings/new");
            request.setAttribute("greeting", new Greeting());
            request.getRequestDispatcher("/WEB-INF/views/greeting-form.jsp").forward(request, response);

        } else if (path.equals("/greetings/edit")) {
            int id = Integer.parseInt(request.getParameter("id"));
            Greeting existing = greetingService.getGreetingById(id);
            if (existing != null) {
                request.setAttribute("title", "Edit Greeting");
                request.setAttribute("actionUrl", "greetings/edit?id=" + id);
                request.setAttribute("greeting", existing);
                request.getRequestDispatcher("/WEB-INF/views/greeting-form.jsp").forward(request, response);
            } else {
                response.sendRedirect(request.getContextPath() + "/greetings");
            }

        } else if (path.equals("/greetings/delete")) {
            int id = Integer.parseInt(request.getParameter("id"));
            greetingService.deleteGreeting(id);
            response.sendRedirect(request.getContextPath() + "/greetings");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getRequestURI().substring(request.getContextPath().length());
        User currentUser = (User) request.getSession().getAttribute("currentUser");

        if (path.equals("/greetings/new")) {
            String message = request.getParameter("message");

            Part filePart = request.getPart("imageFile");
            String imagePath = null;
            if (filePart != null && filePart.getSize() > 0) {
                imagePath = saveUploadedFile(filePart);
            }

            Greeting newGreet = new Greeting();
            newGreet.setMessage(message);
            newGreet.setImagePath(imagePath);
            newGreet.setCreatedById(currentUser != null ? currentUser.getId() : null);

            greetingService.createGreeting(newGreet);
            response.sendRedirect(request.getContextPath() + "/greetings");

        } else if (path.equals("/greetings/edit")) {
            int id = Integer.parseInt(request.getParameter("id"));
            String message = request.getParameter("message");
            String existingImagePath = request.getParameter("existingImagePath");

            Part filePart = request.getPart("imageFile");
            String imagePath = existingImagePath; // keep old image unless a new one is uploaded
            if (filePart != null && filePart.getSize() > 0) {
                imagePath = saveUploadedFile(filePart);
                // Remove the previous file from disk to avoid orphans.
                if (existingImagePath != null && !existingImagePath.isBlank()) {
                    deleteFile(existingImagePath);
                }
            }

            Greeting updatedGreet = new Greeting();
            updatedGreet.setId(id);
            updatedGreet.setMessage(message);
            updatedGreet.setImagePath(imagePath);

            greetingService.updateGreeting(updatedGreet);
            response.sendRedirect(request.getContextPath() + "/greetings");
        }
    }

    /**
     * Writes an uploaded part to {@link #UPLOAD_DIR} under a unique name and
     * returns the relative web path used to reference it later.
     */
    private String saveUploadedFile(Part part) throws IOException {
        String submittedFileName =
                Paths.get(part.getSubmittedFileName()).getFileName().toString();

        String fileExt = "";
        int extIndex = submittedFileName.lastIndexOf('.');
        if (extIndex > 0) {
            fileExt = submittedFileName.substring(extIndex);
        }

        String uniqueName = UUID.randomUUID().toString() + fileExt;
        String fullPath = UPLOAD_DIR + uniqueName;
        part.write(fullPath);

        return "/uploads/" + uniqueName;
    }

    /** Deletes a previously stored file given its relative {@code /uploads/...} path. */
    private void deleteFile(String relativePath) {
        String fileName = relativePath.replace("/uploads/", "");
        File file = new File(UPLOAD_DIR + fileName);
        if (file.exists()) {
            file.delete();
        }
    }
}
