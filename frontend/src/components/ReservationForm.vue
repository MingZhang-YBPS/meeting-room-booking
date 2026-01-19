<script setup lang="ts">
import { ref } from 'vue';
import { createReservation, type ReservationRequest, type ReservationResponse } from '../api/reservations';

/**
 * ReservationForm Component
 * 
 * Provides a form for creating a meeting room reservation with start and end times.
 * Converts datetime-local input values to ISO 8601 format for API submission.
 * 
 * Validates Requirements: 2.1, 4.1
 */

/**
 * Component props
 */
const props = defineProps<{
  /**
   * ID of the room to reserve
   */
  roomId: number;
  
  /**
   * Name of the room to reserve
   */
  roomName: string;
  
  /**
   * User identifier making the reservation
   */
  userId: string;
}>();

/**
 * Events emitted by this component
 */
const emit = defineEmits<{
  success: [response: ReservationResponse];
  cancel: [];
}>();

/**
 * Reactive state for the reservation form
 * Uses datetime-local format for user input
 * Validates Requirements: 2.1
 */
const reservationForm = ref({
  startTime: '',
  endTime: ''
});

/**
 * Reactive state for error messages
 * Validates Requirements: 4.1
 */
const error = ref<string>('');

/**
 * Reactive state for loading indicator
 */
const loading = ref<boolean>(false);

/**
 * Handles the reservation form submission.
 * Converts datetime-local values to ISO 8601 format and calls the createReservation API.
 * 
 * Validates Requirements: 2.1, 4.1
 */
const handleSubmit = async (): Promise<void> => {
  try {
    error.value = '';
    loading.value = true;
    
    // Convert datetime-local values to ISO 8601 format without timezone conversion
    // datetime-local format: "2026-01-19T15:00"
    // We append ":00" for seconds to create a complete ISO format: "2026-01-19T15:00:00"
    const request: ReservationRequest = {
      roomId: props.roomId,
      userId: props.userId,
      startTime: reservationForm.value.startTime + ':00',
      endTime: reservationForm.value.endTime + ':00'
    };
    
    // Call API to create reservation
    const response = await createReservation(request);
    
    // Emit success event with reservation response
    emit('success', response);
  } catch (err: any) {
    // Display error message if API call fails
    error.value = err.response?.data?.message || 'Failed to create reservation. Please try again.';
    console.error('Error creating reservation:', err);
  } finally {
    loading.value = false;
  }
};

/**
 * Handles the cancel button click
 */
const handleCancel = (): void => {
  emit('cancel');
};
</script>

<template>
  <div class="reservation-form bg-white shadow-md rounded-lg p-6">
    <h3 class="text-xl font-bold text-gray-800 mb-4">Reserve {{ roomName }}</h3>
    
    <form @submit.prevent="handleSubmit" class="space-y-4">
      <!-- Start Time Input - Validates Requirements: 2.1 -->
      <div class="form-group">
        <label for="startTime" class="block text-sm font-medium text-gray-700 mb-2">
          Start Time <span class="text-red-500">*</span>
        </label>
        <input 
          id="startTime"
          v-model="reservationForm.startTime"
          type="datetime-local"
          required
          class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
        />
        <p class="mt-1 text-xs text-gray-500">Select the start date and time for your reservation</p>
      </div>
      
      <!-- End Time Input - Validates Requirements: 2.1 -->
      <div class="form-group">
        <label for="endTime" class="block text-sm font-medium text-gray-700 mb-2">
          End Time <span class="text-red-500">*</span>
        </label>
        <input 
          id="endTime"
          v-model="reservationForm.endTime"
          type="datetime-local"
          required
          class="w-full px-4 py-2 border border-gray-300 rounded-md focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition-colors"
        />
        <p class="mt-1 text-xs text-gray-500">Select the end date and time for your reservation</p>
      </div>
      
      <!-- Action Buttons -->
      <div class="flex space-x-3 pt-2">
        <button 
          type="submit"
          :disabled="loading"
          class="flex-1 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-400 text-white font-semibold py-2 px-4 rounded-md transition-colors focus:outline-none focus:ring-2 focus:ring-blue-500 focus:ring-offset-2"
        >
          <span v-if="loading" class="flex items-center justify-center">
            <svg class="animate-spin -ml-1 mr-3 h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
              <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
              <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            Creating...
          </span>
          <span v-else>Confirm Reservation</span>
        </button>
        
        <button 
          type="button"
          @click="handleCancel"
          :disabled="loading"
          class="flex-1 bg-gray-200 hover:bg-gray-300 disabled:bg-gray-100 text-gray-800 font-semibold py-2 px-4 rounded-md transition-colors focus:outline-none focus:ring-2 focus:ring-gray-400 focus:ring-offset-2"
        >
          Cancel
        </button>
      </div>
    </form>
    
    <!-- Error Message Display - Validates Requirements: 4.1 -->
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
