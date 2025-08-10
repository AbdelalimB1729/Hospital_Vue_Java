import { defineStore } from 'pinia'
import { ref } from 'vue'

const API_BASE_URL = 'http://localhost:8081/api'

export const useDepartmentsStore = defineStore('departments', () => {
  const departments = ref([])
  const loading = ref(false)
  const error = ref(null)

  const fetchDepartments = async () => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/departments`)
      if (!response.ok) {
        throw new Error('Failed to fetch departments')
      }
      const data = await response.json()
      departments.value = data
      return data
    } catch (err) {
      error.value = err.message
      console.error('Error fetching departments:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const createDepartment = async (departmentData) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/departments`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(departmentData)
      })

      if (!response.ok) {
        const errorText = await response.text()
        throw new Error(errorText || 'Failed to create department')
      }

      const newDepartment = await response.json()
      departments.value.push(newDepartment)
      return newDepartment
    } catch (err) {
      error.value = err.message
      console.error('Error creating department:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const updateDepartment = async (id, departmentData) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/departments/${id}`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(departmentData)
      })

      if (!response.ok) {
        const errorText = await response.text()
        throw new Error(errorText || 'Failed to update department')
      }

      const updatedDepartment = await response.json()
      const index = departments.value.findIndex(d => d.id === id)
      if (index !== -1) {
        departments.value[index] = updatedDepartment
      }
      return updatedDepartment
    } catch (err) {
      error.value = err.message
      console.error('Error updating department:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const deleteDepartment = async (id) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/departments/${id}`, {
        method: 'DELETE'
      })

      if (!response.ok) {
        throw new Error('Failed to delete department')
      }

      departments.value = departments.value.filter(d => d.id !== id)
      return true
    } catch (err) {
      error.value = err.message
      console.error('Error deleting department:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const getDepartmentById = async (id) => {
    loading.value = true
    error.value = null
    try {
      const response = await fetch(`${API_BASE_URL}/departments/${id}`)
      if (!response.ok) {
        throw new Error('Department not found')
      }
      const department = await response.json()
      return department
    } catch (err) {
      error.value = err.message
      console.error('Error fetching department:', err)
      throw err
    } finally {
      loading.value = false
    }
  }

  const searchDepartments = async (query) => {
    if (!query) return departments.value
    
    const searchTerm = query.toLowerCase()
    return departments.value.filter(department => 
      department.name.toLowerCase().includes(searchTerm) ||
      department.description.toLowerCase().includes(searchTerm)
    )
  }

  return {
    departments,
    loading,
    error,
    fetchDepartments,
    createDepartment,
    updateDepartment,
    deleteDepartment,
    getDepartmentById,
    searchDepartments
  }
})
