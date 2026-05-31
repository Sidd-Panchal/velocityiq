package com.devinsights.config;

import com.devinsights.entity.*;
import com.devinsights.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private PullRequestRepository pullRequestRepository;

    @Autowired
    private DeploymentRepository deploymentRepository;

    @Autowired
    private ProductionBugRepository productionBugRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final Random random = new Random();

    @Override
    public void run(String... args) throws Exception {
        // Seed users if empty
        if (userRepository.count() == 0) {
            seedUsers();
        }

        // Seed developers and transactional SDLC data if empty
        if (developerRepository.count() == 0) {
            seedSdlcData();
        }
    }

    private void seedUsers() {
        // Create Developer User
        userRepository.save(User.builder()
                .username("dev")
                .email("dev@devinsights.com")
                .password(passwordEncoder.encode("password"))
                .role(Role.DEVELOPER)
                .build());

        // Create Manager User
        userRepository.save(User.builder()
                .username("manager")
                .email("manager@devinsights.com")
                .password(passwordEncoder.encode("password"))
                .role(Role.MANAGER)
                .build());

        // Create Admin User
        userRepository.save(User.builder()
                .username("admin")
                .email("admin@devinsights.com")
                .password(passwordEncoder.encode("password"))
                .role(Role.ADMIN)
                .build());
    }

    private void seedSdlcData() {
        LocalDateTime now = LocalDateTime.now();

        // 1. Seed Developers
        // Developer 1: high performer
        Developer dev1 = Developer.builder()
                .name("John Doe")
                .email("dev@devinsights.com") // match the dev account email to link profile
                .team("Alpha Team")
                .role("Senior Backend Engineer")
                .createdAt(now.minusMonths(6))
                .build();
        
        // Developer 2: high bug rate
        Developer dev2 = Developer.builder()
                .name("Jane Smith")
                .email("jane.smith@devinsights.com")
                .team("Alpha Team")
                .role("Full Stack Developer")
                .createdAt(now.minusMonths(5))
                .build();

        // Developer 3: slow cycle times, large PR bundles
        Developer dev3 = Developer.builder()
                .name("Bob Johnson")
                .email("bob.johnson@devinsights.com")
                .team("Alpha Team")
                .role("Frontend Engineer")
                .createdAt(now.minusMonths(4))
                .build();

        // Developer 4: balanced
        Developer dev4 = Developer.builder()
                .name("Alice Williams")
                .email("alice.williams@devinsights.com")
                .team("Beta Team")
                .role("Backend Developer")
                .createdAt(now.minusMonths(4))
                .build();

        dev1 = developerRepository.save(dev1);
        dev2 = developerRepository.save(dev2);
        dev3 = developerRepository.save(dev3);
        dev4 = developerRepository.save(dev4);

        // 2. Seed Deployments (Successful and Failed ones over 6 months)
        List<Deployment> deployments = new ArrayList<>();
        // Seed 4 deployments per week for 24 weeks
        for (int i = 168; i >= 0; i -= 3) {
            LocalDateTime deployDate = now.minusDays(i).plusHours(random.nextInt(12));
            boolean isSuccess = random.nextDouble() < 0.90; // 90% success rate
            
            deployments.add(Deployment.builder()
                    .deploymentDate(deployDate)
                    .status(isSuccess ? "SUCCESS" : "FAILURE")
                    .build());
        }
        deploymentRepository.saveAll(deployments);

        // 3. Seed Issues, PRs, and Bugs for each developer
        seedSdlcEvents(dev1, 60, 5, 2, 4);   // John: 60 issues, avg cycle 2-3 days, low bugs, high PRs
        seedSdlcEvents(dev2, 40, 6, 12, 5);  // Jane: 40 issues, avg cycle 3-4 days, high bugs (12), medium PRs
        seedSdlcEvents(dev3, 20, 16, 2, 12);  // Bob: 20 issues, avg cycle 16 days, low bugs, large cycle time (16)
        seedSdlcEvents(dev4, 35, 5, 3, 5);   // Alice: 35 issues, avg cycle 4-5 days, low bugs, medium PRs
    }

    private void seedSdlcEvents(Developer dev, int issuesCount, int avgCycleTimeDays, int bugsCount, int avgPrOpenDays) {
        LocalDateTime now = LocalDateTime.now();
        List<Issue> issues = new ArrayList<>();
        List<PullRequest> prs = new ArrayList<>();
        List<ProductionBug> bugs = new ArrayList<>();

        for (int i = 0; i < issuesCount; i++) {
            // Distribute issues over the last 150 days
            int daysAgo = random.nextInt(150) + 1;
            LocalDateTime created = now.minusDays(daysAgo).minusHours(random.nextInt(8));
            
            // Cycle Time
            int cycleDays = Math.max(1, avgCycleTimeDays + random.nextInt(5) - 2);
            LocalDateTime inProgress = created.plusHours(random.nextInt(24));
            LocalDateTime completed = inProgress.plusDays(cycleDays).plusHours(random.nextInt(6));

            String status = "COMPLETED";
            // Make a few issues currently IN_PROGRESS or TODO to represent current work
            if (i < 3) {
                status = "IN_PROGRESS";
                completed = null;
            } else if (i < 5) {
                status = "TODO";
                inProgress = null;
                completed = null;
            }

            Issue issue = Issue.builder()
                    .title("Task #" + (1000 + random.nextInt(9000)) + " " + dev.getRole() + " work")
                    .description("Detailed description of software component task assigned to " + dev.getName())
                    .developerId(dev.getId())
                    .status(status)
                    .createdDate(created)
                    .inProgressDate(inProgress)
                    .completedDate(completed)
                    .build();
            
            issues.add(issue);

            // Seed Pull Request associated with completed issues
            if (completed != null) {
                int prOpenAgo = Math.max(1, avgPrOpenDays + random.nextInt(3) - 1);
                LocalDateTime prOpened = inProgress.plusHours(2);
                LocalDateTime prMerged = completed.minusHours(random.nextInt(4));

                prs.add(PullRequest.builder()
                        .developerId(dev.getId())
                        .title("PR for " + issue.getTitle())
                        .openedDate(prOpened)
                        .mergedDate(prMerged)
                        .build());
            }
        }

        issueRepository.saveAll(issues);
        pullRequestRepository.saveAll(prs);

        // Seed Production Bugs for this developer
        // Find saved issues that are completed to link bugs to them
        List<Issue> completedIssues = issues.stream()
                .filter(i -> i.getCompletedDate() != null)
                .toList();

        for (int i = 0; i < bugsCount; i++) {
            if (completedIssues.isEmpty()) break;
            
            Issue relatedIssue = completedIssues.get(random.nextInt(completedIssues.size()));
            LocalDateTime bugReported = relatedIssue.getCompletedDate().plusDays(random.nextInt(10) + 1);

            bugs.add(ProductionBug.builder()
                    .developerId(dev.getId())
                    .issueId(relatedIssue.getId())
                    .title("Production Exception in: " + relatedIssue.getTitle())
                    .reportedDate(bugReported)
                    .build());
        }

        productionBugRepository.saveAll(bugs);
    }
}
