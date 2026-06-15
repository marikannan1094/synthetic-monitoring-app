import { apiClient } from './client';
import type { 
  Website, 
  DashboardSummary, 
  WebsiteDetails, 
  MonitoringResult 
} from '../types';

export const websiteApi = {
  /**
   * Get all registered websites
   */
  listWebsites: async (): Promise<Website[]> => {
    const response = await apiClient.get<Website[]>('/api/websites');
    return response.data;
  },

  /**
   * Fetch a specific website configuration
   */
  getWebsite: async (id: number): Promise<Website> => {
    const response = await apiClient.get<Website>(`/api/websites/${id}`);
    return response.data;
  },

  /**
   * Register a new website to be monitored
   */
  createWebsite: async (data: { name: string; url: string; enabled?: boolean }): Promise<Website> => {
    const response = await apiClient.post<Website>('/api/websites', data);
    return response.data;
  },

  /**
   * Update the configuration details of a website
   */
  updateWebsite: async (id: number, data: { name: string; url: string }): Promise<Website> => {
    const response = await apiClient.put<Website>(`/api/websites/${id}`, data);
    return response.data;
  },

  /**
   * Delete a website configuration and its history
   */
  deleteWebsite: async (id: number): Promise<void> => {
    await apiClient.delete(`/api/websites/${id}`);
  },

  /**
   * Resume active monitoring for a website
   */
  enableMonitoring: async (id: number): Promise<Website> => {
    const response = await apiClient.patch<Website>(`/api/websites/${id}/enable`);
    return response.data;
  },

  /**
   * Pause active monitoring for a website
   */
  disableMonitoring: async (id: number): Promise<Website> => {
    const response = await apiClient.patch<Website>(`/api/websites/${id}/disable`);
    return response.data;
  },
};

export const dashboardApi = {
  /**
   * Get platform health summary metrics
   */
  getDashboardSummary: async (): Promise<DashboardSummary[]> => {
    const response = await apiClient.get<DashboardSummary[]>('/api/dashboard/summary');
    return response.data;
  },

  /**
   * Get detailed availability, latencies, and history for a website
   */
  getWebsiteDetails: async (id: number): Promise<WebsiteDetails> => {
    const response = await apiClient.get<WebsiteDetails>(`/api/dashboard/websites/${id}/details`);
    return response.data;
  },

  /**
   * Get raw chronological monitoring runs in the last 24h
   */
  getWebsiteHistory: async (id: number): Promise<MonitoringResult[]> => {
    const response = await apiClient.get<MonitoringResult[]>(`/api/dashboard/websites/${id}/history`);
    return response.data;
  },
};
