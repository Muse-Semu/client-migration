<template>
  <v-app theme="light">
    <!-- Modern Gradient App Bar -->
    <v-app-bar :elevation="2" class="bg-gradient-primary">
      <template v-slot:prepend>
        <v-icon icon="mdi-cloud-sync" size="large" class="ml-2"></v-icon>
      </template>
      <v-app-bar-title class="font-weight-bold tracking-wide">
        CLIENT MIGRATION <span class="text-caption font-weight-light">PRO</span>
      </v-app-bar-title>
      <v-spacer></v-spacer>
      <v-btn icon="mdi-theme-light-dark" @click="toggleTheme"></v-btn>
    </v-app-bar>

    <v-main class="bg-grey-lighten-4 fill-height">
      <v-container class="py-8">
        <!-- Hero Stats Section -->
        <v-row class="mb-6">
          <v-col cols="12" md="4">
            <v-card class="mx-auto" prepend-icon="mdi-account-group" title="Total Clients" :subtitle="totalClients + ' Registered'">
              <v-card-text class="text-h4 font-weight-bold text-primary">{{ totalClients }}</v-card-text>
            </v-card>
          </v-col>
          <v-col cols="12" md="4">
             <v-card class="mx-auto" prepend-icon="mdi-progress-clock" title="Pending Migration" :subtitle="legacyClients.length + ' Remaining'">
              <v-card-text class="text-h4 font-weight-bold text-orange-darken-2">{{ legacyClients.length }}</v-card-text>
            </v-card>
          </v-col>
          <v-col cols="12" md="4">
             <v-card class="mx-auto" prepend-icon="mdi-check-decagram" title="Migrated" :subtitle="newClients.length + ' Completed'">
              <v-card-text class="text-h4 font-weight-bold text-success">{{ newClients.length }}</v-card-text>
            </v-card>
          </v-col>
        </v-row>

        <v-row>
          <!-- Legacy Clients Panel -->
          <v-col cols="12" lg="7">
            <v-card elevation="4" class="rounded-lg h-100">
              <v-toolbar color="white" class="px-4 border-b">
                <v-icon icon="mdi-database-clock" color="orange" size="large" class="mr-3"></v-icon>
                <div>
                  <div class="text-h6 font-weight-bold text-grey-darken-3">Legacy System</div>
                  <div class="text-caption text-grey">Select clients to migrate</div>
                </div>
                <v-spacer></v-spacer>
                <v-btn
                  v-if="selected.length > 0"
                  color="primary"
                  variant="elevated"
                  prepend-icon="mdi-rocket-launch"
                  @click="migrateSelected"
                  :loading="batchMigrating"
                  class="animate-pulse"
                >
                  Migrate ({{ selected.length }})
                </v-btn>
                <v-btn icon="mdi-refresh" variant="text" @click="fetchAll" :disabled="loading" color="grey"></v-btn>
              </v-toolbar>

              <v-data-table
                v-model="selected"
                :headers="headers"
                :items="legacyClients"
                :loading="loading"
                show-select
                return-object
                hover
                class="elevation-0"
              >
                <template v-slot:item.name="{ item }">
                  <div class="py-2">
                    <div class="font-weight-medium">{{ item.name }}</div>
                    <div class="text-caption text-grey">{{ item.email }}</div>
                  </div>
                </template>
                <template v-slot:item.action="{ item }">
                  <v-btn
                    color="primary"
                    variant="tonal"
                    size="small"
                    icon="mdi-arrow-right"
                    @click="migrateClient(item)"
                    :loading="migratingId === item.id"
                    v-tooltip="'Migrate this client'"
                  >
                  </v-btn>
                </template>
              </v-data-table>
            </v-card>
          </v-col>

          <!-- Migrated Clients Panel -->
          <v-col cols="12" lg="5">
             <v-card elevation="4" class="rounded-lg h-100 bg-grey-lighten-5">
              <v-toolbar color="transparent" class="px-4 border-b">
                <v-icon icon="mdi-database-check" color="success" size="large" class="mr-3"></v-icon>
                <div>
                  <div class="text-h6 font-weight-bold text-grey-darken-3">New System</div>
                  <div class="text-caption text-grey">Live data from production</div>
                </div>
                <v-spacer></v-spacer>
                <v-chip color="success" variant="flat" size="small" class="font-weight-bold">LIVE</v-chip>
              </v-toolbar>

              <v-data-table
                :headers="migratedHeaders"
                :items="newClients"
                :loading="loading"
                class="bg-transparent"
              >
                 <template v-slot:item.name="{ item }">
                  <div class="py-2">
                    <div class="font-weight-medium">{{ item.name }}</div>
                  </div>
                </template>
                <template v-slot:item.status="{ item }">
                  <v-chip color="success" size="small" prepend-icon="mdi-check">Migrated</v-chip>
                </template>
              </v-data-table>
            </v-card>
          </v-col>
        </v-row>
      </v-container>

      <v-snackbar
        v-model="snackbar.show"
        :color="snackbar.color"
        location="bottom right"
        transition="slide-y-reverse-transition"
      >
        <div class="d-flex align-center">
          <v-icon :icon="snackbar.icon" class="mr-3"></v-icon>
          {{ snackbar.text }}
        </div>
      </v-snackbar>
    </v-main>
  </v-app>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useTheme } from 'vuetify'
import axios from 'axios'

const theme = useTheme()
const API_URL = 'http://localhost:8090/api'

// State
const legacyClients = ref([])
const newClients = ref([])
const selected = ref([])
const loading = ref(false)
const migratingId = ref(null)
const batchMigrating = ref(false)

const snackbar = ref({
  show: false,
  text: '',
  color: 'success',
  icon: 'mdi-check-circle'
})

// Computed
const totalClients = computed(() => legacyClients.value.length + newClients.value.length)

const headers = [
  { title: 'Client Info', key: 'name', align: 'start' },
  { title: 'ID', key: 'id', align: 'end' },
  { title: 'Action', key: 'action', align: 'center', sortable: false },
]

const migratedHeaders = [
  { title: 'Client Name', key: 'name', align: 'start' },
  { title: 'Status', key: 'status', align: 'end' },
]

// Methods
const toggleTheme = () => {
  theme.global.name.value = theme.global.current.value.dark ? 'light' : 'dark'
}

const showNotification = (text, type = 'success') => {
  snackbar.value = {
    show: true,
    text,
    color: type === 'success' ? 'green-darken-1' : 'red-darken-1',
    icon: type === 'success' ? 'mdi-check-circle' : 'mdi-alert-circle'
  }
}

const fetchAll = async () => {
  loading.value = true
  try {
    const [legacyRes, newRes] = await Promise.all([
      axios.get(`${API_URL}/legacy/clients`),
      axios.get(`${API_URL}/new/clients`)
    ])
    legacyClients.value = legacyRes.data
    newClients.value = newRes.data
  } catch (error) {
    showNotification('Connection Error: Is the backend running?', 'error')
  } finally {
    loading.value = false
  }
}

const migrateClient = async (client) => {
  migratingId.value = client.id
  try {
    await axios.post(`${API_URL}/migrate/${client.id}`)
    showNotification(`Successfully migrated ${client.name}`)
    await fetchAll()
  } catch (error) {
    showNotification('Migration failed', 'error')
  } finally {
    migratingId.value = null
  }
}

const migrateSelected = async () => {
  if (selected.value.length === 0) return
  
  batchMigrating.value = true
  const ids = selected.value.map(c => c.id)
  
  try {
    await axios.post(`${API_URL}/migrate/batch`, ids)
    showNotification(`Successfully migrated ${ids.length} clients!`)
    selected.value = [] // Clear selection
    await fetchAll()
  } catch (error) {
    showNotification('Batch migration failed', 'error')
  } finally {
    batchMigrating.value = false
  }
}

onMounted(() => {
  fetchAll()
})
</script>

<style scoped>
.bg-gradient-primary {
  background: linear-gradient(135deg, #6200EA 0%, #304FFE 100%);
  color: white;
}

.tracking-wide {
  letter-spacing: 1px;
}

.animate-pulse {
  animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: .85; }
}
</style>
