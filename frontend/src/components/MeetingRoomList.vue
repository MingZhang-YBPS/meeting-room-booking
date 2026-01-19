<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { roomsApi, type MeetingRoom } from '../api/rooms';

/**
 * MeetingRoomList Component
 * 
 * Displays a list of all meeting rooms with their attributes including
 * room number, audio/video equipment availability, and capacity.
 * 
 * Validates Requirements: 1.1, 1.5, 6.4, 6.5, 7.1
 */

/**
 * Reactive state for the list of meeting rooms
 * Validates Requirements: 1.1, 1.5
 */
const rooms = ref<MeetingRoom[]>([]);

/**
 * Reactive state for loading indicator
 * Validates Requirements: 6.4
 */
const loading = ref<boolean>(false);

/**
 * Reactive state for error messages
 * Validates Requirements: 6.5, 7.1
 */
const error = ref<string | null>(null);

/**
 * Fetches all meeting rooms from the backend API.
 * Handles loading state and error conditions gracefully.
 * 
 * Validates Requirements: 1.1, 6.4, 6.5, 7.1
 */
const fetchRooms = async (): Promise<void> => {
  loading.value = true;
  error.value = null;
  
  try {
    rooms.value = await roomsApi.getAllRooms();
  } catch (err) {
    // User-friendly error message for connection/API issues
    error.value = 'Failed to load meeting rooms. Please try again later.';
    
    // Log detailed error for debugging (Requirement 7.2)
    console.error('Error fetching rooms:', err);
  } finally {
    // Ensure loading state is cleared regardless of success or failure
    loading.value = false;
  }
};

/**
 * Fetch rooms when component is mounted
 * Validates Requirements: 1.1
 */
onMounted(() => {
  fetchRooms();
});
</script>

<template>
  <div class="meeting-room-list container mx-auto px-4 py-8">
    <h1 class="text-3xl font-bold text-gray-800 mb-6">Meeting Rooms</h1>
    
    <!-- Loading State - Validates Requirements: 6.4 -->
    <div v-if="loading" class="flex justify-center items-center py-12">
      <div class="animate-spin rounded-full h-12 w-12 border-b-2 border-blue-600"></div>
      <span class="ml-3 text-gray-600">Loading meeting rooms...</span>
    </div>
    
    <!-- Error State - Validates Requirements: 6.5, 7.1, 7.4 -->
    <div v-else-if="error" class="bg-red-50 border-l-4 border-red-500 p-4 mb-6 rounded-md">
      <div class="flex items-center">
        <div class="flex-shrink-0">
          <svg class="h-5 w-5 text-red-500" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
            <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zM8.707 7.293a1 1 0 00-1.414 1.414L8.586 10l-1.293 1.293a1 1 0 101.414 1.414L10 11.414l1.293 1.293a1 1 0 001.414-1.414L11.414 10l1.293-1.293a1 1 0 00-1.414-1.414L10 8.586 8.707 7.293z" clip-rule="evenodd" />
          </svg>
        </div>
        <div class="ml-3">
          <p class="text-sm text-red-700">{{ error }}</p>
        </div>
      </div>
    </div>
    
    <!-- Meeting Rooms Table - Validates Requirements: 1.2, 1.3, 1.4, 1.5, 6.1, 6.2, 6.3 -->
    <div v-else class="bg-white shadow-md rounded-lg overflow-hidden">
      <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
          <thead class="bg-gray-50">
            <tr>
              <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Room Number
              </th>
              <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Audio/Video Equipment
              </th>
              <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">
                Capacity
              </th>
            </tr>
          </thead>
          <tbody class="bg-white divide-y divide-gray-200">
            <!-- Validates Requirements: 1.2, 1.3, 1.4 -->
            <tr v-for="room in rooms" :key="room.roomNumber" class="hover:bg-gray-50 transition-colors">
              <!-- Room Number - Validates Requirement: 1.2 -->
              <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">
                {{ room.roomNumber }}
              </td>
              
              <!-- Audio/Video Equipment Status - Validates Requirements: 1.3, 6.2 -->
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                <div class="flex items-center space-x-2">
                  <!-- Audio Equipment -->
                  <span v-if="room.hasAudio" class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                    <svg class="w-4 h-4 mr-1" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                      <path fill-rule="evenodd" d="M9.383 3.076A1 1 0 0110 4v12a1 1 0 01-1.707.707L4.586 13H2a1 1 0 01-1-1V8a1 1 0 011-1h2.586l3.707-3.707a1 1 0 011.09-.217zM14.657 2.929a1 1 0 011.414 0A9.972 9.972 0 0119 10a9.972 9.972 0 01-2.929 7.071 1 1 0 01-1.414-1.414A7.971 7.971 0 0017 10c0-2.21-.894-4.208-2.343-5.657a1 1 0 010-1.414zm-2.829 2.828a1 1 0 011.415 0A5.983 5.983 0 0115 10a5.984 5.984 0 01-1.757 4.243 1 1 0 01-1.415-1.415A3.984 3.984 0 0013 10a3.983 3.983 0 00-1.172-2.828 1 1 0 010-1.415z" clip-rule="evenodd" />
                    </svg>
                    Audio
                  </span>
                  <span v-else class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-600">
                    No Audio
                  </span>
                  
                  <!-- Video Equipment -->
                  <span v-if="room.hasVideo" class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800">
                    <svg class="w-4 h-4 mr-1" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                      <path d="M2 6a2 2 0 012-2h6a2 2 0 012 2v8a2 2 0 01-2 2H4a2 2 0 01-2-2V6zM14.553 7.106A1 1 0 0014 8v4a1 1 0 00.553.894l2 1A1 1 0 0018 13V7a1 1 0 00-1.447-.894l-2 1z" />
                    </svg>
                    Video
                  </span>
                  <span v-else class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-600">
                    No Video
                  </span>
                </div>
              </td>
              
              <!-- Capacity - Validates Requirements: 1.4, 6.3 -->
              <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-700">
                {{ room.capacity }} people
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      
      <!-- Empty State - Validates Requirement: 1.5 -->
      <div v-if="rooms.length === 0" class="text-center py-12">
        <svg class="mx-auto h-12 w-12 text-gray-400" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
        </svg>
        <h3 class="mt-2 text-sm font-medium text-gray-900">No meeting rooms</h3>
        <p class="mt-1 text-sm text-gray-500">No meeting rooms are currently available.</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Using Tailwind CSS utility classes - no custom styles needed */
</style>
