<script setup lang="ts">
import { ref } from 'vue';
import { filterRooms, type RoomFilterRequest, type MeetingRoomDTO } from '../api/reservations';

/**
 * MeetingRoomFilter Component
 * 
 * Provides a form for filtering meeting rooms based on combined capacity and equipment requirements.
 * All three fields (capacity, audio, video) must be provided - single-condition filtering is not supported.
 * 
 * Validates Requirements: 1.1, 1.2, 3.1
 */

/**
 * Event emitted when rooms are successfully filtered
 */
const emit = defineEmits<{
  filtered: [rooms: MeetingRoomDTO[]];
}>();

/**
 * Reactive state for the filter form
 * All fields are required - single-condition filtering is not supported
 * Validates Requirements: 1.1, 1.2
 */
const filterForm = ref<RoomFilterRequest>({
  requiredCapacity: 1,
  requiresAudio: false,
  requiresVideo: false
});

/**
 * Reactive state for error messages
 * Validates Requirements: 3.1
 */
const error = ref<string>('');

/**
 * Reactive state for loading indicator
 */
const loading = ref<boolean>(false);

/**
 * Handles the filter form submission.
 * Calls the filterRooms API with all three required fields and emits the results.
 * 
 * Validates Requirements: 1.1, 1.2, 3.1
 */
const handleFilter = async (): Promise<void> => {
  try {
    error.value = '';
    loading.value = true;
    
    // Call API with all three required fields (no optional filtering)
    const rooms = await filterRooms(filterForm.value);
    
    // Emit filtered event with results
    emit('filtered', rooms);
  } catch (err: any) {
    // Display error message if API call fails
    error.value = err.response?.data?.message || 'Failed to filter rooms. Please try again.';
    console.error('Error filtering rooms:', err);
  } finally {
    loading.value = false;
  }
};
</script>

<template>
  <div class="meeting-room-filter bg-white shadow-md rounded-lg p-6 mb-6">
    <h2 class="text-2xl font-bold text-gray-800 mb-4">Filter Meeting Rooms</h2>
    
    <form @submit.prevent="handleFilter" class="space-y-4">
      <!-- Capacity Input - Validates Requirements: 1.1, 1.2 -->
      <div class="form-group">
        <label for="capacity" class="block text-sm font-medium text-gray-700 mb-2">
          Number of Attendees <span class="text-red-500">*</span>
        </label>
        <input 
          id="capacity"
          v-model.number="filterForm.requiredCapacity"
          type="number"
          min="1"
          required
          class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
          placeholder="Enter minimum capacity"
        />
        <p class="mt-1 text-xs text-gray-500">Minimum number of people the room must accommodate</p>
      </div>
      
      <!-- Audio Equipment Checkbox - Validates Requirements: 1.1, 1.2 -->
      <div class="form-group">
        <label class="flex items-center space-x-3 cursor-pointer">
          <input 
            v-model="filterForm.requiresAudio"
            type="checkbox"
            class="w-5 h-5 text-blue-600 border-gray-300 rounded focus:ring-2 focus:ring-blue-500 transition-colors"
          />
          <span class="text-sm font-medium text-gray-700">Requires Audio Equipment</span>
        </label>
      </div>
      
      <!-- Video Equipment Checkbox - Validates Requirements: 1.1, 1.2 -->
      <div class="form-group">
        <label class="flex items-center space-x-3 cursor-pointer">
          <input 
            v-model="filterForm.requiresVideo"
            type="checkbox"
            class="w-5 h-5 text-blue-600 border-gray-300 rounded focus:ring-2 focus:ring-blue-500 transition-colors"
          />
          <span class="text-sm font-medium text-gray-700">Requires Video Equipment</span>
        </label>
      </div>
      
      <!-- Submit Button -->
      <div class="pt-2">
        <button 
          type="submit"
          :disabled="loading"
          class="w-full bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white font-semibold py-2 px-4 rounded-md transition-colors focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2"
        >
          <span v-if="loading" class="flex items-center justify-center">
            <svg class="animate-spin -ml-1 mr-3 h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            Searching...
          </span>
          <span v-else>Search Rooms</span>
        </button>
      </div>
    </form>
    
    <!-- Error Message Display - Validates Requirements: 3.1 -->
    <div v-if="error" class="mt-4 bg-red-50 border-l-4 border-red-500 p-4 rounded-md">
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
  </div>
</template>

<style scoped>
/* Using Tailwind CSS utility classes - no custom styles needed */
</style>
