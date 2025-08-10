<template>
  <Layout>
    <div class="space-y-6">
      <!-- Header -->
      <div class="flex justify-between items-center">
        <h1 class="text-2xl font-semibold text-gray-900">Appointments</h1>
        <button
          @click="showAddModal = true"
          class="btn-primary"
        >
          Schedule Appointment
        </button>
      </div>

      <!-- Search and Filters -->
      <div class="bg-white p-4 rounded-lg shadow">
        <div class="flex gap-4">
          <div class="flex-1">
            <input
              v-model="searchQuery"
              type="text"
              placeholder="Search appointments..."
              class="input-field"
            />
          </div>
          <button
            @click="fetchAppointments"
            class="btn-secondary"
          >
            Search
          </button>
        </div>
      </div>

      <!-- Appointments Table -->
      <div class="bg-white shadow overflow-hidden sm:rounded-md">
        <ul class="divide-y divide-gray-200">
          <li v-for="appointment in filteredAppointments" :key="appointment.id" class="px-6 py-4">
            <div class="flex items-center justify-between">
              <div class="flex items-center">
                <div class="flex-shrink-0 h-10 w-10">
                  <div class="h-10 w-10 rounded-full bg-green-300 flex items-center justify-center">
                    <svg class="w-5 h-5 text-green-700" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                      <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z"></path>
                    </svg>
                  </div>
                </div>
                <div class="ml-4">
                  <div class="text-sm font-medium text-gray-900">
                    {{ appointment.patient?.firstName }} {{ appointment.patient?.lastName }} with {{ appointment.doctor?.firstName }} {{ appointment.doctor?.lastName }}
                  </div>
                  <div class="text-sm text-gray-500">
                    {{ formatDate(appointment.appointmentDate) }} at {{ formatTime(appointment.appointmentDate) }}
                  </div>
                  <div class="text-sm text-gray-500">
                    {{ appointment.appointmentType }} | Status: {{ appointment.status }}
                  </div>
                </div>
              </div>
              <div class="flex space-x-2">
                <button
                  @click="viewAppointment(appointment)"
                  class="text-primary-600 hover:text-primary-900 text-sm font-medium"
                >
                  View
                </button>
                <button
                  @click="editAppointment(appointment)"
                  class="text-gray-600 hover:text-gray-900 text-sm font-medium"
                >
                  Edit
                </button>
                <button
                  @click="deleteAppointment(appointment.id)"
                  class="text-red-600 hover:text-red-900 text-sm font-medium"
                >
                  Cancel
                </button>
              </div>
            </div>
          </li>
        </ul>
      </div>

      <!-- Add/Edit Appointment Modal -->
      <div v-if="showAddModal || showEditModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <h3 class="text-lg font-medium text-gray-900 mb-4">
              {{ showEditModal ? 'Edit Appointment' : 'Schedule New Appointment' }}
            </h3>
            <form @submit.prevent="showEditModal ? updateAppointment() : createAppointment()">
              <div class="space-y-4">
                <div>
                  <label class="block text-sm font-medium text-gray-700">Patient</label>
                  <select
                    v-model="appointmentForm.patientId"
                    required
                    class="input-field"
                  >
                    <option value="">Select Patient</option>
                    <option
                      v-for="patient in patients"
                      :key="patient.id"
                      :value="patient.id"
                    >
                      {{ patient.firstName }} {{ patient.lastName }} ({{ patient.email }})
                    </option>
                  </select>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Doctor</label>
                  <select
                    v-model="appointmentForm.doctorId"
                    required
                    class="input-field"
                  >
                    <option value="">Select Doctor</option>
                    <option
                      v-for="doctor in doctors"
                      :key="doctor.id"
                      :value="doctor.id"
                    >
                      {{ doctor.firstName }} {{ doctor.lastName }} ({{ doctor.specialty }})
                    </option>
                  </select>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Date</label>
                  <input
                    v-model="appointmentForm.appointmentDate"
                    type="date"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Time</label>
                  <input
                    v-model="appointmentForm.appointmentTime"
                    type="time"
                    required
                    class="input-field"
                  />
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Type</label>
                  <select v-model="appointmentForm.type" class="input-field">
                    <option value="">Select Type</option>
                    <option value="CONSULTATION">Consultation</option>
                    <option value="FOLLOW_UP">Follow-up</option>
                    <option value="EMERGENCY">Emergency</option>
                    <option value="ROUTINE">Routine Checkup</option>
                  </select>
                </div>
                <div>
                  <label class="block text-sm font-medium text-gray-700">Notes</label>
                  <textarea
                    v-model="appointmentForm.notes"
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
                  {{ showEditModal ? 'Update' : 'Schedule' }}
                </button>
              </div>
            </form>
          </div>
        </div>
      </div>

      <!-- Info Modal -->
      <div v-if="showInfoModal" class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50">
        <div class="relative top-10 mx-auto p-5 border w-11/12 max-w-4xl shadow-lg rounded-md bg-white">
          <div class="mt-3">
            <div class="flex justify-between items-center mb-4">
              <h3 class="text-lg font-medium text-gray-900">
                {{ infoModalTitle }}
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
            
            <!-- Appointment Info -->
            <div v-if="selectedAppointment" class="space-y-6">
              <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                <!-- Appointment Details -->
                <div class="bg-gray-50 p-4 rounded-lg">
                  <h4 class="font-semibold text-gray-900 mb-3">Appointment Details</h4>
                  <div class="space-y-2 text-sm">
                    <div><span class="font-medium">Date:</span> {{ selectedAppointment.appointmentDate }}</div>
                    <div><span class="font-medium">Time:</span> {{ selectedAppointment.appointmentTime }}</div>
                    <div><span class="font-medium">Type:</span> {{ selectedAppointment.type }}</div>
                    <div><span class="font-medium">Status:</span> {{ selectedAppointment.status }}</div>
                    <div><span class="font-medium">Notes:</span> {{ selectedAppointment.notes || 'No notes' }}</div>
                  </div>
                </div>

                <!-- Patient Info -->
                <div v-if="selectedPatient" class="bg-blue-50 p-4 rounded-lg">
                  <h4 class="font-semibold text-gray-900 mb-3">Patient Information</h4>
                  <div class="space-y-2 text-sm">
                    <div><span class="font-medium">Name:</span> {{ selectedPatient.firstName }} {{ selectedPatient.lastName }}</div>
                    <div><span class="font-medium">Email:</span> {{ selectedPatient.email }}</div>
                    <div><span class="font-medium">Phone:</span> {{ selectedPatient.phoneNumber }}</div>
                    <div><span class="font-medium">Age:</span> {{ selectedPatient.age }}</div>
                    <div><span class="font-medium">Gender:</span> {{ selectedPatient.gender }}</div>
                    <div><span class="font-medium">Address:</span> {{ selectedPatient.address }}</div>
                    <div><span class="font-medium">Medical History:</span> {{ selectedPatient.medicalHistory }}</div>
                    <div><span class="font-medium">Allergies:</span> {{ selectedPatient.allergies }}</div>
                  </div>
                </div>

                <!-- Doctor Info -->
                <div v-if="selectedDoctor" class="bg-green-50 p-4 rounded-lg">
                  <h4 class="font-semibold text-gray-900 mb-3">Doctor Information</h4>
                  <div class="space-y-2 text-sm">
                    <div><span class="font-medium">Name:</span> {{ selectedDoctor.firstName }} {{ selectedDoctor.lastName }}</div>
                    <div><span class="font-medium">Email:</span> {{ selectedDoctor.email }}</div>
                    <div><span class="font-medium">Phone:</span> {{ selectedDoctor.phoneNumber }}</div>
                    <div><span class="font-medium">Specialization:</span> {{ selectedDoctor.specialization }}</div>
                    <div><span class="font-medium">Department:</span> {{ selectedDoctor.department }}</div>
                    <div><span class="font-medium">License:</span> {{ selectedDoctor.licenseNumber }}</div>
                    <div><span class="font-medium">Experience:</span> {{ selectedDoctor.experience }} years</div>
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
import { useAppointmentsStore } from '../stores/appointments'
import { useDoctorsStore } from '../stores/doctors'
import { usePatientsStore } from '../stores/patients'

export default {
  name: 'Appointments',
  components: {
    Layout
  },
  setup() {
    const appointmentsStore = useAppointmentsStore()
    const doctorsStore = useDoctorsStore()
    const patientsStore = usePatientsStore()
    
    const appointments = ref([])
    const doctors = ref([])
    const patients = ref([])
    const searchQuery = ref('')
    const showAddModal = ref(false)
    const showEditModal = ref(false)
    const showInfoModal = ref(false)
    const editingAppointmentId = ref(null)
    const selectedAppointment = ref(null)
    const selectedDoctor = ref(null)
    const selectedPatient = ref(null)
    
    const appointmentForm = ref({
      patientId: '',
      doctorId: '',
      appointmentDate: '',
      appointmentTime: '',
      type: '',
      notes: ''
    })

    const infoModalTitle = computed(() => {
      if (selectedAppointment.value) {
        const patientName = `${selectedAppointment.value.patient?.firstName} ${selectedAppointment.value.patient?.lastName}`
        const doctorName = `${selectedAppointment.value.doctor?.firstName} ${selectedAppointment.value.doctor?.lastName}`
        return `Appointment Details - ${patientName} with ${doctorName}`
      }
      return 'Information'
    })

    const filteredAppointments = computed(() => {
      if (!searchQuery.value) return appointments.value
      const query = searchQuery.value.toLowerCase()
      return appointments.value.filter(appointment => 
        `${appointment.patient?.firstName} ${appointment.patient?.lastName}`.toLowerCase().includes(query) ||
        `${appointment.doctor?.firstName} ${appointment.doctor?.lastName}`.toLowerCase().includes(query) ||
        appointment.appointmentType?.toLowerCase().includes(query)
      )
    })

    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleDateString()
    }

    const formatTime = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
    }

    const fetchAppointments = async () => {
      try {
        const data = await appointmentsStore.fetchAppointments()
        appointments.value = data
      } catch (error) {
        console.error('Error fetching appointments:', error)
      }
    }

    const fetchDoctors = async () => {
      try {
        const data = await doctorsStore.fetchDoctors()
        doctors.value = data
      } catch (error) {
        console.error('Error fetching doctors:', error)
      }
    }

    const fetchPatients = async () => {
      try {
        const data = await patientsStore.fetchPatients()
        patients.value = data
      } catch (error) {
        console.error('Error fetching patients:', error)
      }
    }

    const createAppointment = async () => {
      try {
        const newAppointment = await appointmentsStore.createAppointment(appointmentForm.value)
        appointments.value.push(newAppointment)
        closeModal()
      } catch (error) {
        console.error('Error creating appointment:', error)
        alert('Error creating appointment')
      }
    }

    const updateAppointment = async () => {
      try {
        // Get patient and doctor names for display
        const patient = patients.value.find(p => p.id === parseInt(appointmentForm.value.patientId))
        const doctor = doctors.value.find(d => d.id === parseInt(appointmentForm.value.doctorId))
        
        const appointmentData = {
          ...appointmentForm.value,
          patientName: patient ? `${patient.firstName} ${patient.lastName}` : '',
          doctorName: doctor ? `${doctor.firstName} ${doctor.lastName}` : ''
        }
        
        const updatedAppointment = await appointmentsStore.updateAppointment(editingAppointmentId.value, appointmentData)
        const index = appointments.value.findIndex(a => a.id === editingAppointmentId.value)
        if (index !== -1) {
          appointments.value[index] = updatedAppointment
        }
        closeModal()
      } catch (error) {
        console.error('Error updating appointment:', error)
        alert('Error updating appointment')
      }
    }

    const deleteAppointment = async (id) => {
      if (!confirm('Are you sure you want to cancel this appointment?')) return
      
      try {
        await appointmentsStore.deleteAppointment(id)
        appointments.value = appointments.value.filter(a => a.id !== id)
      } catch (error) {
        console.error('Error deleting appointment:', error)
        alert('Error deleting appointment')
      }
    }

    const editAppointment = (appointment) => {
      editingAppointmentId.value = appointment.id
      
      const appointmentDate = new Date(appointment.appointmentDate)
      const dateStr = appointmentDate.toISOString().split('T')[0]
      const timeStr = appointmentDate.toTimeString().slice(0, 5)
      
      appointmentForm.value = {
        patientId: appointment.patient?.id?.toString() || '',
        doctorId: appointment.doctor?.id?.toString() || '',
        appointmentDate: dateStr,
        appointmentTime: timeStr,
        type: appointment.appointmentType,
        notes: appointment.notes || ''
      }
      showEditModal.value = true
    }

    const viewAppointment = async (appointment) => {
      selectedAppointment.value = appointment
      selectedPatient.value = appointment.patient || null
      selectedDoctor.value = appointment.doctor || null
      showInfoModal.value = true
    }

    const closeModal = () => {
      showAddModal.value = false
      showEditModal.value = false
      editingAppointmentId.value = null
      appointmentForm.value = {
        patientId: '',
        doctorId: '',
        appointmentDate: '',
        appointmentTime: '',
        type: '',
        notes: ''
      }
    }

    const closeInfoModal = () => {
      showInfoModal.value = false
      selectedAppointment.value = null
      selectedPatient.value = null
      selectedDoctor.value = null
    }

    onMounted(() => {
      fetchAppointments()
      fetchDoctors()
      fetchPatients()
    })

    return {
      appointments,
      doctors,
      patients,
      searchQuery,
      showAddModal,
      showEditModal,
      showInfoModal,
      appointmentForm,
      selectedAppointment,
      selectedDoctor,
      selectedPatient,
      infoModalTitle,
      filteredAppointments,
      formatDate,
      formatTime,
      fetchAppointments,
      createAppointment,
      updateAppointment,
      deleteAppointment,
      editAppointment,
      viewAppointment,
      closeModal,
      closeInfoModal
    }
  }
}
</script>
