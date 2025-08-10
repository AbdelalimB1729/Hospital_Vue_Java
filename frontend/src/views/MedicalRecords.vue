<template>
  <Layout>
    <div class="space-y-6">
      <!-- Header -->
      <div class="flex justify-between items-center">
        <h1 class="text-2xl font-semibold text-gray-900">Medical Records</h1>
        <button
          @click="showAddModal = true"
          class="btn-primary"
        >
          Add Medical Record
        </button>
      </div>

      <!-- Search and Filters -->
      <div class="bg-white p-4 rounded-lg shadow">
        <div class="flex gap-4">
          <div class="flex-1">
            <input
              v-model="searchQuery"
              type="text"
              placeholder="Search medical records..."
              class="input-field"
            />
          </div>
          <button
            @click="fetchMedicalRecords"
            class="btn-secondary"
          >
            Search
          </button>
        </div>
      </div>

      <!-- Medical Records Table -->
      <div class="bg-white shadow overflow-hidden sm:rounded-md">
        <ul class="divide-y divide-gray-200">
          <li v-for="record in filteredMedicalRecords" :key="record.id" class="px-6 py-4">
            <div class="flex items-center justify-between">
              <div class="flex items-center">
                <div class="flex-shrink-0 h-10 w-10">
                  <div class="h-10 w-10 rounded-full bg-red-300 flex items-center justify-center">
                    <svg class="w-5 h-5 text-red-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
                    </svg>
                  </div>
                </div>
                <div class="ml-4">
                  <div class="text-sm font-medium text-gray-900">
                    {{ record.patientName }} - {{ record.diagnosis }}
                  </div>
                  <div class="text-sm text-gray-500">
                    Doctor: {{ record.doctorName }} | Date: {{ record.recordDate }}
                  </div>
                  <div class="text-sm text-gray-500">
                    Treatment: {{ record.treatment }}
                  </div>
                </div>
              </div>
              <div class="flex space-x-2">
                <button
                  @click="viewMedicalRecord(record)"
                  class="text-primary-600 hover:text-primary-900 text-sm font-medium"
                >
                  View
                </button>
                <button
                  @click="editMedicalRecord(record)"
                  class="text-gray-600 hover:text-gray-900 text-sm font-medium"
                >
                  Edit
                </button>
                <button
                  @click="deleteMedicalRecord(record.id)"
                  class="text-red-600 hover:text-red-900 text-sm font-medium"
                >
                  Delete
                </button>
              </div>
            </div>
          </li>
        </ul>
      </div>

      <!-- Add/Edit Medical Record Modal -->
      <div v-if="showAddModal || showEditModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <h3 class="text-lg font-medium text-gray-900 mb-4">
              {{ showEditModal ? 'Edit Medical Record' : 'Add New Medical Record' }}
            </h3>
            <form @submit.prevent="showEditModal ? updateMedicalRecord() : createMedicalRecord()">
              <div class="space-y-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700">Patient Name</label>
                  <input
                    v-model="recordForm.patientName"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Doctor Name</label>
                  <input
                    v-model="recordForm.doctorName"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Diagnosis</label>
                  <input
                    v-model="recordForm.diagnosis"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Treatment</label>
                  <textarea
                    v-model="recordForm.treatment"
                    rows="2"
                    required
                    class="input-field"
                  ></textarea>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Symptoms</label>
                  <textarea
                    v-model="recordForm.symptoms"
                    rows="2"
                    class="input-field"
                  ></textarea>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Notes</label>
                  <textarea
                    v-model="recordForm.notes"
                    rows="3"
                    class="input-field"
                  ></textarea>
                </div>
              </div>
              <div class="flex justify-end space-x-3 mt-6">
                <button
                  type="button"
                  @click="closeModal"
                  class="btn-secondary"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  class="btn-primary"
                >
                  {{ showEditModal ? 'Update' : 'Create' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

      <!-- Medical Record Info Modal -->
      <div v-if="showInfoModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-10 mx-auto p-5 border w-11/12 max-w-2xl shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <div class="flex justify-between items-center mb-4">
              <h3 class="text-lg font-medium text-gray-900">
                Medical Record - {{ selectedRecord?.patientName }}
              </h3>
              <button
                @click="closeInfoModal"
                class="text-gray-400 hover:text-gray-600"
              >
                <svg class="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"></path>
                </svg>
              </button>
            </div>
            
            <div v-if="selectedRecord" class="space-y-6">
              <div class="bg-red-50 p-6 rounded-lg">
                <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div class="space-y-3">
                    <div class="flex items-center">
                      <div class="w-16 h-16 rounded-full bg-red-300 flex items-center justify-center mr-4">
                        <svg class="w-8 h-8 text-red-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z"></path>
                        </svg>
                      </div>
                      <div>
                        <h4 class="text-xl font-semibold text-gray-900">
                          {{ selectedRecord.patientName }}
                        </h4>
                        <p class="text-red-600">Record ID: {{ selectedRecord.id }}</p>
                      </div>
                    </div>
                  </div>
                  
                  <div class="space-y-3">
                    <div><span class="font-medium text-gray-700">Doctor:</span> {{ selectedRecord.doctorName }}</div>
                    <div><span class="font-medium text-gray-700">Record Date:</span> {{ selectedRecord.recordDate }}</div>
                    <div><span class="font-medium text-gray-700">Diagnosis:</span> {{ selectedRecord.diagnosis }}</div>
                  </div>
                </div>
                
                <div class="mt-6 pt-6 border-t border-red-200">
                  <h5 class="font-semibold text-gray-900 mb-3">Treatment</h5>
                  <p class="text-gray-700">{{ selectedRecord.treatment }}</p>
                </div>

                <div v-if="selectedRecord.symptoms" class="mt-6 pt-6 border-t border-red-200">
                  <h5 class="font-semibold text-gray-900 mb-3">Symptoms</h5>
                  <p class="text-gray-700">{{ selectedRecord.symptoms }}</p>
                </div>

                <div v-if="selectedRecord.notes" class="mt-6 pt-6 border-t border-red-200">
                  <h5 class="font-semibold text-gray-900 mb-3">Notes</h5>
                  <p class="text-gray-700">{{ selectedRecord.notes }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </Layout>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import Layout from '../components/Layout.vue'
import { useMedicalRecordsStore } from '../stores/medicalRecords'

export default {
  name: 'MedicalRecords',
  components: {
    Layout
  },
  setup() {
    const medicalRecordsStore = useMedicalRecordsStore()
    const medicalRecords = ref([])
    const searchQuery = ref('')
    const showAddModal = ref(false)
    const showEditModal = ref(false)
    const editingRecordId = ref(null)
    
    const recordForm = ref({
      patientName: '',
      doctorName: '',
      diagnosis: '',
      treatment: '',
      symptoms: '',
      notes: ''
    })

    const filteredMedicalRecords = computed(() => {
      if (!searchQuery.value) return medicalRecords.value
      const query = searchQuery.value.toLowerCase()
      return medicalRecords.value.filter(record => 
        record.patientName.toLowerCase().includes(query) ||
        record.doctorName.toLowerCase().includes(query) ||
        record.diagnosis.toLowerCase().includes(query) ||
        record.treatment.toLowerCase().includes(query)
      )
    })

    const fetchMedicalRecords = async () => {
      try {
        const data = await medicalRecordsStore.fetchMedicalRecords()
        medicalRecords.value = data
      } catch (error) {
        console.error('Error fetching medical records:', error)
      }
    }

    const createMedicalRecord = async () => {
      try {
        const newRecord = await medicalRecordsStore.createMedicalRecord(recordForm.value)
        medicalRecords.value.push(newRecord)
        closeModal()
      } catch (error) {
        console.error('Error creating medical record:', error)
        alert('Error creating medical record')
      }
    }

    const updateMedicalRecord = async () => {
      try {
        const updatedRecord = await medicalRecordsStore.updateMedicalRecord(editingRecordId.value, recordForm.value)
        const index = medicalRecords.value.findIndex(r => r.id === editingRecordId.value)
        if (index !== -1) {
          medicalRecords.value[index] = updatedRecord
        }
        closeModal()
      } catch (error) {
        console.error('Error updating medical record:', error)
        alert('Error updating medical record')
      }
    }

    const deleteMedicalRecord = async (id) => {
      if (!confirm('Are you sure you want to delete this medical record?')) return
      
      try {
        await medicalRecordsStore.deleteMedicalRecord(id)
        medicalRecords.value = medicalRecords.value.filter(r => r.id !== id)
      } catch (error) {
        console.error('Error deleting medical record:', error)
        alert('Error deleting medical record')
      }
    }

    const editMedicalRecord = (record) => {
      editingRecordId.value = record.id
      recordForm.value = { ...record }
      showEditModal.value = true
    }

    const viewMedicalRecord = (record) => {
      selectedRecord.value = record
      showInfoModal.value = true
    }

    const closeModal = () => {
      showAddModal.value = false
      showEditModal.value = false
      editingRecordId.value = null
      recordForm.value = {
        patientName: '',
        doctorName: '',
        diagnosis: '',
        treatment: '',
        symptoms: '',
        notes: ''
      }
    }

    const closeInfoModal = () => {
      showInfoModal.value = false
      selectedRecord.value = null
    }

    const showInfoModal = ref(false)
    const selectedRecord = ref(null)

    onMounted(() => {
      fetchMedicalRecords()
    })

    return {
      medicalRecords,
      searchQuery,
      showAddModal,
      showEditModal,
      recordForm,
      filteredMedicalRecords,
      fetchMedicalRecords,
      createMedicalRecord,
      updateMedicalRecord,
      deleteMedicalRecord,
      editMedicalRecord,
      viewMedicalRecord,
      closeModal,
      showInfoModal,
      selectedRecord,
      closeInfoModal
    }
  }
}
</script>
