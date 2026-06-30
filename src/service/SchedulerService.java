package service;

import java.time.LocalDateTime;

public final class SchedulerService {
    private static final SchedulerService INSTANCE = new SchedulerService();

    private SchedulerService() {
    }

    public static SchedulerService getInstance() {
        return INSTANCE;
    }

    public void runMaintenanceJobs() {
        RaceService.getInstance().closeRegistrationWindows();
        ForumService.getInstance().autoDeleteOldPosts();
        AnalyticsService.getInstance().updateInactivityFlags();
        audit("SCHEDULER", "Maintenance jobs executed");
    }

    private void audit(String action, String details) {
        String log = LocalDateTime.now() + " | " + action + " | " + details;
        database.DataStore.getInstance().addAuditLog(log);
        util.FileUtil.appendLine("data/auditlogs.txt", log);
    }
}