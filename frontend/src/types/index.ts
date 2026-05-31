export interface User {
  username: string;
  email: string;
  role: 'DEVELOPER' | 'MANAGER' | 'ADMIN';
  developerId?: number;
}

export interface AuthResponse {
  token: string;
  username: string;
  email: string;
  role: 'DEVELOPER' | 'MANAGER' | 'ADMIN';
  developerId?: number;
}

export interface Developer {
  id: number;
  name: string;
  email: string;
  team: string;
  role: string;
  createdAt: string;
}

export interface DeveloperMetrics {
  developerId: number;
  developerName: string;
  leadTimeDays: number;
  cycleTimeDays: number;
  bugRatePercent: number;
  deploymentFrequencyPerMonth: number;
  prThroughputPerMonth: number;
  healthScore: number;
  completedIssuesCount: number;
  mergedPRsCount: number;
  productionBugsCount: number;
}

export interface Recommendation {
  id: number;
  developerId: number;
  ruleName: string;
  description: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH';
  status: 'PENDING' | 'IN_PROGRESS' | 'RESOLVED';
  createdAt: string;
}

export interface AIInsight {
  id: number;
  developerId: number;
  summary: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH';
  rootCauses: string[];
  risks: string[];
  recommendations: string[];
  createdAt: string;
}

export interface MonthlyTrend {
  month: string;
  leadTimeDays: number;
  cycleTimeDays: number;
  bugRatePercent: number;
  completedIssuesCount: number;
  mergedPRsCount: number;
  productionBugsCount: number;
  healthScore: number;
}

export interface TimelineItem {
  eventType: 'BUG' | 'SLOW_PR' | 'SLOW_ISSUE' | 'DEPLOYMENT_FAILURE';
  title: string;
  description: string;
  timestamp: string;
  impact: 'LOW' | 'MEDIUM' | 'HIGH';
}

export interface DeveloperDashboardData {
  developerId: number;
  developerName: string;
  developerTeam: string;
  developerRole: string;
  metrics: DeveloperMetrics;
  recommendations: Recommendation[];
  aiInsight: AIInsight;
  trends: MonthlyTrend[];
  rootCauseTimeline: TimelineItem[];
}

export interface DeveloperHealthSummary {
  developerId: number;
  name: string;
  role: string;
  healthScore: number;
  leadTimeDays: number;
  cycleTimeDays: number;
  bugRatePercent: number;
  completedIssuesCount: number;
  mergedPRsCount: number;
}

export interface TeamTrendPoint {
  month: string;
  averageHealthScore: number;
  deploymentCount: number;
  bugCount: number;
  completedIssuesCount: number;
  mergedPRsCount: number;
}

export interface TeamSummary {
  teamName: string;
  teamHealthScore: number;
  averageLeadTimeDays: number;
  averageCycleTimeDays: number;
  averageBugRatePercent: number;
  totalCompletedIssues: number;
  totalMergedPRs: number;
  totalProductionBugs: number;
  developers: DeveloperHealthSummary[];
  healthTrends: TeamTrendPoint[];
  bottlenecks: string[];
  aiTeamSummary: string;
}
