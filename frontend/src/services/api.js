const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8084";

function getToken() {
  return localStorage.getItem("meetingRoomAccessToken");
}

async function request(path, options = {}) {
  const token = getToken();
  let response;

  try {
    response = await fetch(`${API_BASE_URL}${path}`, {
      ...options,
      headers: {
        "Content-Type": "application/json",
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...options.headers
      }
    });
  } catch (error) {
    throw new Error(`Cannot reach API gateway at ${API_BASE_URL}. Start the backend services and check CORS.`);
  }

  const payload = await response.json().catch(() => null);

  if (!response.ok) {
    throw new Error(payload?.message || "Request failed");
  }

  return payload?.data ?? payload;
}

export const api = {
  getEmployees: () => request("/api/employees"),
  createEmployee: (body) => request("/api/employees", {
    method: "POST",
    body: JSON.stringify(body)
  }),
  getRooms: () => request("/api/rooms"),
  createRoom: (body) => request("/api/rooms", {
    method: "POST",
    body: JSON.stringify(body)
  }),
  getBookings: () => request("/api/bookings"),
  createBooking: (body) => request("/api/bookings", {
    method: "POST",
    body: JSON.stringify(body)
  }),
  cancelBooking: (id) => request(`/api/bookings/${id}/cancel`, {
    method: "PATCH"
  })
};

export function saveAccessToken(token) {
  if (token) {
    localStorage.setItem("meetingRoomAccessToken", token);
  } else {
    localStorage.removeItem("meetingRoomAccessToken");
  }
}

export function readAccessToken() {
  return getToken() || "";
}
