<template>
  <Layout>
    <div class="space-y-6">
      <!-- Header -->
      <div class="flex justify-between items-center">
        <h1 class="text-2xl font-semibold text-gray-900">Doctors</h1>
        <button
          @click="showAddModal = true"
          class="btn-primary"
        >
          Add Doctor
        </button>
      </div>

      <!-- Search and Filters -->
      <div class="bg-white p-4 rounded-lg shadow">
        <div class="flex gap-4">
          <div class="flex-1">
            <input
              v-model="searchQuery"
              type="text"
              placeholder="Search doctors..."
              class="input-field"
            />
          </div>
          <button
            @click="fetchDoctors"
            class="btn-secondary"
          >
            Search
          </button>
        </div>
      </div>

      <!-- Doctors Table -->
      <div class="bg-white shadow overflow-hidden sm:rounded-md">
        <ul class="divide-y divide-gray-200">
          <li v-for="doctor in filteredDoctors" :key="doctor.id" class="px-6 py-4">
            <div class="flex items-center justify-between">
              <div class="flex items-center">
                <div class="flex-shrink-0 h-10 w-10">
                  <div class="h-10 w-10 rounded-full bg-blue-300 flex items-center justify-center">
                    <span class="text-sm font-medium text-blue-700">
                      {{ doctor.firstName.charAt(0) }}{{ doctor.lastName.charAt(0) }}
                    </span>
                  </div>
                </div>
                <div class="ml-4">
                  <div class="text-sm font-medium text-gray-900">
                    {{ doctor.firstName }} {{ doctor.lastName }}
                  </div>
                  <div class="text-sm text-gray-500">
                    {{ doctor.email }}
                  </div>
                  <div class="text-sm text-gray-500">
                    {{ doctor.specialization }} | {{ doctor.department }}
                  </div>
                </div>
              </div>
              <div class="flex space-x-2">
                <button
                  @click="viewDoctor(doctor)"
                  class="text-primary-600 hover:text-primary-900 text-sm font-medium"
                >
                  View
                </button>
                <button
                  @click="editDoctor(doctor)"
                  class="text-gray-600 hover:text-gray-900 text-sm font-medium"
                >
                  Edit
                </button>
                <button
                  @click="deleteDoctor(doctor.id)"
                  class="text-red-600 hover:text-red-900 text-sm font-medium"
                >
                  Delete
                </button>
              </div>
            </div>
          </li>
        </ul>
      </div>

      <!-- Add/Edit Doctor Modal -->
      <div v-if="showAddModal || showEditModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <h3 class="text-lg font-medium text-gray-900 mb-4">
              {{ showEditModal ? 'Edit Doctor' : 'Add New Doctor' }}
            </h3>
            <form @submit.prevent="showEditModal ? updateDoctor() : createDoctor()">
              <div class="space-y-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700">First Name</label>
                  <input
                    v-model="doctorForm.firstName"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Last Name</label>
                  <input
                    v-model="doctorForm.lastName"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Email</label>
                  <input
                    v-model="doctorForm.email"
                    type="email"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Phone Number</label>
                  <input
                    v-model="doctorForm.phoneNumber"
                    type="tel"
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Specialization</label>
                  <input
                    v-model="doctorForm.specialization"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Department</label>
                  <select
                    v-model="doctorForm.departmentId"
                    required
                    class="input-field"
                  >
                    <option value="">Select Department</option>
                    <option
                      v-for="department in departments"
                      :key="department.id"
                      :value="department.id"
                    >
                      {{ department.name }}
                    </option>
                  </select>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">License Number</label>
                  <input
                    v-model="doctorForm.licenseNumber"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Experience (years)</label>
                  <input
                    v-model="doctorForm.experience"
                    type="number"
                    min="0"
                    class="input-field"
                  />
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

      <!-- Doctor Info Modal -->
      <div v-if="showInfoModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-10 mx-auto p-5 border w-11/12 max-w-2xl shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <div class="flex justify-between items-center mb-4">
              <h3 class="text-lg font-medium text-gray-900">
                Doctor Information - {{ selectedDoctor?.firstName }} {{ selectedDoctor?.lastName }}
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
            
            <div v-if="selectedDoctor" class="space-y-6">
              <div class="bg-green-50 p-6 rounded-lg">
                <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div class="space-y-3">
                    <div class="flex items-center">
                      <div class="w-16 h-16 rounded-full bg-green-300 flex items-center justify-center mr-4">
                        <span class="text-lg font-medium text-green-700">
                          {{ selectedDoctor.firstName.charAt(0) }}{{ selectedDoctor.lastName.charAt(0) }}
                        </span>
                      </div>
                      <div>
                        <h4 class="text-xl font-semibold text-gray-900">
                          {{ selectedDoctor.firstName }} {{ selectedDoctor.lastName }}
                        </h4>
                        <p class="text-green-600 font-medium">{{ selectedDoctor.specialization }}</p>
                      </div>
                    </div>
                  </div>
                  
                  <div class="space-y-3">
                    <div><span class="font-medium text-gray-700">Department:</span> {{ selectedDoctor.department }}</div>
                    <div><span class="font-medium text-gray-700">License Number:</span> {{ selectedDoctor.licenseNumber }}</div>
                    <div><span class="font-medium text-gray-700">Experience:</span> {{ selectedDoctor.experience }} years</div>
                    <div><span class="font-medium text-gray-700">Status:</span> 
                      <span :class="selectedDoctor.isActive ? 'text-green-600' : 'text-red-600'">
                        {{ selectedDoctor.isActive ? 'Active' : 'Inactive' }}
                      </span>
                    </div>
                  </div>
                </div>
                
                <div class="mt-6 pt-6 border-t border-green-200">
                  <h5 class="font-semibold text-gray-900 mb-3">Contact Information</h5>
                  <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div><span class="font-medium text-gray-700">Email:</span> {{ selectedDoctor.email }}</div>
                    <div><span class="font-medium text-gray-700">Phone:</span> {{ selectedDoctor.phoneNumber }}</div>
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
import { useDoctorsStore } from '../stores/doctors'
import { useDepartmentsStore } from '../stores/departments'

export default {
  name: 'Doctors',
  components: {
    Layout
  },
  setup() {
    const doctorsStore = useDoctorsStore()
    const doctors = ref([])
    const searchQuery = ref('')
    const showAddModal = ref(false)
    const showEditModal = ref(false)
    const editingDoctorId = ref(null)
    
    const departmentsStore = useDepartmentsStore()
    const departments = ref([])
    
    const doctorForm = ref({
      firstName: '',
      lastName: '',
      email: '',
      phoneNumber: '',
      specialization: '',
      departmentId: '',
      licenseNumber: '',
      experience: ''
    })

    const filteredDoctors = computed(() => {
      if (!searchQuery.value) return doctors.value
      const query = searchQuery.value.toLowerCase()
      return doctors.value.filter(doctor => 
        doctor.firstName.toLowerCase().includes(query) ||
        doctor.lastName.toLowerCase().includes(query) ||
        doctor.email.toLowerCase().includes(query) ||
        doctor.specialization.toLowerCase().includes(query)
      )
    })

    const fetchDoctors = async () => {
      try {
        const data = await doctorsStore.fetchDoctors()
        doctors.value = data
      } catch (error) {
        console.error('Error fetching doctors:', error)
      }
    }

    const createDoctor = async () => {
      try {
        const newDoctor = await doctorsStore.createDoctor(doctorForm.value)
        doctors.value.push(newDoctor)
        closeModal()
      } catch (error) {
        console.error('Error creating doctor:', error)
        alert('Error creating doctor')
      }
    }

    const updateDoctor = async () => {
      try {
        const updatedDoctor = await doctorsStore.updateDoctor(editingDoctorId.value, doctorForm.value)
        const index = doctors.value.findIndex(d => d.id === editingDoctorId.value)
        if (index !== -1) {
          doctors.value[index] = updatedDoctor
        }
        closeModal()
      } catch (error) {
        console.error('Error updating doctor:', error)
        alert('Error updating doctor')
      }
    }

    const deleteDoctor = async (id) => {
      if (!confirm('Are you sure you want to delete this doctor?')) return
      
      try {
        await doctorsStore.deleteDoctor(id)
        doctors.value = doctors.value.filter(d => d.id !== id)
      } catch (error) {
        console.error('Error deleting doctor:', error)
        alert('Error deleting doctor')
      }
    }

    const editDoctor = (doctor) => {
      editingDoctorId.value = doctor.id
      doctorForm.value = { 
        ...doctor,
        departmentId: doctor.department?.id || '',
        specialization: doctor.specialty || doctor.specialization
      }
      showEditModal.value = true
    }

    const viewDoctor = (doctor) => {
      selectedDoctor.value = doctor
      showInfoModal.value = true
    }

    const closeModal = () => {
      showAddModal.value = false
      showEditModal.value = false
      editingDoctorId.value = null
      doctorForm.value = {
        firstName: '',
        lastName: '',
        email: '',
        phoneNumber: '',
        specialization: '',
        departmentId: '',
        licenseNumber: '',
        experience: ''
      }
    }

    const closeInfoModal = () => {
      showInfoModal.value = false
      selectedDoctor.value = null
    }

    const selectedDoctor = ref(null)
    const showInfoModal = ref(false)

    const fetchDepartments = async () => {
      try {
        const data = await departmentsStore.fetchDepartments()
        departments.value = data
      } catch (error) {
        console.error('Error fetching departments:', error)
      }
    }

    onMounted(() => {
      fetchDoctors()
      fetchDepartments()
    })

    return {
      doctors,
      departments,
      searchQuery,
      showAddModal,
      showEditModal,
      doctorForm,
      filteredDoctors,
      fetchDoctors,
      createDoctor,
      updateDoctor,
      deleteDoctor,
      editDoctor,
      viewDoctor,
      closeModal,
      selectedDoctor,
      showInfoModal,
      closeInfoModal
    }
  }
}
</script>
