package sasken.reports.service;

import java.util.List;
import sasken.reports.model.AuditReport;

public interface AuditReportService {
    List<AuditReport> getAllReports();
    void save(AuditReport report);
    AuditReport getById(Long id);
    void deleteById(Long id);
}
