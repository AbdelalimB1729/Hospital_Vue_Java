<template>
  <Layout>
    <div class="space-y-6">
      <!-- Header -->
      <div class="flex justify-between items-center">
        <h1 class="text-2xl font-semibold text-gray-900">Departments</h1>
        <button
          @click="showAddModal = true"
          class="btn-primary"
        >
          Add Department
        </button>
      </div>

      <!-- Search and Filters -->
      <div class="bg-white p-4 rounded-lg shadow">
        <div class="flex gap-4">
          <div class="flex-1">
            <input
              v-model="searchQuery"
              type="text"
              placeholder="Search departments..."
              class="input-field"
            />
          </div>
          <button
            @click="fetchDepartments"
            class="btn-secondary"
          >
            Search
          </button>
        </div>
      </div>

      <!-- Departments Table -->
      <div class="bg-white shadow overflow-hidden sm:rounded-md">
        <ul class="divide-y divide-gray-200">
          <li v-for="department in filteredDepartments" :key="department.id" class="px-6 py-4">
            <div class="flex items-center justify-between">
              <div class="flex items-center">
                <div class="flex-shrink-0 h-10 w-10">
                  <div class="h-10 w-10 rounded-full bg-purple-300 flex items-center justify-center">
                    <svg class="w-5 h-5 text-purple-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"></path>
                    </svg>
                  </div>
                </div>
                <div class="ml-4">
                  <div class="text-sm font-medium text-gray-900">
                    {{ department.name }}
                  </div>
                  <div class="text-sm text-gray-500">
                    {{ department.description }}
                  </div>
                  <div class="text-sm text-gray-500">
                    Head: {{ department.headOfDepartment }} | {{ department.location }}
                  </div>
                </div>
              </div>
              <div class="flex space-x-2">
                <button
                  @click="viewDepartment(department)"
                  class="text-primary-600 hover:text-primary-900 text-sm font-medium"
                >
                  View
                </button>
                <button
                  @click="editDepartment(department)"
                  class="text-gray-600 hover:text-gray-900 text-sm font-medium"
                >
                  Edit
                </button>
                <button
                  @click="deleteDepartment(department.id)"
                  class="text-red-600 hover:text-red-900 text-sm font-medium"
                >
                  Delete
                </button>
              </div>
            </div>
          </li>
        </ul>
      </div>

      <!-- Add/Edit Department Modal -->
      <div v-if="showAddModal || showEditModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <h3 class="text-lg font-medium text-gray-900 mb-4">
              {{ showEditModal ? 'Edit Department' : 'Add New Department' }}
            </h3>
            <form @submit.prevent="showEditModal ? updateDepartment() : createDepartment()">
              <div class="space-y-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700">Department Name</label>
                  <input
                    v-model="departmentForm.name"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Description</label>
                  <textarea
                    v-model="departmentForm.description"
                    rows="3"
                    required
                    class="input-field"
                  ></textarea>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Head of Department</label>
                  <input
                    v-model="departmentForm.headOfDepartment"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Location</label>
                  <input
                    v-model="departmentForm.location"
                    type="text"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Phone Number</label>
                  <input
                    v-model="departmentForm.phoneNumber"
                    type="tel"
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

      <!-- Department Info Modal -->
      <div v-if="showInfoModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-10 mx-auto p-5 border w-11/12 max-w-2xl shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <div class="flex justify-between items-center mb-4">
              <h3 class="text-lg font-medium text-gray-900">
                Department Information - {{ selectedDepartment?.name }}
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
            
            <div v-if="selectedDepartment" class="space-y-6">
              <div class="bg-purple-50 p-6 rounded-lg">
                <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                  <div class="space-y-3">
                    <div class="flex items-center">
                      <div class="w-16 h-16 rounded-full bg-purple-300 flex items-center justify-center mr-4">
                        <svg class="w-8 h-8 text-purple-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4"></path>
                        </svg>
                      </div>
                      <div>
                        <h4 class="text-xl font-semibold text-gray-900">
                          {{ selectedDepartment.name }}
                        </h4>
                        <p class="text-purple-600">Department ID: {{ selectedDepartment.id }}</p>
                      </div>
                    </div>
                  </div>
                  
                  <div class="space-y-3">
                    <div><span class="font-medium text-gray-700">Head of Department:</span> {{ selectedDepartment.headOfDepartment }}</div>
                    <div><span class="font-medium text-gray-700">Location:</span> {{ selectedDepartment.location }}</div>
                    <div><span class="font-medium text-gray-700">Phone Number:</span> {{ selectedDepartment.phoneNumber }}</div>
                  </div>
                </div>
                
                <div class="mt-6 pt-6 border-t border-purple-200">
                  <h5 class="font-semibold text-gray-900 mb-3">Description</h5>
                  <p class="text-gray-700">{{ selectedDepartment.description }}</p>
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
import { useDepartmentsStore } from '../stores/departments'

export default {
  name: 'Departments',
  components: {
    Layout
  },
  setup() {
    const departmentsStore = useDepartmentsStore()
    const departments = ref([])
    const searchQuery = ref('')
    const showAddModal = ref(false)
    const showEditModal = ref(false)
    const editingDepartmentId = ref(null)
    
    const departmentForm = ref({
      name: '',
      description: '',
      headOfDepartment: '',
      location: '',
      phoneNumber: ''
    })

    const filteredDepartments = computed(() => {
      if (!searchQuery.value) return departments.value
      const query = searchQuery.value.toLowerCase()
      return departments.value.filter(department => 
        department.name.toLowerCase().includes(query) ||
        department.description.toLowerCase().includes(query) ||
        department.headOfDepartment.toLowerCase().includes(query)
      )
    })

    const fetchDepartments = async () => {
      try {
        const data = await departmentsStore.fetchDepartments()
        departments.value = data
      } catch (error) {
        console.error('Error fetching departments:', error)
      }
    }

    const createDepartment = async () => {
      try {
        const newDepartment = await departmentsStore.createDepartment(departmentForm.value)
        departments.value.push(newDepartment)
        closeModal()
      } catch (error) {
        console.error('Error creating department:', error)
        alert('Error creating department')
      }
    }

    const updateDepartment = async () => {
      try {
        const updatedDepartment = await departmentsStore.updateDepartment(editingDepartmentId.value, departmentForm.value)
        const index = departments.value.findIndex(d => d.id === editingDepartmentId.value)
        if (index !== -1) {
          departments.value[index] = updatedDepartment
        }
        closeModal()
      } catch (error) {
        console.error('Error updating department:', error)
        alert('Error updating department')
      }
    }

    const deleteDepartment = async (id) => {
      if (!confirm('Are you sure you want to delete this department?')) return
      
      try {
        await departmentsStore.deleteDepartment(id)
        departments.value = departments.value.filter(d => d.id !== id)
      } catch (error) {
        console.error('Error deleting department:', error)
        alert('Error deleting department')
      }
    }

    const editDepartment = (department) => {
      editingDepartmentId.value = department.id
      departmentForm.value = { ...department }
      showEditModal.value = true
    }

    const viewDepartment = (department) => {
      selectedDepartment.value = department
      showInfoModal.value = true
    }

    const closeModal = () => {
      showAddModal.value = false
      showEditModal.value = false
      editingDepartmentId.value = null
      departmentForm.value = {
        name: '',
        description: '',
        headOfDepartment: '',
        location: '',
        phoneNumber: ''
      }
    }

    const closeInfoModal = () => {
      showInfoModal.value = false
      selectedDepartment.value = null
    }

    const showInfoModal = ref(false)
    const selectedDepartment = ref(null)

    onMounted(() => {
      fetchDepartments()
    })

    return {
      departments,
      searchQuery,
      showAddModal,
      showEditModal,
      departmentForm,
      filteredDepartments,
      fetchDepartments,
      createDepartment,
      updateDepartment,
      deleteDepartment,
      editDepartment,
      viewDepartment,
      closeModal,
      showInfoModal,
      selectedDepartment,
      closeInfoModal
    }
  }
}
</script>
