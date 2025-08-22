package sasken.reports.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sasken.reports.model.AuditReport;
import sasken.reports.repository.AuditReportRepository;

@Service
public class AuditReportServiceImpl implements AuditReportService {

    @Autowired
    private AuditReportRepository repo;

    @Override
    public List<AuditReport> getAllReports() {
        return repo.findAll();
    }

    @Override
    public void save(AuditReport report) {
        repo.save(report);
    }

    @Override
    public AuditReport getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    @Override
    public void deleteById(Long id) {
        repo.deleteById(id);
    }
}
