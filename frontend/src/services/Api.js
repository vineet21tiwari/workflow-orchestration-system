import axios from 'axios';

// Base API URL
const API_URL = 'http://localhost:8080'; // Your Spring Boot backend

// Create an axios instance
const apiClient = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add an interceptor to attach token to every request except login
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token'); // Retrieve the token from localStorage
    // Exclude login requests
    if (!config.url.includes('/auth/signin') && token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Add these functions to your existing api.js

// Function to fetch dashboard data
export const fetchDashboardData = async () => {
    try {
      const response = await apiClient.get('/api/admin-dashboard/dashboard-data');
      return response.data; // This will return the dashboard data
    } catch (error) {
      console.error('Error fetching dashboard data:', error);
      throw error;
    }
  };
  
  // Function to fetch attendance overview
  export const fetchAttendanceOverview = async (startDate, endDate) => {
    try {
      const response = await apiClient.get(`/api/admin-dashboard/attendance-overview?startDate=${startDate}&endDate=${endDate}`);
      return response.data; // This will return the attendance data
    } catch (error) {
      console.error('Error fetching attendance data:', error);
      throw error;
    }
  };

// API call to login and receive token
export const login = async (email, password) => {
  try {
    const response = await apiClient.post('/api/auth/login', { email, password });
    return response.data; // Backend sends token in response
  } catch (error) {
    console.error('Error logging in:', error);
    throw error;
  }
};

// API call to fetch employees
export const fetchEmployees = async (pageNumber, sortField) => {
  try {
    const token = localStorage.getItem('token');
    const response = await apiClient.get(`/v1/employees?page=${pageNumber}&size=10&sortBy=${sortField}`, {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    return response.data; // Return employee data
  } catch (error) {
    console.error('Error fetching employees:', error);
    throw error;
  }
};

// API call to create an employee
export const createEmployee = async (employeeData) => {
  try {
    const token = localStorage.getItem('token');
    const response = await apiClient.post('/v1/employees', employeeData, {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    return response.data; // Return the created employee data
  } catch (error) {
    console.error('Error creating employee:', error);
    throw error;
  }
};

// API call to update an employee
export const updateEmployee = async (employeeId, employeeData) => {
  try {
    const token = localStorage.getItem('token');
    const response = await apiClient.put(`/v1/employees/${employeeId}`, employeeData, {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
    return response.data; // Return the updated employee data
  } catch (error) {
    console.error('Error updating employee:', error);
    throw error;
  }
};

// API call to delete an employee
export const deleteEmployee = async (employeeId) => {
  try {
    const token = localStorage.getItem('token');
    await apiClient.delete(`/v1/employees/${employeeId}`, {
      headers: {
        'Authorization': `Bearer ${token}`,
      },
    });
  } catch (error) {
    console.error('Error deleting employee:', error);
    throw error;
  }
};
