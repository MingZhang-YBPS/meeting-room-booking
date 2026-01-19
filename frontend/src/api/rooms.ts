import axios from 'axios';

/**
 * TypeScript interface representing a meeting room.
 * Matches the MeetingRoomDTO structure from the backend API.
 * 
 * Validates Requirements: 4.1, 4.2, 4.4
 */
export interface MeetingRoom {
  /**
   * Unique room identifier (e.g., "201", "202")
   */
  roomNumber: string;
  
  /**
   * Indicates whether the room has audio equipment
   */
  hasAudio: boolean;
  
  /**
   * Indicates whether the room has video equipment
   */
  hasVideo: boolean;
  
  /**
   * Maximum number of people that can be accommodated in the room
   */
  capacity: number;
}

/**
 * Base URL for the meeting rooms API endpoint
 */
const API_BASE_URL = '/api/rooms';

/**
 * API client object for meeting room operations.
 * Encapsulates all HTTP communication with the backend.
 * 
 * Validates Requirements: 4.1, 4.2
 */
export const roomsApi = {
  /**
   * Retrieves all meeting rooms from the backend API.
   * 
   * @returns Promise resolving to an array of MeetingRoom objects
   * @throws Error if the API request fails
   * 
   * Validates Requirements: 4.1 (GET endpoint), 4.2 (JSON format)
   */
  async getAllRooms(): Promise<MeetingRoom[]> {
    const response = await axios.get<MeetingRoom[]>(API_BASE_URL);
    return response.data;
  }
};
