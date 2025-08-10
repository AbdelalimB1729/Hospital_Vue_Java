<template>
  <Layout>
    <div class="space-y-6">
      <!-- Header -->
      <div class="flex justify-between items-center">
        <h1 class="text-2xl font-semibold text-gray-900">Patients</h1>
        <button
          @click="showAddModal = true"
          class="btn-primary"
        >
          Add Patient
        </button>
      </div>

      <!-- Search and Filters -->
      <div class="bg-white p-4 rounded-lg shadow">
        <div class="flex gap-4">
          <div class="flex-1">
            <input
              v-model="searchQuery"
              type="text"
              placeholder="Search patients..."
              class="input-field"
            />
          </div>
          <button
            @click="fetchPatients"
            class="btn-secondary"
          >
            Search
          </button>
        </div>
      </div>

      <!-- Patients Table -->
      <div class="bg-white shadow overflow-hidden sm:rounded-md">
        <ul class="divide-y divide-gray-200">
          <li v-for="patient in filteredPatients" :key="patient.id" class="px-6 py-4">
            <div class="flex items-center justify-between">
              <div class="flex items-center">
                <div class="flex-shrink-0 h-10 w-10">
                  <div class="h-10 w-10 rounded-full bg-gray-300 flex items-center justify-center">
                    <span class="text-sm font-medium text-gray-700">
                      {{ patient.firstName.charAt(0) }}{{ patient.lastName.charAt(0) }}
                    </span>
                  </div>
                </div>
                <div class="ml-4">
                  <div class="text-sm font-medium text-gray-900">
                    {{ patient.firstName }} {{ patient.lastName }}
                  </div>
                  <div class="text-sm text-gray-500">
                    {{ patient.email }}
                  </div>
                  <div class="text-sm text-gray-500">
                    Age: {{ patient.age || 'N/A' }} | Gender: {{ patient.gender || 'N/A' }}
                  </div>
                </div>
              </div>
              <div class="flex space-x-2">
                <button
                  @click="viewPatient(patient)"
                  class="text-primary-600 hover:text-primary-900 text-sm font-medium"
                >
                  View
                </button>
                <button
                  @click="editPatient(patient)"
                  class="text-gray-600 hover:text-gray-900 text-sm font-medium"
                >
                  Edit
                </button>
                <button
                  @click="deletePatient(patient.id)"
                  class="text-red-600 hover:text-red-900 text-sm font-medium"
                >
                  Delete
                </button>
              </div>
            </div>
          </li>
        </ul>
      </div>

      <!-- Add/Edit Patient Modal -->
      <div v-if="showAddModal || showEditModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <h3 class="text-lg font-medium text-gray-900 mb-4">
              {{ showEditModal ? 'Edit Patient' : 'Add New Patient' }}
            </h3>
            <form @submit.prevent="showEditModal ? updatePatient() : createPatient()">
              <div class="space-y-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700">First Name</label>
                  <input
                    v-model="patientForm.firstName"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Last Name</label>
                  <input
                    v-model="patientForm.lastName"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Email</label>
                  <input
                    v-model="patientForm.email"
                    type="email"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Phone Number</label>
                  <input
                    v-model="patientForm.phoneNumber"
                    type="tel"
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Date of Birth</label>
                  <input
                    v-model="patientForm.dateOfBirth"
                    type="date"
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Gender</label>
                  <select v-model="patientForm.gender" class="input-field">
                    <option value="">Select Gender</option>
                    <option value="MALE">Male</option>
                    <option value="FEMALE">Female</option>
                    <option value="OTHER">Other</option>
                  </select>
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

      <!-- Patient Info Modal -->
      <div v-if="showInfoModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-10 mx-auto p-5 border w-11/12 max-w-2xl shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <div class="flex justify-between items-center mb-4">
              <h3 class="text-lg font-medium text-gray-900">
                Patient Information - {{ selectedPatient?.firstName }} {{ selectedPatient?.lastName }}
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
            
            <div v-if="selectedPatient" class="space-y-6">
              <div class="bg-blue-50 p-6 rounded-lg">
                <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div class="space-y-3">
                    <div class="flex items-center">
                      <div class="w-16 h-16 rounded-full bg-blue-300 flex items-center justify-center mr-4">
                        <span class="text-lg font-medium text-blue-700">
                          {{ selectedPatient.firstName.charAt(0) }}{{ selectedPatient.lastName.charAt(0) }}
                        </span>
                      </div>
                      <div>
                        <h4 class="text-xl font-semibold text-gray-900">
                          {{ selectedPatient.firstName }} {{ selectedPatient.lastName }}
                        </h4>
                        <p class="text-blue-600">Patient ID: {{ selectedPatient.id }}</p>
                      </div>
                    </div>
                  </div>
                  
                  <div class="space-y-3">
                    <div><span class="font-medium text-gray-700">Age:</span> {{ selectedPatient.age }} years</div>
                    <div><span class="font-medium text-gray-700">Gender:</span> {{ selectedPatient.gender }}</div>
                    <div><span class="font-medium text-gray-700">Date of Birth:</span> {{ selectedPatient.dateOfBirth }}</div>
                    <div><span class="font-medium text-gray-700">Status:</span> 
                      <span :class="selectedPatient.isActive ? 'text-green-600' : 'text-red-600'">
                        {{ selectedPatient.isActive ? 'Active' : 'Inactive' }}
                      </span>
                    </div>
                  </div>
                </div>
                
                <div class="mt-6 pt-6 border-t border-blue-200">
                  <h5 class="font-semibold text-gray-900 mb-3">Contact Information</h5>
                  <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div><span class="font-medium text-gray-700">Email:</span> {{ selectedPatient.email }}</div>
                    <div><span class="font-medium text-gray-700">Phone:</span> {{ selectedPatient.phoneNumber }}</div>
                    <div><span class="font-medium text-gray-700">Address:</span> {{ selectedPatient.address }}</div>
                  </div>
                </div>

                <div class="mt-6 pt-6 border-t border-blue-200">
                  <h5 class="font-semibold text-gray-900 mb-3">Emergency Contact</h5>
                  <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div><span class="font-medium text-gray-700">Name:</span> {{ selectedPatient.emergencyContact }}</div>
                    <div><span class="font-medium text-gray-700">Phone:</span> {{ selectedPatient.emergencyContactPhone }}</div>
                  </div>
                </div>

                <div class="mt-6 pt-6 border-t border-blue-200">
                  <h5 class="font-semibold text-gray-900 mb-3">Medical Information</h5>
                  <div class="space-y-3">
                    <div><span class="font-medium text-gray-700">Medical History:</span> {{ selectedPatient.medicalHistory }}</div>
                    <div><span class="font-medium text-gray-700">Allergies:</span> {{ selectedPatient.allergies }}</div>
                  </div>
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
import { usePatientsStore } from '../stores/patients'

export default {
  name: 'Patients',
  components: {
    Layout
  },
  setup() {
    const patientsStore = usePatientsStore()
    const patients = ref([])
    const searchQuery = ref('')
    const showAddModal = ref(false)
    const showEditModal = ref(false)
    const editingPatientId = ref(null)
    
    const patientForm = ref({
      firstName: '',
      lastName: '',
      email: '',
      phoneNumber: '',
      dateOfBirth: '',
      gender: ''
    })

    const filteredPatients = computed(() => {
      if (!searchQuery.value) return patients.value
      const query = searchQuery.value.toLowerCase()
      return patients.value.filter(patient => 
        patient.firstName.toLowerCase().includes(query) ||
        patient.lastName.toLowerCase().includes(query) ||
        patient.email.toLowerCase().includes(query)
      )
    })

    const fetchPatients = async () => {
      try {
        const data = await patientsStore.fetchPatients()
        patients.value = data
      } catch (error) {
        console.error('Error fetching patients:', error)
      }
    }

    const createPatient = async () => {
      try {
        const newPatient = await patientsStore.createPatient(patientForm.value)
        patients.value.push(newPatient)
        closeModal()
      } catch (error) {
        console.error('Error creating patient:', error)
        alert('Error creating patient')
      }
    }

    const updatePatient = async () => {
      try {
        const updatedPatient = await patientsStore.updatePatient(editingPatientId.value, patientForm.value)
        const index = patients.value.findIndex(p => p.id === editingPatientId.value)
        if (index !== -1) {
          patients.value[index] = updatedPatient
        }
        closeModal()
      } catch (error) {
        console.error('Error updating patient:', error)
        alert('Error updating patient')
      }
    }

    const deletePatient = async (id) => {
      if (!confirm('Are you sure you want to delete this patient?')) return
      
      try {
        await patientsStore.deletePatient(id)
        patients.value = patients.value.filter(p => p.id !== id)
      } catch (error) {
        console.error('Error deleting patient:', error)
        alert('Error deleting patient')
      }
    }

    const editPatient = (patient) => {
      editingPatientId.value = patient.id
      patientForm.value = { ...patient }
      showEditModal.value = true
    }

    const viewPatient = (patient) => {
      selectedPatient.value = patient
      showInfoModal.value = true
    }

    const closeModal = () => {
      showAddModal.value = false
      showEditModal.value = false
      editingPatientId.value = null
      patientForm.value = {
        firstName: '',
        lastName: '',
        email: '',
        phoneNumber: '',
        dateOfBirth: '',
        gender: ''
      }
    }

    const closeInfoModal = () => {
      showInfoModal.value = false
      selectedPatient.value = null
    }

    const selectedPatient = ref(null)
    const showInfoModal = ref(false)

    onMounted(() => {
      fetchPatients()
    })

    return {
      patients,
      searchQuery,
      showAddModal,
      showEditModal,
      patientForm,
      selectedPatient,
      showInfoModal,
      filteredPatients,
      fetchPatients,
      createPatient,
      updatePatient,
      deletePatient,
      editPatient,
      viewPatient,
      closeModal,
      closeInfoModal
    }
  }
}
</script>
