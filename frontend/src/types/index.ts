export interface Website {
  id: number;
  name: string;
  url: string;
  enabled: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface MonitoringResult {
  id: number;
  websiteId: number;
  timestamp: string;
  responseTimeMs: number;
  statusCode: number | null;
  success: boolean;
  errorMessage: string | null;
}

export interface DashboardSummary {
  websiteId: number;
  name: string;
  url: string;
  enabled: boolean;
  lastCheckSuccess: boolean | null;
  lastCheckStatusCode: number | null;
  lastCheckTimestamp: string | null;
  availabilityPercentage: number | null;
  averageResponseTimeMs: number | null;
}

export interface WebsiteDetails {
  website: Website;
  latestResult: MonitoringResult | null;
  availabilityPercentage: number;
  averageResponseTimeMs: number;
  recentHistory: MonitoringResult[];
}

export interface Incident {
  id: string; // generated client-side uuid or composite
  websiteId: number;
  websiteName: string;
  websiteUrl: string;
  startTime: string;
  endTime: string | null; // null if ongoing
  durationMs: number | null; // null if ongoing
  errorMessage: string | null;
}
