'use client'

import { useState } from 'react'
import { useForm } from 'react-hook-form'
import { useRouter } from 'next/navigation'
import { api } from '@/lib/api'
import Layout from '@/components/Layout'
import toast from 'react-hot-toast'

interface TicketForm {
  subject: string
  description: string
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT'
}

export default function NewTicketPage() {
  const router = useRouter()
  const [loading, setLoading] = useState(false)
  
  const { register, handleSubmit, formState: { errors } } = useForm<TicketForm>()

  const onSubmit = async (data: TicketForm) => {
    setLoading(true)
    
    try {
      const response = await api.post('/tickets', data)
      
      if (response.status === 200) {
        toast.success('Ticket created successfully!')
        router.push('/tickets')
      }
    } catch (error: any) {
      const errorMessage = error.response?.data?.message || 'Failed to create ticket'
      toast.error(errorMessage)
      console.error('Ticket creation error:', error)
    } finally {
      setLoading(false)
    }
  }

  return (
    <Layout>
      <div className="p-6">
        <div className="max-w-2xl mx-auto">
          <div className="mb-6">
            <h1 className="text-2xl font-bold text-gray-900">Create New Ticket</h1>
            <p className="text-gray-600">Describe your issue and we'll help you resolve it.</p>
          </div>

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            <div className="bg-white shadow rounded-lg p-6">
              <div className="space-y-6">
                <div>
                  <label htmlFor="subject" className="block text-sm font-medium text-gray-700 mb-1">
                    Subject *
                  </label>
                  <input
                    {...register('subject', { 
                      required: 'Subject is required',
                      maxLength: { value: 200, message: 'Subject must be less than 200 characters' }
                    })}
                    type="text"
                    className="input"
                    placeholder="Brief description of your issue"
                  />
                  {errors.subject && (
                    <p className="mt-1 text-sm text-red-600">{errors.subject.message}</p>
                  )}
                </div>

                <div>
                  <label htmlFor="priority" className="block text-sm font-medium text-gray-700 mb-1">
                    Priority *
                  </label>
                  <select
                    {...register('priority', { required: 'Priority is required' })}
                    className="input"
                  >
                    <option value="">Select priority</option>
                    <option value="LOW">Low - General questions or minor issues</option>
                    <option value="MEDIUM">Medium - Standard support requests</option>
                    <option value="HIGH">High - Important issues affecting work</option>
                    <option value="URGENT">Urgent - Critical issues requiring immediate attention</option>
                  </select>
                  {errors.priority && (
                    <p className="mt-1 text-sm text-red-600">{errors.priority.message}</p>
                  )}
                </div>

                <div>
                  <label htmlFor="description" className="block text-sm font-medium text-gray-700 mb-1">
                    Description *
                  </label>
                  <textarea
                    {...register('description', { 
                      required: 'Description is required',
                      maxLength: { value: 2000, message: 'Description must be less than 2000 characters' }
                    })}
                    rows={8}
                    className="input"
                    placeholder="Please provide detailed information about your issue. Include steps to reproduce, error messages, and any relevant context."
                  />
                  {errors.description && (
                    <p className="mt-1 text-sm text-red-600">{errors.description.message}</p>
                  )}
                  <p className="mt-1 text-sm text-gray-500">
                    Be as detailed as possible to help us resolve your issue quickly.
                  </p>
                </div>
              </div>
            </div>

            <div className="flex justify-end space-x-3">
              <button
                type="button"
                onClick={() => router.back()}
                className="btn btn-secondary"
              >
                Cancel
              </button>
              <button
                type="submit"
                disabled={loading}
                className="btn btn-primary"
              >
                {loading ? 'Creating...' : 'Create Ticket'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </Layout>
  )
}
