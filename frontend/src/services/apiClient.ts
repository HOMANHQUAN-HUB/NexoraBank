import axios from "axios";

console.log(import.meta.env.VITE_API_BASE_URL);

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL, // Shared base URL for all API requests (GET/POST/PUT/PATCH/DELETE)
  timeout: 8000,                              // Axios waits 8 seconds, then rejects the request if it times out
});
