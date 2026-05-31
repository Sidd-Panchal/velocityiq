import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Auto-inject JWT token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Define Mock Data for Fallback
const MOCK_DEVELOPERS = [
  { id: 1, name: 'John Doe', email: 'dev@devinsights.com', team: 'Alpha Team', role: 'Senior Backend Engineer', createdAt: '2025-11-30T12:00:00' },
  { id: 2, name: 'Jane Smith', email: 'jane.smith@devinsights.com', team: 'Alpha Team', role: 'Full Stack Developer', createdAt: '2025-12-15T12:00:00' },
  { id: 3, name: 'Bob Johnson', email: 'bob.johnson@devinsights.com', team: 'Alpha Team', role: 'Frontend Engineer', createdAt: '2026-01-10T12:00:00' },
  { id: 4, name: 'Alice Williams', email: 'alice.williams@devinsights.com', team: 'Beta Team', role: 'Backend Developer', createdAt: '2026-01-15T12:00:00' }
];

const getMockMetrics = (id: number, name: string) => {
  if (id === 1) { // High performer
    return {
      developerId: 1, developerName: name, leadTimeDays: 2.1, cycleTimeDays: 3.2, bugRatePercent: 3.3,
      deploymentFrequencyPerMonth: 14.0, prThroughputPerMonth: 12.0, healthScore: 94.2,
      completedIssuesCount: 60, mergedPRsCount: 58, productionBugsCount: 2
    };
  } else if (id === 2) { // High bugs
    return {
      developerId: 2, developerName: name, leadTimeDays: 6.2, cycleTimeDays: 4.1, bugRatePercent: 30.0,
      deploymentFrequencyPerMonth: 5.0, prThroughputPerMonth: 6.0, healthScore: 64.5,
      completedIssuesCount: 40, mergedPRsCount: 38, productionBugsCount: 12
    };
  } else if (id === 3) { // Long cycles
    return {
      developerId: 3, developerName: name, leadTimeDays: 12.4, cycleTimeDays: 16.2, bugRatePercent: 10.0,
      deploymentFrequencyPerMonth: 1.0, prThroughputPerMonth: 2.0, healthScore: 48.2,
      completedIssuesCount: 20, mergedPRsCount: 18, productionBugsCount: 2
    };
  } else { // Balanced
    return {
      developerId: 4, developerName: name, leadTimeDays: 4.2, cycleTimeDays: 5.1, bugRatePercent: 5.7,
      deploymentFrequencyPerMonth: 5.0, prThroughputPerMonth: 6.0, healthScore: 84.8,
      completedIssuesCount: 35, mergedPRsCount: 32, productionBugsCount: 2
    };
  }
};

const getMockRecommendations = (id: number) => {
  const localKey = `mock_recs_dev_${id}`;
  const saved = localStorage.getItem(localKey);
  if (saved) return JSON.parse(saved);

  let recs = [];
  if (id === 1) {
    // No recommendations needed for high performer
  } else if (id === 2) {
    recs.push({
      id: 201, developerId: 2, ruleName: 'BUG_RATE', priority: 'HIGH', status: 'PENDING', createdAt: new Date().toISOString(),
      description: 'Increase test coverage and review quality. A production bug rate of 30.0% exceeds the target threshold of 15%.'
    });
  } else if (id === 3) {
    recs.push({
      id: 301, developerId: 3, ruleName: 'LEAD_TIME', priority: 'MEDIUM', status: 'PENDING', createdAt: new Date().toISOString(),
      description: 'Break large PRs into smaller changes. Average lead time of 12.4 days exceeds the target threshold of 10 days.'
    });
    recs.push({
      id: 302, developerId: 3, ruleName: 'CYCLE_TIME', priority: 'HIGH', status: 'PENDING', createdAt: new Date().toISOString(),
      description: 'Reduce task size and remove blockers earlier. Average task cycle time of 16.2 days exceeds the target threshold of 14 days.'
    });
    recs.push({
      id: 303, developerId: 3, ruleName: 'DEPLOYMENT_FREQUENCY', priority: 'MEDIUM', status: 'PENDING', createdAt: new Date().toISOString(),
      description: 'Improve CI/CD automation. Successful deployments frequency of 1.0 per month is below target of 4.'
    });
  } else {
    recs.push({
      id: 401, developerId: 4, ruleName: 'PR_THROUGHPUT', priority: 'LOW', status: 'PENDING', createdAt: new Date().toISOString(),
      description: 'Review workflow bottlenecks. Merged PR throughput of 6.0 per month is slightly below the target of 10.'
    });
  }

  localStorage.setItem(localKey, JSON.stringify(recs));
  return recs;
};

const getMockAIInsight = (id: number, name: string) => {
  if (id === 1) {
    return {
      id: 1001, developerId: 1, priority: 'LOW', createdAt: new Date().toISOString(),
      summary: `${name} displays exceptional engineering delivery indices. Adherence to testing coverage requirements and low cycle periods indicate a highly optimized workflow.`,
      rootCauses: ['Strong code modularity and local tests verification', 'Highly focused review execution timelines'],
      risks: ['Burnout risk if high performance levels are maintained without scheduled breathing room'],
      recommendations: ['Mentor junior peers on refactoring patterns', 'Automate repetitive documentation processes']
    };
  } else if (id === 2) {
    return {
      id: 1002, developerId: 2, priority: 'HIGH', createdAt: new Date().toISOString(),
      summary: `${name} has a strong velocity output, but is bottlenecked by a high defect escape rate of 30.0%. Core code requires increased testing rigors.`,
      rootCauses: ['Rushed feature integrations bypassing integration tests', 'PR reviews focused on styling instead of behavioral checks'],
      risks: ['Frequent production regression bugs disrupting sprints', 'Increased QA manual testing overhead'],
      recommendations: ['Enforce checklist for pull request reviewers', 'Implement test-driven development (TDD) on core paths']
    };
  } else if (id === 3) {
    return {
      id: 1003, developerId: 3, priority: 'HIGH', createdAt: new Date().toISOString(),
      summary: `${name} is currently blocked by lengthy code reviews and large task scopes, resulting in an average cycle time of 16.2 days.`,
      rootCauses: ['PR bundles contain too many modified files, complicating peer reviews', 'Protracted manual deployment verification cycles'],
      risks: ['Postponed sprint deliverables', 'Accumulation of merge conflicts in local branches'],
      recommendations: ['Deconstruct JIRA issues into sub-tasks (< 3 days effort)', 'Adopt trunk-based development with smaller commits']
    };
  } else {
    return {
      id: 1004, developerId: 4, priority: 'MEDIUM', createdAt: new Date().toISOString(),
      summary: `${name} maintains stable metrics, but PR throughput is slightly constrained. Collaboration pipelines can be optimized.`,
      rootCauses: ['Open pull requests waiting long for peer code reviews'],
      risks: ['Slow feedback loop on completed items'],
      recommendations: ['Trigger team Slack notifications when PRs remain unreviewed for over 24 hours']
    };
  }
};

const getMockTrends = (id: number) => {
  const months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'];
  if (id === 1) {
    return months.map((m, i) => ({ month: m, leadTimeDays: 3.5 - i * 0.3, cycleTimeDays: 4.8 - i * 0.3, bugRatePercent: 4.5 - i * 0.2, completedIssuesCount: 8 + i, mergedPRsCount: 7 + i, productionBugsCount: 0, healthScore: 85 + i * 2 }));
  } else if (id === 2) {
    return months.map((m, i) => ({ month: m, leadTimeDays: 5.5, cycleTimeDays: 4.2, bugRatePercent: 15.0 + i * 3, completedIssuesCount: 6, mergedPRsCount: 6, productionBugsCount: 2, healthScore: 75 - i * 2 }));
  } else if (id === 3) {
    return months.map((m, i) => ({ month: m, leadTimeDays: 14.0 - i * 0.4, cycleTimeDays: 18.0 - i * 0.4, bugRatePercent: 10.0, completedIssuesCount: 3, mergedPRsCount: 3, productionBugsCount: 0, healthScore: 40 + i * 1.5 }));
  } else {
    return months.map((m, i) => ({ month: m, leadTimeDays: 4.5, cycleTimeDays: 5.5, bugRatePercent: 6.0, completedIssuesCount: 5 + i % 2, mergedPRsCount: 5 + i % 2, productionBugsCount: 0, healthScore: 82 + i % 2 }));
  }
};

const getMockTimeline = (id: number) => {
  if (id === 1) {
    return [
      { eventType: 'SLOW_PR', title: 'PR Review Delayed', description: 'PR "Setup OAuth config" took 5.2 days to review.', timestamp: new Date(Date.now() - 3600 * 24 * 5 * 1000).toISOString(), impact: 'LOW' }
    ];
  } else if (id === 2) {
    return [
      { eventType: 'BUG', title: 'Production Defect Reported', description: 'Exception thrown in checkout API: NullPointer exception.', timestamp: new Date(Date.now() - 3600 * 24 * 2 * 1000).toISOString(), impact: 'HIGH' },
      { eventType: 'BUG', title: 'Critical Regression Found', description: 'Defect: Billing calculations ignore promotional discounts.', timestamp: new Date(Date.now() - 3600 * 24 * 10 * 1000).toISOString(), impact: 'HIGH' }
    ];
  } else if (id === 3) {
    return [
      { eventType: 'SLOW_ISSUE', title: 'Cycle SLA Violated', description: 'Task "Refactor legacy charts dashboard" took 18 days in progress.', timestamp: new Date(Date.now() - 3600 * 24 * 1 * 1000).toISOString(), impact: 'HIGH' },
      { eventType: 'SLOW_PR', title: 'Merge Cycle SLA Violated', description: 'PR "Add Recharts components" was open 14 days before merge.', timestamp: new Date(Date.now() - 3600 * 24 * 8 * 1000).toISOString(), impact: 'MEDIUM' }
    ];
  } else {
    return [];
  }
};

// Intercept AXIOS failures and return mock database
api.interceptors.response.use(
  (response) => response,
  (error) => {
    // If it's a network error (backend offline) or returns 404, check mock failover
    if (!error.response || error.response.status === 404 || error.response.status === 500) {
      const url = error.config.url || '';
      const method = error.config.method || '';

      console.warn(`Backend server offline. Activating mock-failover layer for ${method.toUpperCase()} ${url}`);

      // 1. Auth Login
      if (url.includes('/api/auth/login')) {
        const payload = JSON.parse(error.config.data);
        const username = payload.username.toLowerCase();
        let role = 'DEVELOPER';
        let devId = 1;

        if (username === 'manager') {
          role = 'MANAGER';
          devId = null as any;
        } else if (username === 'admin') {
          role = 'ADMIN';
          devId = null as any;
        } else if (username === 'jane') {
          devId = 2;
        } else if (username === 'bob') {
          devId = 3;
        } else if (username === 'alice') {
          devId = 4;
        }

        return Promise.resolve({
          data: {
            token: 'mock-jwt-failover-token-1293u1283',
            username: payload.username,
            email: `${payload.username}@devinsights.com`,
            role: role,
            developerId: devId
          }
        });
      }

      // 2. Auth Register
      if (url.includes('/api/auth/register')) {
        const payload = JSON.parse(error.config.data);
        return Promise.resolve({
          data: {
            token: 'mock-jwt-failover-token-1293u1283',
            username: payload.username,
            email: payload.email,
            role: payload.role,
            developerId: payload.role === 'DEVELOPER' ? 1 : null
          }
        });
      }

      // 3. Developer Dashboard Data
      if (url.includes('/api/dashboard/')) {
        const parts = url.split('/');
        const devId = parseInt(parts[parts.length - 1]) || 1;
        const dev = MOCK_DEVELOPERS.find(d => d.id === devId) || MOCK_DEVELOPERS[0];
        
        return Promise.resolve({
          data: {
            developerId: dev.id,
            developerName: dev.name,
            developerTeam: dev.team,
            developerRole: dev.role,
            metrics: getMockMetrics(dev.id, dev.name),
            recommendations: getMockRecommendations(dev.id),
            aiInsight: getMockAIInsight(dev.id, dev.name),
            trends: getMockTrends(dev.id),
            rootCauseTimeline: getMockTimeline(dev.id)
          }
        });
      }

      // 4. AI Insight Forced Refresh
      if (url.includes('/api/ai/analyze')) {
        const payload = JSON.parse(error.config.data);
        const devId = payload.developerId || 1;
        const dev = MOCK_DEVELOPERS.find(d => d.id === devId) || MOCK_DEVELOPERS[0];
        return Promise.resolve({
          data: getMockAIInsight(devId, dev.name)
        });
      }

      // 5. Recommendations List
      if (url.includes('/api/recommendations/')) {
        const parts = url.split('/');
        const devId = parseInt(parts[parts.length - 1]) || 1;
        return Promise.resolve({
          data: getMockRecommendations(devId)
        });
      }

      // 6. Recommendation Status Update
      if (url.includes('/api/recommendations/') && url.includes('/status')) {
        const parts = url.split('?')[0].split('/');
        const recId = parseInt(parts[parts.length - 2]);
        
        // Find devId associated with this recommendation
        let devId = 1;
        if (recId >= 200 && recId < 300) devId = 2;
        if (recId >= 300 && recId < 400) devId = 3;
        if (recId >= 400 && recId < 500) devId = 4;

        const urlParams = new URLSearchParams(url.split('?')[1]);
        const newStatus = urlParams.get('status') || 'PENDING';

        const localKey = `mock_recs_dev_${devId}`;
        const savedRecs = getMockRecommendations(devId);
        const updated = savedRecs.map((r: any) => {
          if (r.id === recId) {
            r.status = newStatus;
          }
          return r;
        });

        localStorage.setItem(localKey, JSON.stringify(updated));
        const matchedRec = updated.find((r: any) => r.id === recId);
        return Promise.resolve({ data: matchedRec });
      }

      // 7. Team Summary
      if (url.includes('/api/team/summary')) {
        const devSummaries = MOCK_DEVELOPERS.map(d => {
          const metrics = getMockMetrics(d.id, d.name);
          return {
            developerId: d.id,
            name: d.name,
            role: d.role,
            healthScore: metrics.healthScore,
            leadTimeDays: metrics.leadTimeDays,
            cycleTimeDays: metrics.cycleTimeDays,
            bugRatePercent: metrics.bugRatePercent,
            completedIssuesCount: metrics.completedIssuesCount,
            mergedPRsCount: metrics.mergedPRsCount
          };
        });

        const teamTrends = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun'].map((m, i) => {
          return {
            month: m,
            averageHealthScore: 78.5 + i % 2,
            deploymentCount: 18 + i * 2,
            bugCount: 6 - i % 2,
            completedIssuesCount: 45 + i * 3,
            mergedPRsCount: 40 + i * 2
          };
        });

        const teamSummary = {
          teamName: 'Alpha Team',
          teamHealthScore: 72.9,
          averageLeadTimeDays: 6.2,
          averageCycleTimeDays: 7.2,
          averageBugRatePercent: 12.2,
          totalCompletedIssues: 155,
          totalMergedPRs: 140,
          totalProductionBugs: 18,
          developers: devSummaries,
          healthTrends: teamTrends,
          bottlenecks: [
            'Quality Alert: Jane Smith has an elevated production bug rate of 30.0%.',
            "Velocity Alert: Bob Johnson's task cycle time of 16.2 days exceeds the target threshold.",
            'Deployment Pipeline: Bob Johnson has a high Lead Time of 12.4 days, indicating blockages in PR reviews.'
          ],
          aiTeamSummary: 'Executive Summary for Alpha Team: Operational Health is rated at 72.9/100. The team displays stable overall performance, but there are specific areas needing minor refinement. The primary challenge is quality assurance, with production defects exceeding target levels. Focused peer code review is highly recommended. Immediate action should also be taken to deconstruct Bob Johnsons task scope to reduce cycle times.'
        };

        return Promise.resolve({ data: teamSummary });
      }
    }

    return Promise.reject(error);
  }
);

export default api;
