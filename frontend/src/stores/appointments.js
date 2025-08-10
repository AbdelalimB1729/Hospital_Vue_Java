import { defineStore } from 'pinia'
import { ref } from 'vue'

const API_BASE_URL = 'http://localhost:8081/api'

export const useAppointmentsStore = defineStore('appointments', () => {
  const appointments = ref([])
  const loading = ref(false)
  const error = ref(null)

  const fetchAppointments = async () => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/appointments`)
      if (!response.ok) {
        throw new Error('Failed to fetch appointments')
      }
      const data = await response.json()
      appointments.value = data
      return data
    } catch (err) {
      error.value = err.message
      console.error('Error fetching appointments:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const createAppointment = async (appointmentData) => {
    loading.value = true
    error.value = null
    try {
      // Convert frontend field names to backend field names
      const backendData = {
        patient: { id: appointmentData.patientId },
        doctor: { id: appointmentData.doctorId },
        appointmentDate: new Date(`${appointmentData.appointmentDate}T${appointmentData.appointmentTime}`).toISOString(),
        appointmentType: appointmentData.type,
        notes: appointmentData.notes
      }

      const response = await fetch(`${API_BASE_URL}/appointments`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(backendData)
      })

      if (!response.ok) {
        const errorText = await response.text()
        throw new Error(errorText || 'Failed to create appointment')
      }

      const newAppointment = await response.json()
      appointments.value.push(newAppointment)
      return newAppointment
    } catch (err) {
      error.value = err.message
      console.error('Error creating appointment:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const updateAppointment = async (id, appointmentData) => {
    loading.value = true
    error.value = null
    try {
      // Convert frontend field names to backend field names
      const backendData = {
        patient: { id: appointmentData.patientId },
        doctor: { id: appointmentData.doctorId },
        appointmentDate: new Date(`${appointmentData.appointmentDate}T${appointmentData.appointmentTime}`).toISOString(),
        appointmentType: appointmentData.type,
        notes: appointmentData.notes
      }

      const response = await fetch(`${API_BASE_URL}/appointments/${id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(backendData)
      })

      if (!response.ok) {
        const errorText = await response.text()
        throw new Error(errorText || 'Failed to update appointment')
      }

      const updatedAppointment = await response.json()
      const index = appointments.value.findIndex(a => a.id === id)
      if (index !== -1) {
        appointments.value[index] = updatedAppointment
      }
      return updatedAppointment
    } catch (err) {
      error.value = err.message
      console.error('Error updating appointment:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const deleteAppointment = async (id) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/appointments/${id}`, {
        method: 'DELETE'
      })

      if (!response.ok) {
        throw new Error('Failed to delete appointment')
      }

      appointments.value = appointments.value.filter(a => a.id !== id)
      return true
    } catch (err) {
      error.value = err.message
      console.error('Error deleting appointment:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const getAppointmentById = async (id) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/appointments/${id}`)
      if (!response.ok) {
        throw new Error('Appointment not found')
      }
      const appointment = await response.json()
      return appointment
    } catch (err) {
      error.value = err.message
      console.error('Error fetching appointment:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const searchAppointments = async (query) => {
    if (!query) return appointments.value
    
    const searchTerm = query.toLowerCase()
    return appointments.value.filter(appointment => 
      appointment.patient?.firstName?.toLowerCase().includes(searchTerm) ||
      appointment.patient?.lastName?.toLowerCase().includes(searchTerm) ||
      appointment.doctor?.firstName?.toLowerCase().includes(searchTerm) ||
      appointment.doctor?.lastName?.toLowerCase().includes(searchTerm) ||
      appointment.appointmentType?.toLowerCase().includes(searchTerm)
    )
  }

  return {
    appointments,
    loading,
    error,
    fetchAppointments,
    createAppointment,
    updateAppointment,
    deleteAppointment,
    getAppointmentById,
    searchAppointments
  }
})
