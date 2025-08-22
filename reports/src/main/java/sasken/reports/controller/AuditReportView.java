package sasken.reports.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import sasken.reports.model.AuditReport;
import sasken.reports.repository.AuditReportRepository;

import java.util.List;

@Controller
public class AuditReportView {

    @Autowired
    private AuditReportRepository reportRepo;

    @GetMapping("/reports")
    public String showReports(Model model) {
        List<AuditReport> reports = reportRepo.findAll();
        model.addAttribute("reports", reports);
        return "reports";  // renders reports.html
    }
}
