package sasken.reports.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sasken.reports.model.AuditReport;

public interface AuditReportRepository extends JpaRepository<AuditReport, Long> {
}
