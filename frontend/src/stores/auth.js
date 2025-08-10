import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import axios from 'axios'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const token = ref(localStorage.getItem('token') || null)

  const isAuthenticated = computed(() => !!token.value)

  const login = async (credentials) => {
    try {
      // Demo mode - simulate backend response
      const demoUsers = {
        'admin': { 
          username: 'admin', 
          role: 'ADMIN', 
          name: 'Administrator',
          token: 'demo-admin-token-123'
        },
        'doctor': { 
          username: 'doctor', 
          role: 'DOCTOR', 
          name: 'Dr. Smith',
          token: 'demo-doctor-token-456'
        },
        'receptionist': { 
          username: 'receptionist', 
          role: 'RECEPTIONIST', 
          name: 'Jane Doe',
          token: 'demo-receptionist-token-789'
        }
      }
      
      const user = demoUsers[credentials.username]
      
      if (user && credentials.password === credentials.username + '123') {
        token.value = user.token
        user.value = { username: user.username, role: user.role, name: user.name }
        
        localStorage.setItem('token', user.token)
        localStorage.setItem('user', JSON.stringify(user.value))
        
        // Set default authorization header
        axios.defaults.headers.common['Authorization'] = `Bearer ${user.token}`
        
        return { success: true }
      } else {
        return { 
          success: false, 
          error: 'Invalid username or password' 
        }
      }
    } catch (error) {
      return { 
        success: false, 
        error: 'Login failed - Demo mode' 
      }
    }
  }

  const logout = async () => {
    try {
      // In demo mode, just clear local data
      console.log('Logging out in demo mode')
    } catch (error) {
      console.error('Logout error:', error)
    } finally {
      token.value = null
      user.value = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      delete axios.defaults.headers.common['Authorization']
    }
  }

  const initializeAuth = () => {
    if (token.value) {
      axios.defaults.headers.common['Authorization'] = `Bearer ${token.value}`
      // Load user from localStorage in demo mode
      const savedUser = localStorage.getItem('user')
      if (savedUser) {
        user.value = JSON.parse(savedUser)
      }
    }
  }

  return {
    user,
    token,
    isAuthenticated,
    login,
    logout,
    initializeAuth
  }
})
