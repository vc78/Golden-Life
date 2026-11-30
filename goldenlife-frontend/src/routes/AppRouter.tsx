import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import { CustomerLayout } from '@/layouts/CustomerLayout'
import { AdminLayout } from '@/layouts/AdminLayout'
import { MembershipLayout } from '@/layouts/MembershipLayout'
import { LoadingGridSkeleton } from '@/components/common/StateFeedback'

const HomePage = lazy(() =>
  import('@/pages/customer/HomePage').then((m) => ({ default: m.HomePage })),
)
const ShopPage = lazy(() =>
  import('@/pages/customer/ShopPage').then((m) => ({ default: m.ShopPage })),
)
const CategoriesPage = lazy(() =>
  import('@/pages/customer/CategoriesPage').then((m) => ({ default: m.CategoriesPage })),
)
const CategoryDetailPage = lazy(() =>
  import('@/pages/customer/CategoryDetailPage').then((m) => ({
    default: m.CategoryDetailPage,
  })),
)
const ProductDetailPage = lazy(() =>
  import('@/pages/customer/ProductDetailPage').then((m) => ({ default: m.ProductDetailPage })),
)
const CartPage = lazy(() =>
  import('@/pages/customer/CartPage').then((m) => ({ default: m.CartPage })),
)
const CheckoutPage = lazy(() =>
  import('@/pages/customer/CheckoutPage').then((m) => ({ default: m.CheckoutPage })),
)
const OrdersPage = lazy(() =>
  import('@/pages/customer/OrdersPage').then((m) => ({ default: m.OrdersPage })),
)
const MembershipPage = lazy(() =>
  import('@/pages/customer/MembershipPage').then((m) => ({ default: m.MembershipPage })),
)
const MembershipOverviewPage = lazy(() =>
  import('@/pages/membership/MembershipOverviewPage').then((m) => ({
    default: m.MembershipOverviewPage,
  })),
)
const BenefitsCataloguePage = lazy(() =>
  import('@/pages/membership/BenefitsCataloguePage').then((m) => ({
    default: m.BenefitsCataloguePage,
  })),
)
const BenefitDetailPage = lazy(() =>
  import('@/pages/membership/BenefitDetailPage').then((m) => ({
    default: m.BenefitDetailPage,
  })),
)
const MyDocumentsPage = lazy(() =>
  import('@/pages/membership/MyDocumentsPage').then((m) => ({
    default: m.MyDocumentsPage,
  })),
)
const MyServiceRequestsPage = lazy(() =>
  import('@/pages/membership/MyServiceRequestsPage').then((m) => ({
    default: m.MyServiceRequestsPage,
  })),
)
const ReferEarnPage = lazy(() =>
  import('@/pages/membership/ReferEarnPage').then((m) => ({
    default: m.ReferEarnPage,
  })),
)
const ReferralDashboardPage = lazy(() =>
  import('@/pages/membership/ReferralDashboardPage').then((m) => ({
    default: m.ReferralDashboardPage,
  })),
)
const ReferralHistoryPage = lazy(() =>
  import('@/pages/membership/ReferralHistoryPage').then((m) => ({
    default: m.ReferralHistoryPage,
  })),
)
const RewardsTransactionsPage = lazy(() =>
  import('@/pages/membership/RewardsTransactionsPage').then((m) => ({
    default: m.RewardsTransactionsPage,
  })),
)
const AssistanceHubPage = lazy(() =>
  import('@/pages/assistance/AssistanceHubPage').then((m) => ({
    default: m.AssistanceHubPage,
  })),
)
const RealEstateExplorerPage = lazy(() =>
  import('@/pages/assistance/RealEstateExplorerPage').then((m) => ({
    default: m.RealEstateExplorerPage,
  })),
)
const PropertyDetailPage = lazy(() =>
  import('@/pages/assistance/PropertyDetailPage').then((m) => ({
    default: m.PropertyDetailPage,
  })),
)
const InsuranceExplorerPage = lazy(() =>
  import('@/pages/assistance/InsuranceExplorerPage').then((m) => ({
    default: m.InsuranceExplorerPage,
  })),
)
const EducationExplorerPage = lazy(() =>
  import('@/pages/assistance/EducationExplorerPage').then((m) => ({
    default: m.EducationExplorerPage,
  })),
)
const HealthcareExplorerPage = lazy(() =>
  import('@/pages/assistance/HealthcareExplorerPage').then((m) => ({
    default: m.HealthcareExplorerPage,
  })),
)
const BusinessSupportExplorerPage = lazy(() =>
  import('@/pages/assistance/BusinessSupportExplorerPage').then((m) => ({
    default: m.BusinessSupportExplorerPage,
  })),
)
const EmploymentExplorerPage = lazy(() =>
  import('@/pages/assistance/EmploymentExplorerPage').then((m) => ({
    default: m.EmploymentExplorerPage,
  })),
)
const MyAssistancePage = lazy(() =>
  import('@/pages/assistance/MyAssistancePage').then((m) => ({
    default: m.MyAssistancePage,
  })),
)
const AdminAssistancePage = lazy(() =>
  import('@/pages/admin/AdminAssistancePage').then((m) => ({
    default: m.AdminAssistancePage,
  })),
)
const ServicesPage = lazy(() =>
  import('@/pages/customer/ServicesPage').then((m) => ({ default: m.ServicesPage })),
)
const ServiceDetailPage = lazy(() =>
  import('@/pages/customer/ServiceDetailPage').then((m) => ({ default: m.ServiceDetailPage })),
)
const SupportPage = lazy(() =>
  import('@/pages/customer/SupportPage').then((m) => ({ default: m.SupportPage })),
)
const AboutPage = lazy(() =>
  import('@/pages/customer/AboutPage').then((m) => ({ default: m.AboutPage })),
)
const LoginPage = lazy(() =>
  import('@/pages/customer/LoginPage').then((m) => ({ default: m.LoginPage })),
)
const ForgotPasswordPage = lazy(() =>
  import('@/pages/customer/ForgotPasswordPage').then((m) => ({ default: m.ForgotPasswordPage })),
)
const VerifyAccountPage = lazy(() =>
  import('@/pages/customer/VerifyAccountPage').then((m) => ({ default: m.VerifyAccountPage })),
)
const RegisterPage = lazy(() =>
  import('@/pages/customer/RegisterPage').then((m) => ({ default: m.RegisterPage })),
)
const AccountPage = lazy(() =>
  import('@/pages/customer/AccountPage').then((m) => ({ default: m.AccountPage })),
)
const WishlistPage = lazy(() =>
  import('@/pages/customer/WishlistPage').then((m) => ({ default: m.WishlistPage })),
)
const NotFoundPage = lazy(() =>
  import('@/pages/NotFoundPage').then((m) => ({ default: m.NotFoundPage })),
)

const AdminLoginPage = lazy(() =>
  import('@/pages/admin/AdminLoginPage').then((m) => ({ default: m.AdminLoginPage })),
)
const AdminDashboardPage = lazy(() =>
  import('@/pages/admin/AdminDashboardPage').then((m) => ({ default: m.AdminDashboardPage })),
)
const AdminProductsPage = lazy(() =>
  import('@/pages/admin/AdminProductsPage').then((m) => ({ default: m.AdminProductsPage })),
)
const AdminCategoriesPage = lazy(() =>
  import('@/pages/admin/AdminCategoriesPage').then((m) => ({ default: m.AdminCategoriesPage })),
)
const AdminInventoryPage = lazy(() =>
  import('@/pages/admin/AdminInventoryPage').then((m) => ({ default: m.AdminInventoryPage })),
)
const AdminOrdersPage = lazy(() =>
  import('@/pages/admin/AdminOrdersPage').then((m) => ({ default: m.AdminOrdersPage })),
)
const AdminCustomersPage = lazy(() =>
  import('@/pages/admin/AdminCustomersPage').then((m) => ({ default: m.AdminCustomersPage })),
)
const AdminMembershipsPage = lazy(() =>
  import('@/pages/admin/AdminMembershipsPage').then((m) => ({ default: m.AdminMembershipsPage })),
)
const AdminReportsPage = lazy(() =>
  import('@/pages/admin/AdminReportsPage').then((m) => ({ default: m.AdminReportsPage })),
)
const AdminCouponsPage = lazy(() =>
  import('@/pages/admin/AdminCouponsPage').then((m) => ({ default: m.AdminCouponsPage })),
)
const AdminReviewsPage = lazy(() =>
  import('@/pages/admin/AdminReviewsPage').then((m) => ({ default: m.AdminReviewsPage })),
)
const AdminSettingsPage = lazy(() =>
  import('@/pages/admin/AdminSettingsPage').then((m) => ({ default: m.AdminSettingsPage })),
)

function RouteFallback() {
  return (
    <div className="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8">
      <LoadingGridSkeleton count={4} />
    </div>
  )
}

export function AppRouter() {
  return (
    <Suspense fallback={<RouteFallback />}>
      <Routes>
        {/* Public Customer Storefront */}
        <Route element={<CustomerLayout />}>
          <Route path="/" element={<HomePage />} />
          <Route path="/shop" element={<ShopPage />} />
          <Route path="/shop/:domainSlug" element={<ShopPage />} />
          <Route path="/shop/:domainSlug/:categorySlug" element={<ShopPage />} />
          <Route path="/products" element={<ShopPage />} />
          <Route path="/products/:id" element={<ProductDetailPage />} />
          <Route path="/categories" element={<CategoriesPage />} />
          <Route path="/categories/:categorySlug" element={<CategoryDetailPage />} />
          <Route path="/cart" element={<CartPage />} />
          <Route path="/wishlist" element={<WishlistPage />} />
          <Route path="/checkout" element={<CheckoutPage />} />
          <Route path="/orders" element={<OrdersPage />} />
          <Route path="/services" element={<ServicesPage />} />
          <Route path="/services/:serviceSlug" element={<ServiceDetailPage />} />
          <Route path="/assistance" element={<AssistanceHubPage />} />
          <Route path="/assistance/real-estate" element={<RealEstateExplorerPage />} />
          <Route path="/assistance/real-estate/:id" element={<PropertyDetailPage />} />
          <Route path="/assistance/insurance" element={<InsuranceExplorerPage />} />
          <Route path="/assistance/education" element={<EducationExplorerPage />} />
          <Route path="/assistance/healthcare" element={<HealthcareExplorerPage />} />
          <Route path="/assistance/business" element={<BusinessSupportExplorerPage />} />
          <Route path="/assistance/employment" element={<EmploymentExplorerPage />} />
          <Route path="/assistance/my-requests" element={<MyAssistancePage />} />
          <Route path="/support" element={<SupportPage />} />
          <Route path="/about" element={<AboutPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/forgot-password" element={<ForgotPasswordPage />} />
          <Route path="/verify-account" element={<VerifyAccountPage />} />
          <Route path="/register" element={<RegisterPage />} />
          <Route path="/account" element={<AccountPage />} />
          <Route path="*" element={<NotFoundPage />} />
        </Route>

        {/* Golden Life Membership & Referral Portal */}
        <Route path="/membership" element={<MembershipLayout />}>
          <Route index element={<MembershipOverviewPage />} />
          <Route path="status" element={<MembershipPage />} />
          <Route path="benefits" element={<BenefitsCataloguePage />} />
          <Route path="benefits/:benefitSlug" element={<BenefitDetailPage />} />
          <Route path="requests" element={<MyServiceRequestsPage />} />
          <Route path="documents" element={<MyDocumentsPage />} />
          <Route path="refer-earn" element={<ReferEarnPage />} />
          <Route path="referrals" element={<ReferralDashboardPage />} />
          <Route path="referral-history" element={<ReferralHistoryPage />} />
          <Route path="rewards" element={<RewardsTransactionsPage />} />
          <Route path="profile" element={<AccountPage />} />
          <Route path="support" element={<SupportPage />} />
        </Route>

        {/* Separate Administration Application */}
        <Route path="/admin/login" element={<AdminLoginPage />} />
        <Route path="/admin" element={<AdminLayout />}>
          <Route index element={<Navigate to="/admin/dashboard" replace />} />
          <Route path="dashboard" element={<AdminDashboardPage />} />
          <Route path="products" element={<AdminProductsPage />} />
          <Route path="categories" element={<AdminCategoriesPage />} />
          <Route path="inventory" element={<AdminInventoryPage />} />
          <Route path="orders" element={<AdminOrdersPage />} />
          <Route path="customers" element={<AdminCustomersPage />} />
          <Route path="memberships" element={<AdminMembershipsPage />} />
          <Route path="assistance" element={<AdminAssistancePage />} />
          <Route path="reports" element={<AdminReportsPage />} />
          <Route path="coupons" element={<AdminCouponsPage />} />
          <Route path="reviews" element={<AdminReviewsPage />} />
          <Route path="settings" element={<AdminSettingsPage />} />
        </Route>
      </Routes>
    </Suspense>
  )
}
