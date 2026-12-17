package edu.sau.swe307.hivedashboard;

import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AnalyticsController {

    private final HiveService hiveService;

    public AnalyticsController(HiveService hiveService) {
        this.hiveService = hiveService;
    }

    @GetMapping("/status")
    public Map<String, Object> status() {
        return hiveService.getStatus();
    }

    @GetMapping("/tables/{name}")
    public QueryResult tablePreview(@PathVariable String name) {
        return hiveService.getTablePreview(name);
    }

    @GetMapping("/queries/food-appliances")
    public QueryResult foodAppliances() {
        return hiveService.getFoodAppliances();
    }

    @GetMapping("/queries/top-department")
    public QueryResult topDepartment() {
        return hiveService.getTopDepartment();
    }

    @GetMapping("/queries/top-spender")
    public QueryResult topSpender() {
        return hiveService.getTopSpender();
    }

    @PostMapping("/query")
    public QueryResult customQuery(@RequestBody Map<String, String> body) {
        String sql = body.getOrDefault("sql", "");
        return hiveService.executeQuery("Custom HiveQL Query", sql);
    }
}
