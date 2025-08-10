import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useMedicalRecordsStore = defineStore('medicalRecords', () => {
  const medicalRecords = ref([
    {
      id: 1,
      patientId: 1,
      patientName: 'Alice Johnson',
      doctorId: 1,
      doctorName: 'Dr. Sarah Johnson',
      recordDate: '2024-01-10',
      diagnosis: 'Hypertension',
      treatment: 'Lisinopril 10mg daily',
      symptoms: 'High blood pressure, headaches',
      notes: 'Patient shows improvement with medication',
      isActive: true
    },
    {
      id: 2,
      patientId: 2,
      patientName: 'Bob Wilson',
      doctorId: 2,
      doctorName: 'Dr. Michael Chen',
      recordDate: '2024-01-12',
      diagnosis: 'Asthma',
      treatment: 'Albuterol inhaler as needed',
      symptoms: 'Shortness of breath, wheezing',
      notes: 'Asthma well controlled with current treatment',
      isActive: true
    },
    {
      id: 3,
      patientId: 3,
      patientName: 'Carol Davis',
      doctorId: 3,
      doctorName: 'Dr. Emily Davis',
      recordDate: '2024-01-14',
      diagnosis: 'Type 2 Diabetes',
      treatment: 'Metformin 500mg twice daily',
      symptoms: 'Increased thirst, frequent urination',
      notes: 'Blood sugar levels improving with diet and medication',
      isActive: true
    }
  ])

  let nextId = 4

  const fetchMedicalRecords = async () => {
    await new Promise(resolve => setTimeout(resolve, 500))
    return medicalRecords.value
  }

  const createMedicalRecord = async (recordData) => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    const newRecord = {
      id: nextId++,
      ...recordData,
      recordDate: new Date().toISOString().split('T')[0],
      isActive: true
    }
    
    medicalRecords.value.push(newRecord)
    return newRecord
  }

  const updateMedicalRecord = async (id, recordData) => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    const index = medicalRecords.value.findIndex(r => r.id === id)
    if (index !== -1) {
      const updatedRecord = {
        ...medicalRecords.value[index],
        ...recordData,
        id
      }
      medicalRecords.value[index] = updatedRecord
      return updatedRecord
    }
    throw new Error('Medical record not found')
  }

  const deleteMedicalRecord = async (id) => {
    await new Promise(resolve => setTimeout(resolve, 300))
    
    const index = medicalRecords.value.findIndex(r => r.id === id)
    if (index !== -1) {
      medicalRecords.value.splice(index, 1)
      return true
    }
    throw new Error('Medical record not found')
  }

  const getMedicalRecordById = async (id) => {
    await new Promise(resolve => setTimeout(resolve, 200))
    
    const record = medicalRecords.value.find(r => r.id === id)
    if (!record) {
      throw new Error('Medical record not found')
    }
    return record
  }

  const searchMedicalRecords = async (query) => {
    await new Promise(resolve => setTimeout(resolve, 200))
    
    if (!query) return medicalRecords.value
    
    const searchTerm = query.toLowerCase()
    return medicalRecords.value.filter(record => 
      record.patientName.toLowerCase().includes(searchTerm) ||
      record.doctorName.toLowerCase().includes(searchTerm) ||
      record.diagnosis.toLowerCase().includes(searchTerm) ||
      record.treatment.toLowerCase().includes(searchTerm)
    )
  }

  return {
    medicalRecords,
    fetchMedicalRecords,
    createMedicalRecord,
    updateMedicalRecord,
    deleteMedicalRecord,
    getMedicalRecordById,
    searchMedicalRecords
  }
})
