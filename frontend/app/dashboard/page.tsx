'use client'

import { useAuth } from '@/contexts/AuthContext'
import { useEffect, useState } from 'react'
import { api } from '@/lib/api'
import Layout from '@/components/Layout'
import { Ticket, Users, Clock, CheckCircle } from 'lucide-react'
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

export default function DashboardPage() {
  const { user } = useAuth()
  const [stats, setStats] = useState<DashboardStats | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const loadDashboardData = async () => {
      setLoading(true)
      
      try {
        if (user?.role === 'ADMIN') {
          // Admin gets full system stats
          const response = await api.get('/admin/dashboard')
          setStats(response.data)
        } else {
          // Regular users get their own ticket stats
          const response = await api.get('/tickets')
          const tickets = response.data.content || response.data
          
          // Calculate user-specific stats
          const userStats = {
            totalTickets: tickets.length,
            openTickets: tickets.filter((t: any) => t.status === 'OPEN').length,
            inProgressTickets: tickets.filter((t: any) => t.status === 'IN_PROGRESS').length,
            resolvedTickets: tickets.filter((t: any) => t.status === 'RESOLVED').length,
            closedTickets: tickets.filter((t: any) => t.status === 'CLOSED').length,
            totalUsers: 0,
            supportAgents: 0
          }
          setStats(userStats)
        }
      } catch (error) {
        console.error('Error loading dashboard:', error)
        // Set default stats on error
        setStats({
          totalTickets: 0,
          openTickets: 0,
          inProgressTickets: 0,
          resolvedTickets: 0,
          closedTickets: 0,
          totalUsers: 0,
          supportAgents: 0
        })
      } finally {
        setLoading(false)
      }
    }

    if (user) {
      loadDashboardData()
    }
  }, [user])

  if (loading) {
    return (
      <Layout>
        <div className="p-6">
          <div className="animate-pulse">
            <div className="h-8 bg-gray-200 rounded w-1/4 mb-6"></div>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
              {[...Array(4)].map((_, i) => (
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
      icon: Clock,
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
  ]

  if (user?.role === 'ADMIN') {
    statCards.push(
      {
        name: 'Total Users',
        value: stats?.totalUsers || 0,
        icon: Users,
        color: 'bg-purple-500',
        href: '/admin/users'
      }
    )
  }

  return (
    <Layout>
      <div className="p-6">
        <div className="mb-8">
          <h1 className="text-2xl font-bold text-gray-900">
            Welcome back, {user?.firstName}!
          </h1>
          <p className="text-gray-600">
            Here's what's happening with your tickets today.
          </p>
        </div>

        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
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
                href="/tickets/new"
                className="block w-full text-left px-4 py-2 text-sm font-medium text-primary-600 hover:text-primary-500 hover:bg-primary-50 rounded-md"
              >
                Create New Ticket
              </Link>
              <Link
                href="/tickets"
                className="block w-full text-left px-4 py-2 text-sm font-medium text-primary-600 hover:text-primary-500 hover:bg-primary-50 rounded-md"
              >
                View All Tickets
              </Link>
              {user?.role === 'ADMIN' && (
                <>
                  <Link
                    href="/admin/users"
                    className="block w-full text-left px-4 py-2 text-sm font-medium text-primary-600 hover:text-primary-500 hover:bg-primary-50 rounded-md"
                  >
                    Manage Users
                  </Link>
                  <Link
                    href="/admin"
                    className="block w-full text-left px-4 py-2 text-sm font-medium text-primary-600 hover:text-primary-500 hover:bg-primary-50 rounded-md"
                  >
                    Admin Panel
                  </Link>
                </>
              )}
            </div>
          </div>

          <div className="bg-white shadow rounded-lg p-6">
            <h3 className="text-lg font-medium text-gray-900 mb-4">Recent Activity</h3>
            <div className="text-sm text-gray-500">
              <p>No recent activity to display.</p>
              <p className="mt-2">Activity will appear here as you interact with the system.</p>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  )
}
