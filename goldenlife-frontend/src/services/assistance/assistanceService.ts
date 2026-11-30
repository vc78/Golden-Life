import { apiClient } from '@/services/api/client'
import type {
  AssistanceHubHighlights,
  AssistanceRequestPayload,
  BusinessSupportProgram,
  EducationOpportunity,
  EmployerJobPayload,
  HealthcareFacility,
  InsurancePlan,
  JobListing,
  PropertyListing,
  PropertySubmissionPayload,
  UniversalSearchResult,
} from '@/types/assistance'

/**
 * Smart Benefit Assistance Hub API service.
 * Connects to Spring Boot assistance, directory, and verified partner APIs.
 */
export const assistanceService = {
  async getHighlights(city?: string, signal?: AbortSignal): Promise<AssistanceHubHighlights> {
    const { data } = await apiClient.get<AssistanceHubHighlights>('/api/assistance/highlights', {
      params: city ? { city } : undefined,
      signal,
    })
    return data
  },

  async universalSearch(
    query: string,
    city?: string,
    signal?: AbortSignal,
  ): Promise<UniversalSearchResult[]> {
    const { data } = await apiClient.get<UniversalSearchResult[]>('/api/assistance/search', {
      params: { q: query, city },
      signal,
    })
    return data
  },

  async submitAssistanceRequest(payload: AssistanceRequestPayload): Promise<{ id: string }> {
    const { data } = await apiClient.post<{ id: string }>('/api/assistance/requests', payload)
    return data
  },

  // Insurance
  async listInsurancePlans(
    params?: { category?: string; q?: string },
    signal?: AbortSignal,
  ): Promise<InsurancePlan[]> {
    const { data } = await apiClient.get<InsurancePlan[]>('/api/assistance/insurance/plans', {
      params,
      signal,
    })
    return data
  },

  // Real Estate
  async listProperties(
    params?: Record<string, string | number | boolean | undefined>,
    signal?: AbortSignal,
  ): Promise<PropertyListing[]> {
    const { data } = await apiClient.get<PropertyListing[]>('/api/assistance/real-estate', {
      params,
      signal,
    })
    return data
  },

  async getPropertyDetail(id: string, signal?: AbortSignal): Promise<PropertyListing> {
    const { data } = await apiClient.get<PropertyListing>(
      `/api/assistance/real-estate/${encodeURIComponent(id)}`,
      { signal },
    )
    return data
  },

  async submitProperty(payload: PropertySubmissionPayload): Promise<PropertyListing> {
    const { data } = await apiClient.post<PropertyListing>(
      '/api/assistance/real-estate',
      payload,
    )
    return data
  },

  // Education
  async listEducationOpportunities(
    params?: Record<string, string | undefined>,
    signal?: AbortSignal,
  ): Promise<EducationOpportunity[]> {
    const { data } = await apiClient.get<EducationOpportunity[]>('/api/assistance/education', {
      params,
      signal,
    })
    return data
  },

  // Healthcare
  async listHealthcareFacilities(
    params?: Record<string, string | boolean | undefined>,
    signal?: AbortSignal,
  ): Promise<HealthcareFacility[]> {
    const { data } = await apiClient.get<HealthcareFacility[]>('/api/assistance/healthcare', {
      params,
      signal,
    })
    return data
  },

  // Small Business
  async listBusinessPrograms(
    params?: Record<string, string | boolean | undefined>,
    signal?: AbortSignal,
  ): Promise<BusinessSupportProgram[]> {
    const { data } = await apiClient.get<BusinessSupportProgram[]>('/api/assistance/business', {
      params,
      signal,
    })
    return data
  },

  // Employment
  async listJobs(
    params?: Record<string, string | undefined>,
    signal?: AbortSignal,
  ): Promise<JobListing[]> {
    const { data } = await apiClient.get<JobListing[]>('/api/assistance/jobs', {
      params,
      signal,
    })
    return data
  },

  async publishJobVacancy(payload: EmployerJobPayload): Promise<JobListing> {
    const { data } = await apiClient.post<JobListing>('/api/assistance/jobs', payload)
    return data
  },
}
