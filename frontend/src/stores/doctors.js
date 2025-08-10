import { defineStore } from 'pinia'
import { ref } from 'vue'

const API_BASE_URL = 'http://localhost:8081/api'

export const useDoctorsStore = defineStore('doctors', () => {
  const doctors = ref([])
  const loading = ref(false)
  const error = ref(null)

  const fetchDoctors = async () => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/doctors`)
      if (!response.ok) {
        throw new Error('Failed to fetch doctors')
      }
      const data = await response.json()
      doctors.value = data
      return data
    } catch (err) {
      error.value = err.message
      console.error('Error fetching doctors:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const createDoctor = async (doctorData) => {
    loading.value = true
    error.value = null
    try {
      // Convert frontend field names to backend field names
      const backendData = {
        firstName: doctorData.firstName,
        lastName: doctorData.lastName,
        email: doctorData.email,
        phoneNumber: doctorData.phoneNumber,
        specialty: doctorData.specialization,
        licenseNumber: doctorData.licenseNumber,
        yearsOfExperience: doctorData.experience ? parseInt(doctorData.experience) : null,
        department: doctorData.departmentId ? { id: doctorData.departmentId } : null
      }

      const response = await fetch(`${API_BASE_URL}/doctors`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(backendData)
      })

      if (!response.ok) {
        const errorText = await response.text()
        throw new Error(errorText || 'Failed to create doctor')
      }

      const newDoctor = await response.json()
      doctors.value.push(newDoctor)
      return newDoctor
    } catch (err) {
      error.value = err.message
      console.error('Error creating doctor:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const updateDoctor = async (id, doctorData) => {
    loading.value = true
    error.value = null
    try {
      // Convert frontend field names to backend field names
      const backendData = {
        firstName: doctorData.firstName,
        lastName: doctorData.lastName,
        email: doctorData.email,
        phoneNumber: doctorData.phoneNumber,
        specialty: doctorData.specialization,
        licenseNumber: doctorData.licenseNumber,
        yearsOfExperience: doctorData.experience ? parseInt(doctorData.experience) : null,
        department: doctorData.departmentId ? { id: doctorData.departmentId } : null
      }

      const response = await fetch(`${API_BASE_URL}/doctors/${id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(backendData)
      })

      if (!response.ok) {
        const errorText = await response.text()
        throw new Error(errorText || 'Failed to update doctor')
      }

      const updatedDoctor = await response.json()
      const index = doctors.value.findIndex(d => d.id === id)
      if (index !== -1) {
        doctors.value[index] = updatedDoctor
      }
      return updatedDoctor
    } catch (err) {
      error.value = err.message
      console.error('Error updating doctor:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const deleteDoctor = async (id) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/doctors/${id}`, {
        method: 'DELETE'
      })

      if (!response.ok) {
        throw new Error('Failed to delete doctor')
      }

      doctors.value = doctors.value.filter(d => d.id !== id)
      return true
    } catch (err) {
      error.value = err.message
      console.error('Error deleting doctor:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const getDoctorById = async (id) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/doctors/${id}`)
      if (!response.ok) {
        throw new Error('Doctor not found')
      }
      const doctor = await response.json()
      return doctor
    } catch (err) {
      error.value = err.message
      console.error('Error fetching doctor:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const searchDoctors = async (query) => {
    if (!query) return doctors.value
    
    const searchTerm = query.toLowerCase()
    return doctors.value.filter(doctor => 
      doctor.firstName.toLowerCase().includes(searchTerm) ||
      doctor.lastName.toLowerCase().includes(searchTerm) ||
      doctor.email.toLowerCase().includes(searchTerm) ||
      doctor.specialty.toLowerCase().includes(searchTerm)
    )
  }

  return {
    doctors,
    loading,
    error,
    fetchDoctors,
    createDoctor,
    updateDoctor,
    deleteDoctor,
    getDoctorById,
    searchDoctors
  }
})
