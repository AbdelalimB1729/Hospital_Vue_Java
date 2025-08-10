import { defineStore } from 'pinia'
import { ref } from 'vue'

const API_BASE_URL = 'http://localhost:8081/api'

export const usePatientsStore = defineStore('patients', () => {
  const patients = ref([])
  const loading = ref(false)
  const error = ref(null)

  const fetchPatients = async () => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/patients`)
      if (!response.ok) {
        throw new Error('Failed to fetch patients')
      }
      const data = await response.json()
      patients.value = data
      return data
    } catch (err) {
      error.value = err.message
      console.error('Error fetching patients:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const createPatient = async (patientData) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/patients`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(patientData)
      })

      if (!response.ok) {
        const errorText = await response.text()
        throw new Error(errorText || 'Failed to create patient')
      }

      const newPatient = await response.json()
      patients.value.push(newPatient)
      return newPatient
    } catch (err) {
      error.value = err.message
      console.error('Error creating patient:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const updatePatient = async (id, patientData) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/patients/${id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(patientData)
      })

      if (!response.ok) {
        const errorText = await response.text()
        throw new Error(errorText || 'Failed to update patient')
      }

      const updatedPatient = await response.json()
      const index = patients.value.findIndex(p => p.id === id)
      if (index !== -1) {
        patients.value[index] = updatedPatient
      }
      return updatedPatient
    } catch (err) {
      error.value = err.message
      console.error('Error updating patient:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const deletePatient = async (id) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/patients/${id}`, {
        method: 'DELETE'
      })

      if (!response.ok) {
        throw new Error('Failed to delete patient')
      }

      patients.value = patients.value.filter(p => p.id !== id)
      return true
    } catch (err) {
      error.value = err.message
      console.error('Error deleting patient:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const getPatientById = async (id) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/patients/${id}`)
      if (!response.ok) {
        throw new Error('Patient not found')
      }
      const patient = await response.json()
      return patient
    } catch (err) {
      error.value = err.message
      console.error('Error fetching patient:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const searchPatients = async (query) => {
    if (!query) return patients.value
    
    const searchTerm = query.toLowerCase()
    return patients.value.filter(patient => 
      patient.firstName.toLowerCase().includes(searchTerm) ||
      patient.lastName.toLowerCase().includes(searchTerm) ||
      patient.email.toLowerCase().includes(searchTerm)
    )
  }

  return {
    patients,
    loading,
    error,
    fetchPatients,
    createPatient,
    updatePatient,
    deletePatient,
    getPatientById,
    searchPatients
  }
})
