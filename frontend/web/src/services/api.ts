//Axios: 
import axios from "axios";

const api = axios.create({
  baseURL: "/api", // Proxy to the backend; how the UI will call the backend; 

  //to be edited with the backend

});

api.interceptors.request.use(config => {
  const token = sessionStorage.getItem("jwt");
  if (token && config.headers) config.headers.Authorization = `Bearer ${token}`;
  return config;
  
});

export default api;



//A reuseable api to call backend endpoints (for posting, for requesting for encrypted files).
//Attached JWT token once the user logs in, for verification.