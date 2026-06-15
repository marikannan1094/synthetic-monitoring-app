import { dashboardApi } from '../api/api';
import type { Incident, MonitoringResult } from '../types';

export const incidentService = {
  /**
   * Extract incidents from a chronological list of monitoring results for a specific website.
   * Groups contiguous blocks of failed checks into unique outage incidents.
   */
  extractIncidents: (
    history: MonitoringResult[], 
    websiteId: number, 
    websiteName: string, 
    websiteUrl: string
  ): Incident[] => {
    const incidents: Incident[] = [];
    let activeIncident: Incident | null = null;

    // Ensure sorted chronologically ascending to follow incident progression
    const sortedHistory = [...history].sort(
      (a, b) => new Date(a.timestamp).getTime() - new Date(b.timestamp).getTime()
    );

    sortedHistory.forEach((run) => {
      if (!run.success) {
        // Outage/failure detected
        if (!activeIncident) {
          activeIncident = {
            id: `inc-${websiteId}-${new Date(run.timestamp).getTime()}`,
            websiteId,
            websiteName,
            websiteUrl,
            startTime: run.timestamp,
            endTime: null,
            durationMs: null,
            errorMessage: run.errorMessage || 'HTTP health check failed',
          };
        }
      } else {
        // Check succeeded - resolve active incident if one was ongoing
        if (activeIncident) {
          const endTime = run.timestamp;
          const durationMs = new Date(endTime).getTime() - new Date(activeIncident.startTime).getTime();
          
          incidents.push({
            ...activeIncident,
            endTime,
            durationMs,
          });
          activeIncident = null;
        }
      }
    });

    // If the loop finished and the website was still failed, mark as ongoing
    if (activeIncident) {
      incidents.push(activeIncident);
    }

    // Return newest incidents first (descending order)
    return incidents.reverse();
  },

  /**
   * Compile incidents across all websites by resolving their histories in parallel.
   */
  compileAllIncidents: async (
    websites: { id: number; name: string; url: string }[]
  ): Promise<Incident[]> => {
    const promises = websites.map(async (site) => {
      try {
        const history = await dashboardApi.getWebsiteHistory(site.id);
        return incidentService.extractIncidents(history, site.id, site.name, site.url);
      } catch (err) {
        console.error(`Failed to compile incidents for website ${site.name}:`, err);
        return [];
      }
    });

    const results = await Promise.all(promises);
    const flatIncidents = results.flat();

    // Sort globally by outage start time descending (newest first)
    return flatIncidents.sort(
      (a, b) => new Date(b.startTime).getTime() - new Date(a.startTime).getTime()
    );
  }
};
