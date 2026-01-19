import axios from 'axios';

/**
 * TypeScript interface for room filtering request.
 * All fields are required - single-condition filtering is not supported.
 * 
 * Validates Requirements: 1.1, 1.2
 */
export interface RoomFilterRequest {
  /**
   * Minimum required capacity for the meeting room
   * Must be at least 1
   */
  requiredCapacity: number;
  
  /**
   * Whether audio equipment is required
   * Must be explicitly specified (true or false)
   */
  requiresAudio: boolean;
  
  /**
   * Whether video equipment is required
   * Must be explicitly specified (true or false)
   */
  requiresVideo: boolean;
}

/**
 * TypeScript interface for reservation creation request.
 * 
 * Validates Requirements: 2.1
 */
export interface ReservationRequest {
  /**
   * ID of the room to reserve
   */
  roomId: number;
  
  /**
   * User identifier making the reservation
   */
  userId: string;
  
  /**
   * Start time of the reservation in ISO 8601 format
   */
  startTime: string;
  
  /**
   * End time of the reservation in ISO 8601 format
   */
  endTime: string;
}

/**
 * TypeScript interface for reservation response.
 * Contains complete reservation details including confirmation data.
 * 
 * Validates Requirements: 2.1, 4.2
 */
export interface ReservationResponse {
  /**
   * Unique reservation identifier
   */
  reservationId: number;
  
  /**
   * ID of the reserved room
   */
  roomId: number;
  
  /**
   * Name of the reserved room
   */
  roomName: string;
  
  /**
   * User identifier who made the reservation
   */
  userId: string;
  
  /**
   * Start time of the reservation in ISO 8601 format
   */
  startTime: string;
  
  /**
   * End time of the reservation in ISO 8601 format
   */
  endTime: string;
  
  /**
   * Timestamp when the reservation was created
   */
  createdAt: string;
}

/**
 * TypeScript interface representing a meeting room DTO.
 * Matches the MeetingRoomDTO structure from the backend API.
 * 
 * Validates Requirements: 1.1, 3.1
 */
export interface MeetingRoomDTO {
  /**
   * Unique room identifier
   */
  id: number;
  
  /**
   * Room name
   */
  name: string;
  
  /**
   * Maximum capacity of the room
   */
  capacity: number;
  
  /**
   * Whether the room has audio equipment
   */
  hasAudio: boolean;
  
  /**
   * Whether the room has video equipment
   */
  hasVideo: boolean;
}

/**
 * Base URL for the reservations API endpoint
 */
const API_BASE_URL = '/api/reservations';

/**
 * Filters meeting rooms based on combined capacity and equipment requirements.
 * All filter criteria must be provided - single-condition filtering is not supported.
 * 
 * @param filterRequest - Filter criteria including capacity and equipment requirements
 * @returns Promise resolving to an array of matching MeetingRoomDTO objects
 * @throws Error if the API request fails or validation errors occur
 * 
 * Validates Requirements: 1.1
 */
export const filterRooms = async (
  filterRequest: RoomFilterRequest
): Promise<MeetingRoomDTO[]> => {
  const response = await axios.post<MeetingRoomDTO[]>(
    `${API_BASE_URL}/filter`,
    filterRequest
  );
  return response.data;
};

/**
 * Creates a new meeting room reservation.
 * 
 * @param reservationRequest - Reservation details including room ID, user ID, and time period
 * @returns Promise resolving to a ReservationResponse with confirmation details
 * @throws Error if the API request fails or validation errors occur
 * 
 * Validates Requirements: 2.1
 */
export const createReservation = async (
  reservationRequest: ReservationRequest
): Promise<ReservationResponse> => {
  const response = await axios.post<ReservationResponse>(
    API_BASE_URL,
    reservationRequest
  );
  return response.data;
};
