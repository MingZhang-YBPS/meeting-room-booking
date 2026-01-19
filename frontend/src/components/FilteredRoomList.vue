<script setup lang="ts">
import type { MeetingRoomDTO } from '../api/reservations';

/**
 * FilteredRoomList Component
 * 
 * Displays filtered meeting room results with room details and reservation options.
 * Shows room name, capacity, equipment indicators, and a reserve button for each room.
 * Displays "No rooms available" message when the rooms array is empty.
 * 
 * Validates Requirements: 3.1, 3.2
 */

/**
 * Component props
 */
const props = defineProps<{
  /**
   * Array of filtered meeting rooms to display
   * Validates Requirements: 3.1
   */
  rooms: MeetingRoomDTO[];
}>();

/**
 * Events emitted by this component
 */
const emit = defineEmits<{
  reserve: [room: MeetingRoomDTO];
}>();

/**
 * Handles the reserve button click for a specific room
 * Emits the 'reserve' event with the selected room
 * 
 * Validates Requirements: 3.2
 */
const handleReserve = (room: MeetingRoomDTO): void => {
  emit('reserve', room);
};
</script>

<template>
  <div class="filtered-room-list">
    <!-- Room Results - Validates Requirements: 3.1, 3.2 -->
    <div v-if="rooms.length > 0" class="bg-white shadow-md rounded-lg overflow-hidden">
      <div class="px-6 py-4 bg-gray-50 border-b border-gray-200">
        <h3 class="text-lg font-semibold text-gray-800">
          Available Rooms ({{ rooms.length }})
        </h3>
      </div>
      
      <div class="divide-y divide-gray-200">
        <div 
          v-for="room in rooms" 
          :key="room.id"
          class="px-6 py-4 hover:bg-gray-50 transition-colors"
        >
          <div class="flex items-center justify-between">
            <div class="flex-1">
              <!-- Room Name - Validates Requirement: 3.1 -->
              <h4 class="text-lg font-semibold text-gray-900 mb-2">
                {{ room.name }}
              </h4>
              
              <div class="flex flex-wrap gap-4 text-sm">
                <!-- Capacity - Validates Requirement: 3.1 -->
                <div class="flex items-center text-gray-700">
                  <svg class="w-5 h-5 mr-2 text-gray-500" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                    <path d="M9 6a3 3 0 11-6 0 3 3 0 016 0zM17 6a3 3 0 11-6 0 3 3 0 016 0zM12.93 17c.046-.327.07-.66.07-1a6.97 6.97 0 00-1.5-4.33A5 5 0 0119 16v1h-6.07zM6 11a5 5 0 015 5v1H1v-1a5 5 0 015-5z" />
                  </svg>
                  <span class="font-medium">Capacity:</span>
                  <span class="ml-1">{{ room.capacity }} people</span>
                </div>
                
                <!-- Equipment Indicators - Validates Requirement: 3.1 -->
                <div class="flex items-center space-x-3">
                  <!-- Audio Equipment -->
                  <span 
                    v-if="room.hasAudio" 
                    class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800"
                  >
                    <svg class="w-4 h-4 mr-1" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                      <path fill-rule="evenodd" d="M9.383 3.076A1 1 0 0110 4v12a1 1 0 01-1.707.707L4.586 13H2a1 1 0 01-1-1V8a1 1 0 011-1h2.586l3.707-3.707a1 1 0 011.09-.217zM14.657 2.929a1 1 0 011.414 0A9.972 9.972 0 0119 10a9.972 9.972 0 01-2.929 7.071 1 1 0 01-1.414-1.414A7.971 7.971 0 0017 10c0-2.21-.894-4.208-2.343-5.657a1 1 0 010-1.414zm-2.829 2.828a1 1 0 011.415 0A5.983 5.983 0 0115 10a5.984 5.984 0 01-1.757 4.243 1 1 0 01-1.415-1.415A3.984 3.984 0 0013 10a3.983 3.983 0 00-1.172-2.828 1 1 0 010-1.415z" clip-rule="evenodd" />
                    </svg>
                    Audio
                  </span>
                  <span 
                    v-else 
                    class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-600"
                  >
                    No Audio
                  </span>
                  
                  <!-- Video Equipment -->
                  <span 
                    v-if="room.hasVideo" 
                    class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800"
                  >
                    <svg class="w-4 h-4 mr-1" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                      <path d="M2 6a2 2 0 012-2h6a2 2 0 012 2v8a2 2 0 01-2 2H4a2 2 0 01-2-2V6zM14.553 7.106A1 1 0 0014 8v4a1 1 0 00.553.894l2 1A1 1 0 0018 13V7a1 1 0 00-1.447-.894l-2 1z" />
                    </svg>
                    Video
                  </span>
                  <span 
                    v-else 
                    class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-600"
                  >
                    No Video
                  </span>
                </div>
              </div>
            </div>
            
            <!-- Reserve Button - Validates Requirement: 3.2 -->
            <div class="ml-4">
              <button
                @click="handleReserve(room)"
                class="bg-blue-600 hover:bg-blue-700 text-white font-semibold py-2 px-6 rounded-md transition-colors focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2"
              >
                Reserve
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- Empty State - Validates Requirement: 3.2 -->
    <div v-else class="bg-white shadow-md rounded-lg p-12">
      <div class="text-center">
        <svg class="mx-auto h-16 w-16 text-gray-400" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 21V5a2 2 0 00-2-2H7a2 2 0 00-2 2v16m14 0h2m-2 0h-5m-9 0H3m2 0h5M9 7h1m-1 4h1m4-4h1m-1 4h1m-5 10v-5a1 1 0 011-1h2a1 1 0 011 1v5m-4 0h4" />
        </svg>
        <h3 class="mt-4 text-lg font-medium text-gray-900">No rooms available</h3>
        <p class="mt-2 text-sm text-gray-500">
          No meeting rooms match your filter criteria. Try adjusting your requirements.
        </p>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* Using Tailwind CSS utility classes - no custom styles needed */
</style>
