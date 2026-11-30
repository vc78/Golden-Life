export type DataSourceStatus =
  | 'LIVE_DATA'
  | 'RECENTLY_UPDATED'
  | 'PENDING_VERIFICATION'
  | 'SAMPLE_DATA'

export type AssistanceDomainSlug =
  | 'insurance'
  | 'real-estate'
  | 'education'
  | 'healthcare'
  | 'business'
  | 'employment'

export interface UserLocation {
  city: string
  area?: string
  postalCode?: string
  latitude?: number
  longitude?: number
  source: 'MANUAL' | 'GEOLOCATION'
}

export interface AssistanceHubHighlights {
  featuredProperties: PropertyListing[]
  latestJobs: JobListing[]
  availableScholarships: EducationOpportunity[]
  nearbyHealthcare: HealthcareFacility[]
  popularInsurance: InsurancePlan[]
  businessFunding: BusinessSupportProgram[]
}

export interface UniversalSearchResult {
  domain: AssistanceDomainSlug
  id: string
  title: string
  subtitle: string
  location?: string
  status: DataSourceStatus
  href: string
}

// 1. Insurance Assistance
export type InsuranceCategory =
  | 'HEALTH'
  | 'LIFE'
  | 'VEHICLE'
  | 'HOME'
  | 'BUSINESS'
  | 'TRAVEL'

export interface InsurancePlan {
  id: string
  providerName: string
  providerVerified: boolean
  planName: string
  category: InsuranceCategory
  estimatedPremium: number
  premiumFrequency: string
  currency: string
  coverageSummary: string
  policyBenefits: string[]
  eligibilityCriteria: string[]
  claimAssistanceAvailable: boolean
  isEstimate: boolean
  sourceStatus: DataSourceStatus
  lastUpdated: string
}

// 2. Real Estate Assistance
export type PropertyListingType = 'SALE' | 'RENT'
export type PropertySector = 'RESIDENTIAL' | 'COMMERCIAL' | 'AGRICULTURAL'

export interface PropertyListing {
  id: string
  title: string
  propertyType: string
  listingType: PropertyListingType
  sector: PropertySector
  location: string
  city: string
  areaName?: string
  latitude?: number
  longitude?: number
  areaValue: number
  areaUnit: 'SQ_FT' | 'SQ_YD' | 'ACRES'
  price?: number
  rentalAmount?: number
  currency: string
  bedrooms?: number
  bathrooms?: number
  available: boolean
  verified: boolean
  imageUrls: string[]
  description: string
  amenities: string[]
  contactName: string
  contactPhone?: string
  whatsappNumber?: string
  sourceStatus: DataSourceStatus
  lastUpdated: string
}

export interface PropertySubmissionPayload {
  title: string
  propertyType: string
  listingType: PropertyListingType
  sector: PropertySector
  city: string
  location: string
  areaValue: number
  areaUnit: 'SQ_FT' | 'SQ_YD' | 'ACRES'
  price?: number
  rentalAmount?: number
  bedrooms?: number
  bathrooms?: number
  description: string
  contactName: string
  contactPhone: string
}

// 3. Education Assistance
export interface EducationOpportunity {
  id: string
  title: string
  category: string
  providerName: string
  educationLevel: string
  course?: string
  location?: string
  scholarshipType?: string
  amountDisplay?: string
  eligibilityRequirements: string[]
  requiredDocuments: string[]
  applicationDeadline?: string
  officialPortalUrl?: string
  sourceStatus: DataSourceStatus
  lastUpdated: string
}

// 4. Healthcare Assistance
export interface HealthcareFacility {
  id: string
  name: string
  category: string
  specialization?: string
  city: string
  address: string
  latitude?: number
  longitude?: number
  operatingHours?: string
  isEmergency: boolean
  appointmentIntegrated: boolean
  contactPhone?: string
  services: string[]
  sourceStatus: DataSourceStatus
  lastUpdated: string
}

// 5. Small Business Support
export interface BusinessSupportProgram {
  id: string
  title: string
  category: string
  organizationName: string
  isGovernmentBacked: boolean
  interestRateDisplay?: string
  fundingRangeDisplay?: string
  eligibilityRequirements: string[]
  applicationDeadline?: string
  officialPortalUrl?: string
  sourceStatus: DataSourceStatus
  lastUpdated: string
}

// 6. Employment Assistance
export interface JobListing {
  id: string
  title: string
  companyName: string
  companyLogoUrl?: string
  location: string
  salaryRange?: string
  experienceRequired: string
  employmentType: string
  workMode: 'REMOTE' | 'ON_SITE' | 'HYBRID'
  industry: string
  skillsRequired: string[]
  applicationDeadline?: string
  postedDate: string
  applicationStatus?: string
  sourceStatus: DataSourceStatus
}

export interface EmployerJobPayload {
  title: string
  companyName: string
  location: string
  salaryRange?: string
  experienceRequired: string
  employmentType: string
  workMode: 'REMOTE' | 'ON_SITE' | 'HYBRID'
  industry: string
  skillsRequired: string
  applicationDeadline?: string
}

export interface AssistanceRequestPayload {
  domain: AssistanceDomainSlug
  referenceId?: string
  subject: string
  details: string
  contactPhone: string
  city?: string
}
