package sasken.reports.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sasken.reports.model.AuditReport;
import sasken.reports.repository.AuditReportRepository;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

@Controller
public class UploadController {

    // Save path = [project_root]/certificates/
    private static final String UPLOAD_DIR = System.getProperty("user.dir") + File.separator + "certificates";

    @Autowired
    private AuditReportRepository reportRepo;

    @PostMapping("/uploadCertificate")
    public String uploadCertificate(@RequestParam("reportId") Long reportId,
                                    @RequestParam("certificateFile") MultipartFile file) {
        Optional<AuditReport> optionalReport = reportRepo.findById(reportId);
        if (optionalReport.isEmpty()) {
            return "redirect:/reports"; // Return if report not found
        }

        AuditReport report = optionalReport.get();

        try {
            // Create folder if not exists
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            // Save file with original name
            String filename = file.getOriginalFilename();
            File dest = new File(uploadDir, filename);
            file.transferTo(dest);

            // Save relative path to DB (this path will be used in HTML link)
            report.setCertificatePath("/certificates/" + filename);
            reportRepo.save(report);

        } catch (IOException e) {
            e.printStackTrace(); // Log error
        }

        return "redirect:/reports"; // Go back to reports page
    }
}
