import React, { useState, useEffect } from 'react';
import { View, Text, FlatList, StyleSheet, TouchableOpacity, Alert } from 'react-native';
import { Ionicons } from '@expo/vector-icons'; // For icons
import { fetchEmployees, deleteEmployee } from '../../services/api'; // Import API functions
import { useRouter } from 'expo-router';
// Employee List Screen
const EmployeeListScreen = ({ navigation }) => {
  const [employees, setEmployees] = useState([]);
  const [loading, setLoading] = useState(true);
  const router = useRouter(); // Navigation using Expo Router

  useEffect(() => {
    const loadEmployees = async () => {
      try {
        const data = await fetchEmployees();
        setEmployees(data.content);  // Assuming `content` contains the list of employees
        setLoading(false);
      } catch (error) {
        console.error('Error fetching employees:', error);
      }
    };

    loadEmployees();
  }, []);

  // Handle delete confirmation
  const handleDelete = (employeeId) => {
    Alert.alert(
      "Confirm Deletion",
      "Are you sure you want to delete this employee?",
      [
        {
          text: "Cancel",
          style: "cancel"
        },
        {
          text: "Delete", 
          onPress: async () => {
            try {
              await deleteEmployee(employeeId);  // Call API to delete employee
              setEmployees(employees.filter((employee) => employee.id !== employeeId));  // Remove from the list
              alert('Employee deleted successfully!');
            } catch (error) {
              console.error('Error deleting employee:', error);
              alert('Failed to delete employee.');
            }
          }
        }
      ]
    );
  };

  const renderEmployeeItem = ({ item }) => (
    <View style={styles.row}>
      <Text style={styles.column}>{item.email}</Text>
      <Text style={styles.column}>{`${item.firstName} ${item.lastName}`}</Text>
      <Text style={styles.column}>{item.mobile}</Text>
      <View style={styles.actions}>
        {/* Edit icon, navigates to EditEmployee screen */}
        <TouchableOpacity onPress={() => router.push('./screens/CreateEmployeeScreen')}>
          <Ionicons name="create" size={20} color="blue" />
        </TouchableOpacity>
        {/* Delete icon, triggers the delete confirmation */}
        <TouchableOpacity onPress={() => handleDelete(item.id)}>
          <Ionicons name="trash" size={20} color="red" />
        </TouchableOpacity>
      </View>
    </View>
  );

  return (
    <View style={styles.container}>
      <Text style={styles.title}>Employee List</Text>

      {/* Header */}
      <View style={styles.headerRow}>
        <Text style={styles.headerColumn}>Email</Text>
        <Text style={styles.headerColumn}>Name</Text>
        <Text style={styles.headerColumn}>Mobile</Text>
        <Text style={styles.headerColumn}>Actions</Text>
      </View>

      {loading ? (
        <Text>Loading...</Text>
      ) : (
        <FlatList
          data={employees}
          keyExtractor={(item) => item.id.toString()}
          renderItem={renderEmployeeItem}
        />
      )}

      {/* Button to create a new employee */}
      <TouchableOpacity style={styles.addButton} onPress={() =>router.push('./screens/CreateEmployeeScreen')}>
        <Text style={styles.addButtonText}>Create New Employee</Text>
      </TouchableOpacity>
    </View>
  );
};

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 20,
    backgroundColor: '#fff',
  },
  title: {
    fontSize: 24,
    fontWeight: 'bold',
    marginBottom: 20,
  },
  headerRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    padding: 10,
    backgroundColor: '#f4f4f4',
    marginBottom: 10,
  },
  headerColumn: {
    fontSize: 16,
    fontWeight: 'bold',
    width: '23%',
    textAlign: 'center',
  },
  row: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    padding: 10,
    backgroundColor: '#f8f8f8',
    borderRadius: 5,
    marginBottom: 10,
  },
  column: {
    fontSize: 14,
    width: '23%',
    textAlign: 'center',
  },
  actions: {
    flexDirection: 'row',
    justifyContent: 'space-around',
    alignItems: 'center',
    width: '20%',
  },
  addButton: {
    marginTop: 20,
    padding: 10,
    backgroundColor: '#4CAF50',
    borderRadius: 5,
    alignItems: 'center',
  },
  addButtonText: {
    color: '#fff',
    fontSize: 16,
  },
});

export default EmployeeListScreen;
