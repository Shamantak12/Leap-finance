'use client'

import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import { useParams, useRouter } from 'next/navigation'
import { api } from '@/lib/api'
import Layout from '@/components/Layout'
import { useAuth } from '@/contexts/AuthContext'
import toast from 'react-hot-toast'
import { format } from 'date-fns'
import { MessageSquare, User, Clock, CheckCircle, AlertCircle } from 'lucide-react'

interface Ticket {
  id: number
  subject: string
  description: string
  status: 'OPEN' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED'
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
  createdAt: string
  updatedAt: string
  createdBy: {
    id: number
    firstName: string
    lastName: string
  }
  assignedTo?: {
    id: number
    firstName: string
    lastName: string
  }
  comments: Comment[]
}

interface Comment {
  id: number
  content: string
  createdAt: string
  user: {
    id: number
    firstName: string
    lastName: string
  }
}

interface CommentForm {
  content: string
}

export default function TicketDetailPage() {
  const params = useParams()
  const router = useRouter()
  const { user } = useAuth()
  const [ticket, setTicket] = useState<Ticket | null>(null)
  const [loading, setLoading] = useState(true)
  const [commentLoading, setCommentLoading] = useState(false)
  
  const { register, handleSubmit, reset, formState: { errors } } = useForm<CommentForm>()

  useEffect(() => {
    if (params.id) {
      fetchTicket()
    }
  }, [params.id])

  const fetchTicket = async () => {
    try {
      const response = await api.get(`/tickets/${params.id}`)
      setTicket(response.data)
    } catch (error) {
      console.error('Failed to fetch ticket:', error)
      toast.error('Failed to load ticket')
    } finally {
      setLoading(false)
    }
  }

  const onSubmitComment = async (data: CommentForm) => {
    setCommentLoading(true)
    try {
      await api.post(`/tickets/${params.id}/comments`, data)
      toast.success('Comment added successfully')
      reset()
      fetchTicket() // Refresh ticket data
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'Failed to add comment')
    } finally {
      setCommentLoading(false)
    }
  }

  const updateTicketStatus = async (status: string) => {
    try {
      await api.put(`/tickets/${params.id}/status?status=${status}`)
      toast.success('Ticket status updated')
      fetchTicket()
    } catch (error: any) {
      toast.error(error.response?.data?.message || 'Failed to update status')
    }
  }

  const getStatusBadge = (status: string) => {
    const statusClasses = {
      OPEN: 'bg-yellow-100 text-yellow-800',
      IN_PROGRESS: 'bg-blue-100 text-blue-800',
      RESOLVED: 'bg-green-100 text-green-800',
      CLOSED: 'bg-gray-100 text-gray-800'
    }
    return `badge ${statusClasses[status as keyof typeof statusClasses] || 'bg-gray-100 text-gray-800'}`
  }

  const getPriorityBadge = (priority: string) => {
    const priorityClasses = {
      LOW: 'bg-green-100 text-green-800',
      MEDIUM: 'bg-yellow-100 text-yellow-800',
      HIGH: 'bg-orange-100 text-orange-800',
      URGENT: 'bg-red-100 text-red-800'
    }
    return `badge ${priorityClasses[priority as keyof typeof priorityClasses] || 'bg-gray-100 text-gray-800'}`
  }

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'OPEN':
        return <AlertCircle className="h-4 w-4" />
      case 'IN_PROGRESS':
        return <Clock className="h-4 w-4" />
      case 'RESOLVED':
      case 'CLOSED':
        return <CheckCircle className="h-4 w-4" />
      default:
        return <AlertCircle className="h-4 w-4" />
    }
  }

  if (loading) {
    return (
      <Layout>
        <div className="p-6">
          <div className="animate-pulse">
            <div className="h-8 bg-gray-200 rounded w-1/3 mb-6"></div>
            <div className="bg-white p-6 rounded-lg shadow h-64"></div>
          </div>
        </div>
      </Layout>
    )
  }

  if (!ticket) {
    return (
      <Layout>
        <div className="p-6">
          <div className="text-center">
            <h1 className="text-2xl font-bold text-gray-900 mb-4">Ticket Not Found</h1>
            <p className="text-gray-600 mb-6">The ticket you're looking for doesn't exist or you don't have access to it.</p>
            <button
              onClick={() => router.push('/tickets')}
              className="btn btn-primary"
            >
              Back to Tickets
            </button>
          </div>
        </div>
      </Layout>
    )
  }

  const canManageTicket = user?.role === 'ADMIN' || user?.role === 'SUPPORT_AGENT' || 
                         (user?.role === 'USER' && ticket.createdBy.id === user.id)

  return (
    <Layout>
      <div className="p-6">
        <div className="max-w-4xl mx-auto">
          {/* Header */}
          <div className="mb-6">
            <div className="flex items-center justify-between mb-4">
              <h1 className="text-2xl font-bold text-gray-900">{ticket.subject}</h1>
              <div className="flex items-center space-x-2">
                <span className={getStatusBadge(ticket.status)}>
                  {getStatusIcon(ticket.status)}
                  <span className="ml-1">{ticket.status.replace('_', ' ')}</span>
                </span>
                <span className={getPriorityBadge(ticket.priority)}>
                  {ticket.priority}
                </span>
              </div>
            </div>
            <div className="text-sm text-gray-500">
              <span>Created by {ticket.createdBy.firstName} {ticket.createdBy.lastName}</span>
              <span className="mx-2">•</span>
              <span>{format(new Date(ticket.createdAt), 'MMM d, yyyy h:mm a')}</span>
              {ticket.assignedTo && (
                <>
                  <span className="mx-2">•</span>
                  <span>Assigned to {ticket.assignedTo.firstName} {ticket.assignedTo.lastName}</span>
                </>
              )}
            </div>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            {/* Main Content */}
            <div className="lg:col-span-2 space-y-6">
              {/* Description */}
              <div className="bg-white shadow rounded-lg p-6">
                <h2 className="text-lg font-medium text-gray-900 mb-4">Description</h2>
                <div className="prose max-w-none">
                  <p className="text-gray-700 whitespace-pre-wrap">{ticket.description}</p>
                </div>
              </div>

              {/* Comments */}
              <div className="bg-white shadow rounded-lg p-6">
                <h2 className="text-lg font-medium text-gray-900 mb-4 flex items-center">
                  <MessageSquare className="h-5 w-5 mr-2" />
                  Comments ({ticket.comments?.length || 0})
                </h2>

                {/* Add Comment */}
                {canManageTicket && (
                  <form onSubmit={handleSubmit(onSubmitComment)} className="mb-6">
                    <div>
                      <textarea
                        {...register('content', { required: 'Comment is required' })}
                        rows={3}
                        className="input"
                        placeholder="Add a comment..."
                      />
                      {errors.content && (
                        <p className="mt-1 text-sm text-red-600">{errors.content.message}</p>
                      )}
                    </div>
                    <div className="mt-3 flex justify-end">
                      <button
                        type="submit"
                        disabled={commentLoading}
                        className="btn btn-primary"
                      >
                        {commentLoading ? 'Adding...' : 'Add Comment'}
                      </button>
                    </div>
                  </form>
                )}

                {/* Comments List */}
                <div className="space-y-4">
                  {ticket.comments && ticket.comments.length > 0 ? (
                    ticket.comments.map((comment) => (
                      <div key={comment.id} className="border-l-4 border-primary-200 pl-4">
                        <div className="flex items-center space-x-2 mb-2">
                          <User className="h-4 w-4 text-gray-400" />
                          <span className="text-sm font-medium text-gray-900">
                            {comment.user.firstName} {comment.user.lastName}
                          </span>
                          <span className="text-sm text-gray-500">
                            {format(new Date(comment.createdAt), 'MMM d, yyyy h:mm a')}
                          </span>
                        </div>
                        <p className="text-gray-700 whitespace-pre-wrap">{comment.content}</p>
                      </div>
                    ))
                  ) : (
                    <p className="text-gray-500 text-center py-4">No comments yet.</p>
                  )}
                </div>
              </div>
            </div>

            {/* Sidebar */}
            <div className="space-y-6">
              {/* Ticket Actions */}
              {(user?.role === 'ADMIN' || user?.role === 'SUPPORT_AGENT') && (
                <div className="bg-white shadow rounded-lg p-6">
                  <h3 className="text-lg font-medium text-gray-900 mb-4">Actions</h3>
                  <div className="space-y-3">
                    {ticket.status === 'OPEN' && (
                      <button
                        onClick={() => updateTicketStatus('IN_PROGRESS')}
                        className="w-full btn btn-primary"
                      >
                        Start Working
                      </button>
                    )}
                    {ticket.status === 'IN_PROGRESS' && (
                      <button
                        onClick={() => updateTicketStatus('RESOLVED')}
                        className="w-full btn btn-primary"
                      >
                        Mark as Resolved
                      </button>
                    )}
                    {ticket.status === 'RESOLVED' && (
                      <button
                        onClick={() => updateTicketStatus('CLOSED')}
                        className="w-full btn btn-secondary"
                      >
                        Close Ticket
                      </button>
                    )}
                  </div>
                </div>
              )}

              {/* Ticket Info */}
              <div className="bg-white shadow rounded-lg p-6">
                <h3 className="text-lg font-medium text-gray-900 mb-4">Ticket Information</h3>
                <dl className="space-y-3">
                  <div>
                    <dt className="text-sm font-medium text-gray-500">Ticket ID</dt>
                    <dd className="text-sm text-gray-900">#{ticket.id}</dd>
                  </div>
                  <div>
                    <dt className="text-sm font-medium text-gray-500">Status</dt>
                    <dd>
                      <span className={getStatusBadge(ticket.status)}>
                        {ticket.status.replace('_', ' ')}
                      </span>
                    </dd>
                  </div>
                  <div>
                    <dt className="text-sm font-medium text-gray-500">Priority</dt>
                    <dd>
                      <span className={getPriorityBadge(ticket.priority)}>
                        {ticket.priority}
                      </span>
                    </dd>
                  </div>
                  <div>
                    <dt className="text-sm font-medium text-gray-500">Created</dt>
                    <dd className="text-sm text-gray-900">
                      {format(new Date(ticket.createdAt), 'MMM d, yyyy h:mm a')}
                    </dd>
                  </div>
                  <div>
                    <dt className="text-sm font-medium text-gray-500">Last Updated</dt>
                    <dd className="text-sm text-gray-900">
                      {format(new Date(ticket.updatedAt), 'MMM d, yyyy h:mm a')}
                    </dd>
                  </div>
                </dl>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  )
}
