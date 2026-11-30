import { useCallback, useEffect, useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { assistanceService } from '@/services/assistance/assistanceService'
import type {
  AssistanceDomainSlug,
  AssistanceRequestPayload,
  EmployerJobPayload,
  PropertySubmissionPayload,
  UserLocation,
} from '@/types/assistance'

const LOCATION_KEY = 'goldenlife_user_location'
const SAVED_OPP_KEY = 'goldenlife_saved_opportunities'

export interface SavedOpportunityItem {
  id: string
  domain: AssistanceDomainSlug
  title: string
  subtitle?: string
  href: string
  savedAt: string
}

export const assistanceKeys = {
  all: ['assistance'] as const,
  highlights: (city?: string) => [...assistanceKeys.all, 'highlights', city ?? 'all'] as const,
  search: (q: string, city?: string) =>
    [...assistanceKeys.all, 'search', q, city ?? 'all'] as const,
  insurance: (params?: Record<string, string | undefined>) =>
    [...assistanceKeys.all, 'insurance', params] as const,
  properties: (params?: Record<string, string | number | boolean | undefined>) =>
    [...assistanceKeys.all, 'properties', params] as const,
  property: (id: string) => [...assistanceKeys.all, 'property', id] as const,
  education: (params?: Record<string, string | undefined>) =>
    [...assistanceKeys.all, 'education', params] as const,
  healthcare: (params?: Record<string, string | boolean | undefined>) =>
    [...assistanceKeys.all, 'healthcare', params] as const,
  business: (params?: Record<string, string | boolean | undefined>) =>
    [...assistanceKeys.all, 'business', params] as const,
  jobs: (params?: Record<string, string | undefined>) =>
    [...assistanceKeys.all, 'jobs', params] as const,
}

export function useAssistanceHighlights(city?: string) {
  return useQuery({
    queryKey: assistanceKeys.highlights(city),
    queryFn: ({ signal }) => assistanceService.getHighlights(city, signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useUniversalAssistanceSearch(query: string, city?: string) {
  return useQuery({
    queryKey: assistanceKeys.search(query, city),
    queryFn: ({ signal }) => assistanceService.universalSearch(query, city, signal),
    enabled: query.trim().length >= 2,
    staleTime: 30 * 1000,
    retry: false,
  })
}

export function useInsurancePlans(params?: { category?: string; q?: string }) {
  return useQuery({
    queryKey: assistanceKeys.insurance(params),
    queryFn: ({ signal }) => assistanceService.listInsurancePlans(params, signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useProperties(
  params?: Record<string, string | number | boolean | undefined>,
) {
  return useQuery({
    queryKey: assistanceKeys.properties(params),
    queryFn: ({ signal }) => assistanceService.listProperties(params, signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function usePropertyDetail(id: string | undefined) {
  return useQuery({
    queryKey: assistanceKeys.property(id ?? ''),
    queryFn: ({ signal }) => assistanceService.getPropertyDetail(id!, signal),
    enabled: Boolean(id),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useSubmitProperty() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (payload: PropertySubmissionPayload) =>
      assistanceService.submitProperty(payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: assistanceKeys.all })
    },
  })
}

export function useEducationOpportunities(params?: Record<string, string | undefined>) {
  return useQuery({
    queryKey: assistanceKeys.education(params),
    queryFn: ({ signal }) => assistanceService.listEducationOpportunities(params, signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useHealthcareFacilities(
  params?: Record<string, string | boolean | undefined>,
) {
  return useQuery({
    queryKey: assistanceKeys.healthcare(params),
    queryFn: ({ signal }) => assistanceService.listHealthcareFacilities(params, signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useBusinessPrograms(
  params?: Record<string, string | boolean | undefined>,
) {
  return useQuery({
    queryKey: assistanceKeys.business(params),
    queryFn: ({ signal }) => assistanceService.listBusinessPrograms(params, signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function useJobs(params?: Record<string, string | undefined>) {
  return useQuery({
    queryKey: assistanceKeys.jobs(params),
    queryFn: ({ signal }) => assistanceService.listJobs(params, signal),
    staleTime: 60 * 1000,
    retry: false,
  })
}

export function usePublishJob() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (payload: EmployerJobPayload) =>
      assistanceService.publishJobVacancy(payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: assistanceKeys.all })
    },
  })
}

export function useSubmitAssistanceRequest() {
  return useMutation({
    mutationFn: (payload: AssistanceRequestPayload) =>
      assistanceService.submitAssistanceRequest(payload),
  })
}

export function useUserLocation() {
  const [location, setLocationState] = useState<UserLocation | null>(() => {
    try {
      const raw = window.localStorage.getItem(LOCATION_KEY)
      return raw ? (JSON.parse(raw) as UserLocation) : null
    } catch {
      return null
    }
  })

  const setLocation = useCallback((next: UserLocation | null) => {
    setLocationState(next)
    try {
      if (next) window.localStorage.setItem(LOCATION_KEY, JSON.stringify(next))
      else window.localStorage.removeItem(LOCATION_KEY)
    } catch {
      // Ignore storage errors
    }
  }, [])

  return { location, setLocation }
}

export function useSavedOpportunities() {
  const [saved, setSaved] = useState<SavedOpportunityItem[]>(() => {
    try {
      const raw = window.localStorage.getItem(SAVED_OPP_KEY)
      return raw ? (JSON.parse(raw) as SavedOpportunityItem[]) : []
    } catch {
      return []
    }
  })

  useEffect(() => {
    try {
      window.localStorage.setItem(SAVED_OPP_KEY, JSON.stringify(saved))
    } catch {
      // Ignore storage errors
    }
  }, [saved])

  const isSaved = useCallback(
    (id: string) => saved.some((item) => item.id === id),
    [saved],
  )

  const toggleSave = useCallback((item: Omit<SavedOpportunityItem, 'savedAt'>) => {
    setSaved((prev) => {
      const exists = prev.some((x) => x.id === item.id)
      if (exists) return prev.filter((x) => x.id !== item.id)
      return [{ ...item, savedAt: new Date().toISOString() }, ...prev]
    })
  }, [])

  return { saved, isSaved, toggleSave }
}
