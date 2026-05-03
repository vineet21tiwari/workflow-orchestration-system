import React, { useState, useEffect } from 'react';
import axios from 'axios';
import '../styles/employeeList.css';

const EmployeeList = () => {
  const API_URL = 'http://localhost:8081'; // Your Spring Boot backend

  const apiClient = axios.create({
    baseURL: API_URL,
    headers: {
      'Content-Type': 'application/json',
    },
  });

  const [employees, setEmployees] = useState([]);
  const [totalPages, setTotalPages] = useState(1);
  const [currentPage, setCurrentPage] = useState(0);
  const [pageSize] = useState(10);

  useEffect(() => {
    fetchEmployees(currentPage);
  }, [currentPage]);

  const fetchEmployees = async (pageNumber) => {
    try {
      const token = localStorage.getItem('token');
      const response = await apiClient.get(`/v1/employees?page=${pageNumber}&size=${pageSize}&sortBy=id`, {
        headers: {
          'Authorization': `Bearer ${token}`,
        },
      });

      const data = response.data;
      setEmployees(data.content);
      setTotalPages(data.totalPages);
    } catch (error) {
      console.error('Error fetching employees:', error);
    }
  };

  return (
    <div className="employee-list-container">
      <h1>Employee List</h1>
      {/* Add Employee button should be implemented here */}
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>First Name</th>
            <th>Last Name</th>
            <th>Email</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {employees.map((employee) => (
            <tr key={employee.id}>
              <td>{employee.id}</td>
              <td>{employee.firstName}</td>
              <td>{employee.lastName}</td>
              <td>{employee.email}</td>
              <td>
                {/* Edit and Delete buttons */}
                <button>Edit</button>
                <button>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {/* Pagination controls should be implemented here */}
    </div>
  );
};

export default EmployeeList;
