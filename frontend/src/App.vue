<script setup lang="ts">
import { ref } from 'vue';
import MeetingRoomList from './components/MeetingRoomList.vue';
import MeetingRoomFilter from './components/MeetingRoomFilter.vue';
import FilteredRoomList from './components/FilteredRoomList.vue';
import ReservationForm from './components/ReservationForm.vue';
import type { MeetingRoomDTO, ReservationResponse } from './api/reservations';

/**
 * App.vue - Root Application Component
 * 
 * Main entry point for the Meeting Room Reservation System frontend.
 * Provides the application layout and navigation between:
 * - Meeting Room Display (view all rooms)
 * - Meeting Room Reservation (filter and reserve rooms)
 * 
 * Validates Requirements: 1.1, 1.5, 2.1, 4.1
 */

/**
 * Current view state: 'display' or 'reservation'
 */
const currentView = ref<'display' | 'reservation'>('display');

/**
 * Filtered rooms from the search
 * Validates Requirements: 1.1
 */
const filteredRooms = ref<MeetingRoomDTO[]>([]);

/**
 * Selected room for reservation
 * Validates Requirements: 2.1
 */
const selectedRoom = ref<MeetingRoomDTO | null>(null);

/**
 * Confirmation message after successful reservation
 * Validates Requirements: 4.1
 */
const confirmationMessage = ref<string>('');

/**
 * Mock user ID (in a real application, this would come from authentication)
 */
const userId = ref<string>('user123');

/**
 * Handles the filtered event from MeetingRoomFilter component
 * Validates Requirements: 1.1
 */
const handleFiltered = (rooms: MeetingRoomDTO[]): void => {
  filteredRooms.value = rooms;
  selectedRoom.value = null;
  confirmationMessage.value = '';
};

/**
 * Handles the reserve event from FilteredRoomList component
 * Validates Requirements: 2.1
 */
const handleReserve = (room: MeetingRoomDTO): void => {
  selectedRoom.value = room;
  confirmationMessage.value = '';
};

/**
 * Handles the success event from ReservationForm component
 * Validates Requirements: 4.1
 */
const handleReservationSuccess = (response: ReservationResponse): void => {
  confirmationMessage.value = `Reservation confirmed! Room "${response.roomName}" has been reserved from ${formatDateTime(response.startTime)} to ${formatDateTime(response.endTime)}. Reservation ID: ${response.reservationId}`;
  selectedRoom.value = null;
};

/**
 * Handles the cancel event from ReservationForm component
 */
const handleReservationCancel = (): void => {
  selectedRoom.value = null;
};

/**
 * Switches to the reservation view
 */
const showReservationView = (): void => {
  currentView.value = 'reservation';
  filteredRooms.value = [];
  selectedRoom.value = null;
  confirmationMessage.value = '';
};

/**
 * Switches to the display view
 */
const showDisplayView = (): void => {
  currentView.value = 'display';
  filteredRooms.value = [];
  selectedRoom.value = null;
  confirmationMessage.value = '';
};

/**
 * Formats a date-time string for display
 */
const formatDateTime = (dateTimeStr: string): string => {
  const date = new Date(dateTimeStr);
  return date.toLocaleString('en-US', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  });
};
</script>

<template>
  <div id="app" class="min-h-screen bg-gray-100">
    <!-- Application Header -->
    <header class="bg-white shadow-sm">
      <div class="container mx-auto px-4 py-4">
        <div class="flex items-center justify-between">
          <h1 class="text-2xl font-bold text-gray-900">Meeting Room Reservation System</h1>
          
          <!-- Navigation Menu - Validates Requirements: 1.1, 2.1 -->
          <nav class="flex space-x-4">
            <button
              @click="showDisplayView"
              :class="[
                'px-4 py-2 rounded-md font-medium transition-colors',
                currentView === 'display'
                  ? 'bg-blue-600 text-white'
                  : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
              ]"
            >
              View All Rooms
            </button>
            <button
              @click="showReservationView"
              :class="[
                'px-4 py-2 rounded-md font-medium transition-colors',
                currentView === 'reservation'
                  ? 'bg-blue-600 text-white'
                  : 'bg-gray-200 text-gray-700 hover:bg-gray-300'
              ]"
            >
              Reserve a Room
            </button>
          </nav>
        </div>
      </div>
    </header>

    <!-- Main Content Area -->
    <main class="container mx-auto px-4 py-8">
      <!-- Display View - Shows all meeting rooms -->
      <div v-if="currentView === 'display'">
        <MeetingRoomList />
      </div>

      <!-- Reservation View - Filter, select, and reserve rooms -->
      <div v-else-if="currentView === 'reservation'">
        <!-- Confirmation Message - Validates Requirements: 4.1 -->
        <div v-if="confirmationMessage" class="mb-6 bg-green-50 border-l-4 border-green-500 p-4 rounded-md">
          <div class="flex items-center">
            <div class="flex-shrink-0">
              <svg class="h-6 w-6 text-green-500" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm3.707-9.293a1 1 0 00-1.414-1.414L9 10.586 7.707 9.293a1 1 0 00-1.414 1.414l2 2a1 1 0 001.414 0l4-4z" clip-rule="evenodd" />
              </svg>
            </div>
            <div class="ml-3">
              <p class="text-sm text-green-700 font-medium">{{ confirmationMessage }}</p>
            </div>
          </div>
        </div>

        <!-- Filter Component - Validates Requirements: 1.1 -->
        <MeetingRoomFilter @filtered="handleFiltered" />

        <!-- Reservation Form - Validates Requirements: 2.1, 4.1 -->
        <div v-if="selectedRoom" class="mb-6">
          <ReservationForm
            :room-id="selectedRoom.id"
            :room-name="selectedRoom.name"
            :user-id="userId"
            @success="handleReservationSuccess"
            @cancel="handleReservationCancel"
          />
        </div>

        <!-- Filtered Room List - Validates Requirements: 1.1, 2.1 -->
        <FilteredRoomList
          :rooms="filteredRooms"
          @reserve="handleReserve"
        />
      </div>
    </main>

    <!-- Application Footer -->
    <footer class="bg-white border-t border-gray-200 mt-12">
      <div class="container mx-auto px-4 py-4">
        <p class="text-center text-sm text-gray-600">
          Meeting Room Reservation System &copy; {{ new Date().getFullYear() }}
        </p>
      </div>
    </footer>
  </div>
</template>

<style>
/* Global styles using Tailwind CSS */
#app {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
</style>
