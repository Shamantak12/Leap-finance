'use client'

import { useEffect, useState } from 'react'
import { api } from '@/lib/api'
import Layout from '@/components/Layout'
import { Users, Ticket, BarChart3, Clock, CheckCircle, AlertCircle } from 'lucide-react'
import Link from 'next/link'

interface DashboardStats {
  totalTickets: number
  openTickets: number
  inProgressTickets: number
  resolvedTickets: number
  closedTickets: number
  totalUsers: number
  supportAgents: number
}

export default function AdminPage() {
  const [stats, setStats] = useState<DashboardStats | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    fetchStats()
  }, [])

  const fetchStats = async () => {
    try {
      const response = await api.get('/admin/dashboard')
      setStats(response.data)
    } catch (error) {
      console.error('Failed to fetch admin stats:', error)
    } finally {
      setLoading(false)
    }
  }

  if (loading) {
    return (
      <Layout>
        <div className="p-6">
          <div className="animate-pulse">
            <div className="h-8 bg-gray-200 rounded w-1/4 mb-6"></div>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
              {[...Array(6)].map((_, i) => (
                <div key={i} className="bg-white p-6 rounded-lg shadow h-32"></div>
              ))}
            </div>
          </div>
        </div>
      </Layout>
    )
  }

  const statCards = [
    {
      name: 'Total Tickets',
      value: stats?.totalTickets || 0,
      icon: Ticket,
      color: 'bg-blue-500',
      href: '/tickets'
    },
    {
      name: 'Open Tickets',
      value: stats?.openTickets || 0,
      icon: AlertCircle,
      color: 'bg-yellow-500',
      href: '/tickets?status=OPEN'
    },
    {
      name: 'In Progress',
      value: stats?.inProgressTickets || 0,
      icon: Clock,
      color: 'bg-orange-500',
      href: '/tickets?status=IN_PROGRESS'
    },
    {
      name: 'Resolved',
      value: stats?.resolvedTickets || 0,
      icon: CheckCircle,
      color: 'bg-green-500',
      href: '/tickets?status=RESOLVED'
    },
    {
      name: 'Total Users',
      value: stats?.totalUsers || 0,
      icon: Users,
      color: 'bg-purple-500',
      href: '/admin/users'
    },
    {
      name: 'Support Agents',
      value: stats?.supportAgents || 0,
      icon: BarChart3,
      color: 'bg-indigo-500',
      href: '/admin/users?role=SUPPORT_AGENT'
    }
  ]

  return (
    <Layout>
      <div className="p-6">
        <div className="mb-8">
          <h1 className="text-2xl font-bold text-gray-900">Admin Dashboard</h1>
          <p className="text-gray-600">
            Overview of system statistics and management tools.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
          {statCards.map((stat) => {
            const Icon = stat.icon
            return (
              <Link key={stat.name} href={stat.href}>
                <div className="bg-white overflow-hidden shadow rounded-lg hover:shadow-md transition-shadow">
                  <div className="p-5">
                    <div className="flex items-center">
                      <div className="flex-shrink-0">
                        <div className={`p-3 rounded-md ${stat.color}`}>
                          <Icon className="h-6 w-6 text-white" />
                        </div>
                      </div>
                      <div className="ml-5 w-0 flex-1">
                        <dl>
                          <dt className="text-sm font-medium text-gray-500 truncate">
                            {stat.name}
                          </dt>
                          <dd className="text-lg font-medium text-gray-900">
                            {stat.value}
                          </dd>
                        </dl>
                      </div>
                    </div>
                  </div>
                </div>
              </Link>
            )
          })}
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="bg-white shadow rounded-lg p-6">
            <h3 className="text-lg font-medium text-gray-900 mb-4">Quick Actions</h3>
            <div className="space-y-3">
              <Link
                href="/admin/users"
                className="block w-full text-left px-4 py-2 text-sm font-medium text-primary-600 hover:text-primary-500 hover:bg-primary-50 rounded-md"
              >
                Manage Users
              </Link>
              <Link
                href="/tickets"
                className="block w-full text-left px-4 py-2 text-sm font-medium text-primary-600 hover:text-primary-500 hover:bg-primary-50 rounded-md"
              >
                View All Tickets
              </Link>
              <Link
                href="/admin/users/new"
                className="block w-full text-left px-4 py-2 text-sm font-medium text-primary-600 hover:text-primary-500 hover:bg-primary-50 rounded-md"
              >
                Add New User
              </Link>
            </div>
          </div>

          <div className="bg-white shadow rounded-lg p-6">
            <h3 className="text-lg font-medium text-gray-900 mb-4">System Status</h3>
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <span className="text-sm text-gray-600">Database</span>
                <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                  Online
                </span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-sm text-gray-600">Email Service</span>
                <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                  Online
                </span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-sm text-gray-600">API</span>
                <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                  Online
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  )
}
