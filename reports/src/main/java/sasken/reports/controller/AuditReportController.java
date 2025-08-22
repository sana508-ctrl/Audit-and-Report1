package sasken.reports.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sasken.reports.model.AuditReport;
import sasken.reports.repository.AuditReportRepository;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@RestController
@RequestMapping("/api/chart-data")
public class AuditReportController {

    @Autowired
    private AuditReportRepository reportRepo;

    // ✅ Endpoint for dashboard summary chart data
    @GetMapping("/summary")
    public Map<String, Object> getChartData() {
        List<AuditReport> reports = reportRepo.findAll();

        Map<String, List<Integer>> usageMap = new HashMap<>();
        int approved = 0, notApproved = 0;
        int subscribed = 0, unsubscribed = 0;

        for (AuditReport r : reports) {
            usageMap.computeIfAbsent(r.getDepartment(), k -> new ArrayList<>()).add(r.getUsagePercentage());

            if (r.isApproved()) approved++;
            else notApproved++;

            if (r.isSubscribed()) subscribed++;
            else unsubscribed++;
        }

        Map<String, Double> avgUsage = new HashMap<>();
        usageMap.forEach((dept, values) -> {
            double avg = values.stream().mapToInt(i -> i).average().orElse(0);
            avgUsage.put(dept, avg);
        });

        Map<String, Object> response = new HashMap<>();
        response.put("avgUsage", avgUsage);
        response.put("approved", approved);
        response.put("notApproved", notApproved);
        response.put("subscribed", subscribed);
        response.put("unsubscribed", unsubscribed);

        return response;
    }

    // ✅ New Endpoint for downloading certificate files
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadCertificate(@PathVariable Long id) {
        Optional<AuditReport> reportOpt = reportRepo.findById(id);

        if (reportOpt.isEmpty() || reportOpt.get().getCertificatePath() == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            Path filePath = Paths.get(reportOpt.get().getCertificatePath());
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"" + filePath.getFileName().toString() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
