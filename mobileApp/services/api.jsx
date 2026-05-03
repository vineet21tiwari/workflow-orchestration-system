import axios from 'axios';
import AsyncStorage from '@react-native-async-storage/async-storage';

// const API_URL = 'http://192.168.29.80:8080'; // Replace with your backend URL
const API_URL = 'http://15.206.88.94:8080'; // Your Spring Boot backend
const apiClient = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Add an interceptor to attach token to every request except login
apiClient.interceptors.request.use(
  async (config) => {
    const token = await AsyncStorage.getItem('token'); // Retrieve the token from AsyncStorage
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Handle 401 responses
apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    if (error.response && error.response.status === 401) {
      await AsyncStorage.removeItem('token'); // Remove token
      console.warn('Unauthorized: Redirecting to login...');
    }
    return Promise.reject(error);
  }
);

// Auth APIs
export const login = async (email, password) => {
  try {
    const response = await apiClient.post('/api/auth/login', { email, password });
    await AsyncStorage.setItem('token', response.data.token);
    return response.data;
  } catch (error) {
    console.error('Error logging in:', error);
    throw error;
  }
};

// Dashboard API
export const fetchDashboardData = async () => {
  try {
    const response = await apiClient.get('/api/admin-dashboard/dashboard-data');
    return response.data;
  } catch (error) {
    console.error('Error fetching dashboard data:', error);
    throw error;
  }
};

// Employee APIs
export const fetchEmployees = async (page = 0) => {
  try {
    const response = await apiClient.get(`/v1/employees?page=${page}&size=10&sortBy=id`);
    return response.data;
  } catch (error) {
    console.error('Error fetching employees:', error);
    throw error;
  }
};

export const createEmployee = async (employeeData) => {
  try {
    const response = await apiClient.post('/api/users/create-employee', employeeData);
    return response.data;
  } catch (error) {
    console.error('Error creating employee:', error);
    throw error;
  }
};

export const updateEmployee = async (employeeId, employeeData) => {
  try {
    const response = await apiClient.put(
      `/api/users/update-profile?userId=${employeeId}`,
      employeeData
    );
    return response.data;
  } catch (error) {
    console.error('Error updating employee:', error);
    throw error;
  }
};

export const deleteEmployee = async (employeeId) => {
  try {
    const response = await apiClient.delete(`/v1/employees/${employeeId}`);
    return response.data;
  } catch (error) {
    console.error('Error deleting employee:', error);
    throw error;
  }
};

export const fetchAttendanceOverview = async (startDate, endDate) => {
  const response = await apiClient.get(`/api/admin-dashboard/attendance-overview?startDate=${startDate}&endDate=${endDate}`);
  return response.data;
};

// Leave APIs
export const fetchLeaveRequests = async (page = 0, size = 10, status = null, startDate = null, endDate = null) => {
  try {
    let url = `/api/leaves/all?page=${page}&size=${size}`;
    if (status) url += `&status=${status}`;
    if (startDate) url += `&startDate=${startDate}`;
    if (endDate) url += `&endDate=${endDate}`;
    const response = await apiClient.get(url);
    return response.data;
  } catch (error) {
    console.error('Error fetching leave requests:', error);
    throw error;
  }
};

export const updateLeaveRequest = async (leaveId, approve = true) => {
  try {
    const response = await apiClient.post(`/api/leaves/approve/${leaveId}?approve=${approve}`);
    return response.data;
  } catch (error) {
    console.error('Error updating leave request:', error);
    throw error;
  }
};

// Client APIs
export const fetchClients = async (page = 0, size = 10) => {
  try {
    const response = await apiClient.get(`/api/clients/all?page=${page}&size=${size}`);
    return response.data;
  } catch (error) {
    console.error('Error fetching clients:', error);
    throw error;
  }
};

export const createClient = async (clientData) => {
  try {
    const response = await apiClient.post('/api/clients/create', clientData);
    return response.data;
  } catch (error) {
    console.error('Error creating client:', error);
    throw error;
  }
};

export const deleteClient = async (clientId) => {
  try {
    const response = await apiClient.delete(`/api/clients/${clientId}`);
    return response.data;
  } catch (error) {
    console.error('Error deleting client:', error);
    throw error;
  }
};

// Task Management APIs
export const fetchTasks = async (page = 0, size = 10) => {
  try {
    const response = await apiClient.get(`/api/tasks/all?page=${page}&size=${size}`);
    return response.data;
  } catch (error) {
    console.error('Error fetching tasks:', error);
    throw error;
  }
};

export const createTask = async (taskData) => {
  try {
    const response = await apiClient.post('/api/tasks/create', taskData);
    return response.data;
  } catch (error) {
    console.error('Error creating task:', error);
    throw error;
  }
};

export const deleteTask = async (taskId) => {
  try {
    const response = await apiClient.delete(`/api/tasks/delete/${taskId}`);
    return response.data;
  } catch (error) {
    console.error('Error deleting task:', error);
    throw error;
  }
};

// Shift APIs
export const allocateShift = async (employeeId, siteId, taskId, shiftData) => {
  try {
    const response = await apiClient.post(
      `/api/shifts/allocate?employeeId=${employeeId}&siteId=${siteId}&taskId=${taskId}`,
      shiftData
    );
    return response.data;
  } catch (error) {
    console.error('Error allocating shift:', error);
    throw error;
  }
};

export const fetchAvailableEmployees = async (startTime, endTime) => {
  try {
    const response = await apiClient.get(
      `/api/shifts/available-employees?startTime=${startTime}&endTime=${endTime}`
    );
    return response.data;
  } catch (error) {
    console.error('Error fetching available employees:', error);
    throw error;
  }
};

// Fetch allocated shifts
export const fetchAllocatedShifts = async (shiftStatus = '', siteId = '', startDate = '', endDate = '') => {
  try {
    const response = await apiClient.get(`/api/shifts/allocated`, {
      params: {
        shiftStatus: shiftStatus,
        siteId: siteId,
        startDate: startDate,
        endDate: endDate,
      },
    });
    return response.data;
  } catch (error) {
    console.error('Error fetching allocated shifts:', error);
    throw error;
  }
};

// Update an existing shift allocation
export const updateShift = async (shiftId, shiftData) => {
  try {
    const response = await apiClient.put(`/api/shifts/update/${shiftId}`, shiftData);
    return response.data;
  } catch (error) {
    console.error('Error updating shift allocation:', error);
    throw error;
  }
};

// Delete a shift allocation
export const deleteShift = async (shiftId) => {
  try {
    const response = await apiClient.delete(`/api/shifts/delete/${shiftId}`);
    return response.data;
  } catch (error) {
    console.error('Error deleting shift allocation:', error);
    throw error;
  }
};

// Fetch user details
export const fetchUserDetails = async () => {
  try {
    const response = await apiClient.get('/api/users/details');
    return response.data;
  } catch (error) {
    console.error('Error fetching user details:', error);
    throw error;
  }
};
