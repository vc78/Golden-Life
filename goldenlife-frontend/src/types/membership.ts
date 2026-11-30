export type MembershipLifecycleStatus =
  | 'NOT_SUBSCRIBED'
  | 'PAYMENT_PENDING'
  | 'ACTIVE'
  | 'EXPIRED'
  | 'SUSPENDED'
  | 'CANCELLED'

export interface MembershipKitProductItem {
  productId: string
  productName: string
  categoryName: string
  imageUrl?: string
  quantity: number
  unitPrice: number
  lineTotal: number
}

export interface MembershipPlan {
  id: string
  code: string
  name: string
  description: string
  price: number
  currency: string
  validityDays: number
  kitRequired: boolean
  maxKitItems?: number
  kitBudgetLimit?: number
  benefits: string[]
  terms: string[]
  kitItems?: MembershipKitProductItem[]
  totalKitValue?: number
  active: boolean
}

export interface MembershipStatus {
  id: string
  membershipId?: string
  customerId?: string
  customerName?: string
  planId: string
  planName: string
  status: MembershipLifecycleStatus
  activatedAt?: string
  expiresAt?: string
  benefits: string[]
  renewalAvailable?: boolean
}

export interface MembershipOverview {
  customerName?: string
  customerId?: string
  membershipId?: string
  planName?: string
  status: MembershipLifecycleStatus
  activatedAt?: string
  expiresAt?: string
  availableBenefitsCount: number
  usedBenefitsCount?: number
  pendingServiceRequestsCount: number
  completedServiceRequestsCount: number
  totalReferralsCount: number
  approvedRewardsAmount?: number
  rewardsCurrency?: string
}

export interface BenefitCategory {
  id: string
  slug: string
  name: string
  shortDescription: string
  iconKey?: string
  displayOrder: number
  active: boolean
  configured: boolean
}

export interface BenefitDocument {
  id: string
  title: string
  category: string
  description?: string
  fileType: string
  uploadDate: string
  version: string
  previewAvailable: boolean
  downloadAvailable: boolean
  accessRequired: string
}

export interface BenefitDetail {
  id: string
  slug: string
  name: string
  description: string
  terms: string[]
  eligibilityRequirements: string[]
  configured: boolean
  hasAccess: boolean
  accessStatusReason?: string
  serviceRequestEnabled: boolean
  documents: BenefitDocument[]
}

export interface DocumentAccessResponse {
  signedUrl: string
  expiresAt: string
  fileType: string
}

export interface KitSelectionItem {
  productId: string
  variantId: string
  quantity: number
}

export interface KitValidationResponse {
  valid: boolean
  message: string
  totalAmount: number
  currency: string
  errors?: string[]
}

export interface MembershipCheckoutResponse {
  membershipId: string
  orderId: string
  status: string
}

export interface ServiceCategoryInfo {
  slug: string
  name: string
  description: string
  requiresActiveMembership: boolean
  eligibilityNotes?: string
  active: boolean
}

export type ServiceRequestStatus =
  | 'SUBMITTED'
  | 'ELIGIBILITY_CHECK'
  | 'ELIGIBLE'
  | 'INELIGIBLE'
  | 'COORDINATOR_ASSIGNED'
  | 'PARTNER_ASSIGNED'
  | 'PARTNER_ACCEPTED'
  | 'IN_PROGRESS'
  | 'DOCUMENTATION'
  | 'DOCUMENT_REQUIRED'
  | 'FULFILLED'
  | 'AWAITING_CUSTOMER_CONFIRMATION'
  | 'CUSTOMER_CONFIRMATION'
  | 'COMPLETED'
  | 'CLOSED'

export interface ServiceDocument {
  id: string
  fileName: string
  uploadedBy: 'CUSTOMER' | 'PARTNER'
  uploadedAt: string
}

export interface ServiceRequestItem {
  id: string
  serviceSlug: string
  serviceName: string
  status: ServiceRequestStatus
  statusExplanation?: string
  subject: string
  details: string
  assignedCoordinatorName?: string
  assignedPartnerName?: string
  createdAt: string
  updatedAt: string
  documents: ServiceDocument[]
  customerConfirmed?: boolean
  feedbackRating?: number
  feedbackComment?: string
}

export interface CreateServiceRequestPayload {
  serviceSlug: string
  subject: string
  details: string
}

export interface ServiceFeedbackPayload {
  rating: number
  comment: string
}

export type ReferralLifecycleStatus =
  | 'ATTRIBUTED'
  | 'REGISTERED'
  | 'MEMBERSHIP_ACTIVATED'
  | 'PURCHASE_COMPLETED'
  | 'VERIFICATION_PENDING'
  | 'ELIGIBILITY_PENDING'
  | 'COMPLIANCE_REVIEW'
  | 'APPROVED'
  | 'HELD'
  | 'REJECTED'
  | 'FINANCE_PENDING'
  | 'PAID'

export interface ReferralSummary {
  referralCode: string
  referralLink: string
  instructions: string[]
  terms: string[]
  totalReferrals: number
  linkVisits?: number
  registrationsCompleted: number
  membershipActivations: number
  qualifiedPurchases: number
  pendingVerification: number
  approvedRewardsCount: number
  paidRewardsCount: number
  heldOrRejectedCount: number
}

export interface ReferralRecord {
  id: string
  referralReference: string
  referredDisplayName: string
  registrationDate?: string
  registrationStatus: string
  membershipStatus: string
  eligiblePurchaseStatus: string
  rewardStatus: ReferralLifecycleStatus
  lastStatusUpdate: string
}

export interface RewardTransaction {
  id: string
  reference: string
  referralReference?: string
  amount: number
  currency: string
  status: ReferralLifecycleStatus
  createdAt: string
  updatedAt: string
  notes?: string
}
