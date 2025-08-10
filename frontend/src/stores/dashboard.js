import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useDashboardStore = defineStore('dashboard', () => {
  const stats = ref({
    patients: 3,
    doctors: 2,
    appointments: 5,
    departments: 4
  })

  const fetchStats = async () => {
    // Simulate API delay
    await new Promise(resolve => setTimeout(resolve, 300))
    return stats.value
  }

  const updateStats = (newStats) => {
    stats.value = { ...stats.value, ...newStats }
  }

  return {
    stats,
    fetchStats,
    updateStats
  }
})
