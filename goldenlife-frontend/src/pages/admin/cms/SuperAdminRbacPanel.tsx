import { useState } from 'react'
import {
  Activity,
  KeyRound,
  LogOut,
  Plus,
  Save,
  ShieldAlert,
  ShieldCheck,
  UserCheck,
  UserX,
} from 'lucide-react'
import { Button } from '@/components/ui/button'
import {
  useAdminAccounts,
  useAdminActivityLogs,
  useCreateAdminAccount,
  useResetAdminPassword,
  useRevokeAdminSessions,
  useUpdateAdminPermissions,
  useUpdateAdminStatus,
} from '@/hooks/useAdminEnterprise'
import type {
  AdminModuleCode,
  AdminProfile,
  ModulePermission,
} from '@/services/admin/adminEnterpriseService'

const MODULES: { code: AdminModuleCode; label: string }[] = [
  { code: 'DASHBOARD', label: 'Dashboard' },
  { code: 'PRODUCTS', label: 'Products' },
  { code: 'CATEGORIES', label: 'Categories' },
  { code: 'INVENTORY', label: 'Inventory' },
  { code: 'ORDERS', label: 'Orders' },
  { code: 'CUSTOMERS', label: 'Customers' },
  { code: 'MEMBERSHIPS', label: 'Memberships' },
  { code: 'ASSISTANCE', label: 'Assistant Hub' },
  { code: 'REPORTS', label: 'Reports & Analytics' },
  { code: 'COUPONS', label: 'Coupons & Promotions' },
  { code: 'REVIEWS', label: 'Reviews' },
  { code: 'SETTINGS', label: 'Settings (Super Admin)' },
]

const PERM_COLS: { key: keyof Omit<ModulePermission, 'moduleCode'>; label: string }[] = [
  { key: 'view', label: 'View' },
  { key: 'create', label: 'Create' },
  { key: 'edit', label: 'Edit' },
  { key: 'delete', label: 'Delete' },
  { key: 'export', label: 'Export' },
  { key: 'approve', label: 'Approve' },
  { key: 'manage', label: 'Manage' },
]

function emptyMatrix(): ModulePermission[] {
  return MODULES.map((m) => ({
    moduleCode: m.code,
    view: m.code === 'DASHBOARD',
    create: false,
    edit: false,
    delete: false,
    export: false,
    approve: false,
    manage: false,
  }))
}

export function SuperAdminRbacPanel() {
  const { data: admins, isLoading } = useAdminAccounts(true)
  const createAdmin = useCreateAdminAccount()
  const updatePerms = useUpdateAdminPermissions()
  const updateStatus = useUpdateAdminStatus()
  const revokeSessions = useRevokeAdminSessions()
  const resetPassword = useResetAdminPassword()

  const [selectedAdminId, setSelectedAdminId] = useState<number | null>(null)
  const [matrixDraft, setMatrixDraft] = useState<ModulePermission[] | null>(null)
  const [feedback, setFeedback] = useState<string | null>(null)
  const [errorMsg, setErrorMsg] = useState<string | null>(null)

  // Create Admin Form
  const [showCreate, setShowCreate] = useState(false)
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [mobileNumber, setMobileNumber] = useState('')
  const [password, setPassword] = useState('')

  // Reset Password Modal
  const [resetTarget, setResetTarget] = useState<AdminProfile | null>(null)
  const [newPassword, setNewPassword] = useState('')

  // Activity logs filter
  const [logModuleFilter, setLogModuleFilter] = useState('')
  const { data: logs } = useAdminActivityLogs(
    { moduleCode: logModuleFilter || undefined },
    true,
  )

  const activeAdmin =
    (admins ?? []).find((a) => a.userId === selectedAdminId) ??
    (admins ?? []).find((a) => !a.superAdmin) ??
    admins?.[0]

  const currentMatrix: ModulePermission[] =
    matrixDraft && selectedAdminId === activeAdmin?.userId
      ? matrixDraft
      : activeAdmin?.permissions ?? emptyMatrix()

  const selectAdmin = (adm: AdminProfile) => {
    setSelectedAdminId(adm.userId)
    setMatrixDraft(adm.permissions.map((p) => ({ ...p })))
    setFeedback(null)
    setErrorMsg(null)
  }

  const togglePerm = (moduleCode: string, key: keyof Omit<ModulePermission, 'moduleCode'>) => {
    if (activeAdmin?.superAdmin || moduleCode === 'SETTINGS') return
    const base = currentMatrix.map((p) => ({ ...p }))
    const row = base.find((p) => p.moduleCode === moduleCode)
    if (row) {
      row[key] = !row[key]
      if (key !== 'view' && row[key]) row.view = true
      setSelectedAdminId(activeAdmin?.userId ?? null)
      setMatrixDraft(base)
    }
  }

  const handleSaveMatrix = async () => {
    if (!activeAdmin || activeAdmin.superAdmin) return
    setFeedback(null)
    setErrorMsg(null)
    try {
      await updatePerms.mutateAsync({
        userId: activeAdmin.userId,
        permissions: currentMatrix,
      })
      setFeedback(`Updated RBAC permissions for ${activeAdmin.fullName} (${activeAdmin.email}).`)
    } catch (err: unknown) {
      setErrorMsg(
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ??
          'Failed to update permissions.',
      )
    }
  }

  const handleCreateAdmin = async (e: React.FormEvent) => {
    e.preventDefault()
    setFeedback(null)
    setErrorMsg(null)
    try {
      const created = await createAdmin.mutateAsync({
        fullName,
        email,
        mobileNumber: mobileNumber || undefined,
        password,
        permissions: emptyMatrix(),
      })
      setFeedback(`Created admin account: ${created.email}`)
      setFullName('')
      setEmail('')
      setMobileNumber('')
      setPassword('')
      setShowCreate(false)
      selectAdmin(created)
    } catch (err: unknown) {
      setErrorMsg(
        (err as { response?: { data?: { message?: string } } })?.response?.data?.message ??
          'Failed to create admin.',
      )
    }
  }

  const handleResetPwd = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!resetTarget) return
    await resetPassword.mutateAsync({ userId: resetTarget.userId, newPassword })
    setFeedback(`Password reset and active sessions revoked for ${resetTarget.email}.`)
    setResetTarget(null)
    setNewPassword('')
  }

  return (
    <div className="space-y-6">
      {feedback && (
        <div className="rounded-xl border border-primary/30 bg-primary/10 px-4 py-3 text-sm font-medium text-primary">
          {feedback}
        </div>
      )}
      {errorMsg && (
        <div className="rounded-xl border border-destructive/30 bg-destructive/10 px-4 py-3 text-sm font-medium text-destructive">
          {errorMsg}
        </div>
      )}

      {/* Admin Accounts & Dynamic RBAC Matrix */}
      <div className="grid gap-6 xl:grid-cols-12">
        <div className="space-y-4 rounded-2xl border border-border bg-card p-5 xl:col-span-4">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="font-display text-lg font-bold">Admin Accounts</h2>
              <p className="text-xs text-muted-foreground">
                Super Admin + Subordinate Admins
              </p>
            </div>
            <Button size="sm" onClick={() => setShowCreate((p) => !p)}>
              <Plus className="mr-1 h-3.5 w-3.5" />
              New Admin
            </Button>
          </div>

          {showCreate && (
            <form
              onSubmit={handleCreateAdmin}
              className="space-y-3 rounded-xl border border-border bg-surface p-4"
            >
              <p className="text-xs font-bold text-foreground">Create Subordinate Admin</p>
              <input
                required
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
                placeholder="Full Name (e.g. Admin 3)"
                className="h-9 w-full rounded-md border border-border bg-background px-3 text-xs"
              />
              <input
                required
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="Email (e.g. admin3@goldenlife.in)"
                className="h-9 w-full rounded-md border border-border bg-background px-3 text-xs"
              />
              <input
                value={mobileNumber}
                onChange={(e) => setMobileNumber(e.target.value)}
                placeholder="Mobile Number (optional)"
                className="h-9 w-full rounded-md border border-border bg-background px-3 text-xs"
              />
              <input
                required
                type="password"
                minLength={6}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Initial Password (min 6 chars)"
                className="h-9 w-full rounded-md border border-border bg-background px-3 text-xs"
              />
              <div className="flex gap-2">
                <Button type="submit" size="sm" className="flex-1" disabled={createAdmin.isPending}>
                  Create Account
                </Button>
                <Button
                  type="button"
                  size="sm"
                  variant="outline"
                  onClick={() => setShowCreate(false)}
                >
                  Cancel
                </Button>
              </div>
            </form>
          )}

          {isLoading ? (
            <p className="text-xs text-muted-foreground">Loading admin accounts…</p>
          ) : (
            <div className="space-y-2.5">
              {(admins ?? []).map((adm) => {
                const isSelected = activeAdmin?.userId === adm.userId
                return (
                  <div
                    key={adm.userId}
                    onClick={() => selectAdmin(adm)}
                    className={`cursor-pointer rounded-xl border p-3.5 transition-all ${
                      isSelected
                        ? 'border-primary bg-primary/5 shadow-xs'
                        : 'border-border bg-surface hover:border-primary/40'
                    }`}
                  >
                    <div className="flex items-start justify-between gap-2">
                      <div className="min-w-0">
                        <div className="flex items-center gap-2">
                          <p className="truncate text-sm font-bold text-foreground">
                            {adm.fullName}
                          </p>
                          <span
                            className={`rounded-full px-2 py-0.5 text-[10px] font-bold ${
                              adm.superAdmin
                                ? 'bg-amber-500/15 text-amber-800'
                                : 'bg-primary/10 text-primary'
                            }`}
                          >
                            {adm.role}
                          </span>
                        </div>
                        <p className="truncate text-xs text-muted-foreground">{adm.email}</p>
                        <p className="mt-0.5 text-[11px] font-semibold">
                          Status:{' '}
                          <span
                            className={
                              adm.accountStatus === 'ACTIVE'
                                ? 'text-primary'
                                : 'text-destructive'
                            }
                          >
                            {adm.accountStatus}
                          </span>
                        </p>
                      </div>
                    </div>

                    {!adm.superAdmin && (
                      <div
                        className="mt-3 flex flex-wrap gap-1.5 border-t border-border pt-2.5"
                        onClick={(e) => e.stopPropagation()}
                      >
                        <Button
                          size="sm"
                          variant="outline"
                          onClick={async () => {
                            await updateStatus.mutateAsync({
                              userId: adm.userId,
                              active: adm.accountStatus !== 'ACTIVE',
                            })
                            setFeedback(
                              `${adm.email} is now ${
                                adm.accountStatus === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
                              }.`,
                            )
                          }}
                        >
                          {adm.accountStatus === 'ACTIVE' ? (
                            <>
                              <UserX className="mr-1 h-3 w-3 text-destructive" /> Deactivate
                            </>
                          ) : (
                            <>
                              <UserCheck className="mr-1 h-3 w-3 text-primary" /> Activate
                            </>
                          )}
                        </Button>
                        <Button
                          size="sm"
                          variant="outline"
                          onClick={() => setResetTarget(adm)}
                        >
                          <KeyRound className="mr-1 h-3 w-3" /> Reset Pwd
                        </Button>
                        <Button
                          size="sm"
                          variant="outline"
                          onClick={async () => {
                            await revokeSessions.mutateAsync(adm.userId)
                            setFeedback(`Revoked all active sessions for ${adm.email}.`)
                          }}
                        >
                          <LogOut className="mr-1 h-3 w-3" /> Revoke
                        </Button>
                      </div>
                    )}
                  </div>
                )
              })}
            </div>
          )}
        </div>

        {/* 12 Modules x 7 Permissions Matrix */}
        <div className="rounded-2xl border border-border bg-card p-5 xl:col-span-8">
          <div className="flex flex-wrap items-center justify-between gap-3 border-b border-border pb-3">
            <div>
              <h2 className="font-display text-lg font-bold">
                Dynamic RBAC Matrix — {activeAdmin?.fullName ?? 'Select Admin'}
              </h2>
              <p className="text-xs text-muted-foreground">
                {activeAdmin?.superAdmin
                  ? 'Super Admin holds protected system-wide authority across all 12 modules.'
                  : 'Toggle module-level permissions below. Enforced on all backend APIs.'}
              </p>
            </div>
            {!activeAdmin?.superAdmin && activeAdmin && (
              <Button
                size="sm"
                disabled={updatePerms.isPending}
                onClick={handleSaveMatrix}
              >
                <Save className="mr-1.5 h-3.5 w-3.5" />
                Save Permissions
              </Button>
            )}
          </div>

          <div className="mt-4 overflow-x-auto">
            <table className="w-full text-left text-xs">
              <thead className="border-b border-border bg-surface text-muted-foreground">
                <tr>
                  <th className="px-3 py-2.5 font-semibold">Module</th>
                  {PERM_COLS.map((c) => (
                    <th key={c.key} className="px-2 py-2.5 text-center font-semibold">
                      {c.label}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody className="divide-y divide-border">
                {MODULES.map((m) => {
                  const row = currentMatrix.find((p) => p.moduleCode === m.code)
                  const locked = Boolean(activeAdmin?.superAdmin) || m.code === 'SETTINGS'
                  return (
                    <tr key={m.code} className="hover:bg-surface/40">
                      <td className="px-3 py-2.5 font-semibold text-foreground">
                        <div className="flex items-center gap-1.5">
                          {m.code === 'SETTINGS' ? (
                            <ShieldAlert className="h-3.5 w-3.5 text-amber-600" />
                          ) : (
                            <ShieldCheck className="h-3.5 w-3.5 text-primary" />
                          )}
                          <span>{m.label}</span>
                        </div>
                      </td>
                      {PERM_COLS.map((col) => (
                        <td key={col.key} className="px-2 py-2.5 text-center">
                          <input
                            type="checkbox"
                            disabled={locked}
                            checked={Boolean(row?.[col.key])}
                            onChange={() => togglePerm(m.code, col.key)}
                            className="h-4 w-4 accent-primary"
                          />
                        </td>
                      ))}
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {/* Admin Activity Audit Logs */}
      <div className="rounded-2xl border border-border bg-card p-5">
        <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-2">
            <Activity className="h-4 w-4 text-primary" />
            <div>
              <h2 className="font-display text-lg font-bold">Admin Activity Audit Logs</h2>
              <p className="text-xs text-muted-foreground">
                Immutable trail of Super Admin &amp; subordinate admin actions.
              </p>
            </div>
          </div>

          <select
            value={logModuleFilter}
            onChange={(e) => setLogModuleFilter(e.target.value)}
            className="h-9 rounded-md border border-border bg-background px-3 text-xs"
          >
            <option value="">All Modules</option>
            {MODULES.map((m) => (
              <option key={m.code} value={m.code}>
                {m.label}
              </option>
            ))}
          </select>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead className="border-b border-border bg-surface text-muted-foreground">
              <tr>
                <th className="px-3 py-2.5">Timestamp</th>
                <th className="px-3 py-2.5">Admin</th>
                <th className="px-3 py-2.5">Module</th>
                <th className="px-3 py-2.5">Action</th>
                <th className="px-3 py-2.5">Details</th>
                <th className="px-3 py-2.5">IP</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-border">
              {(logs ?? []).length === 0 ? (
                <tr>
                  <td colSpan={6} className="py-6 text-center text-muted-foreground">
                    No activity logs recorded yet.
                  </td>
                </tr>
              ) : (
                (logs ?? []).map((l) => (
                  <tr key={l.id} className="hover:bg-surface/40">
                    <td className="whitespace-nowrap px-3 py-2 text-muted-foreground">
                      {new Date(l.createdAt).toLocaleString()}
                    </td>
                    <td className="px-3 py-2 font-semibold">{l.adminName}</td>
                    <td className="px-3 py-2">{l.moduleCode}</td>
                    <td className="px-3 py-2">
                      <span className="rounded-full bg-primary/10 px-2 py-0.5 text-[10px] font-semibold text-primary">
                        {l.action}
                      </span>
                    </td>
                    <td className="px-3 py-2 text-muted-foreground">
                      {l.previousValues ? `${l.previousValues} → ` : ''}
                      {l.updatedValues ?? '—'}
                    </td>
                    <td className="px-3 py-2 font-mono text-[11px] text-muted-foreground">
                      {l.ipAddress ?? '—'}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {resetTarget && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
          <form
            onSubmit={handleResetPwd}
            className="w-full max-w-md space-y-4 rounded-2xl border border-border bg-card p-6 shadow-xl"
          >
            <h3 className="font-display text-lg font-bold">
              Reset Password — {resetTarget.fullName}
            </h3>
            <input
              type="password"
              required
              minLength={6}
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              placeholder="New password (min 6 characters)"
              className="h-10 w-full rounded-md border border-border bg-background px-3 text-sm"
            />
            <div className="flex justify-end gap-2">
              <Button type="button" variant="outline" onClick={() => setResetTarget(null)}>
                Cancel
              </Button>
              <Button type="submit" disabled={resetPassword.isPending}>
                Update Password
              </Button>
            </div>
          </form>
        </div>
      )}
    </div>
  )
}
