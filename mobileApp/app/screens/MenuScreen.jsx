import React, { useState } from 'react';
import { View, Text, StyleSheet, TouchableOpacity } from 'react-native';
import { useRouter } from 'expo-router';

// MenuScreen to display options as cards
const MenuScreen = ({ navigation }) => {
  const router = useRouter(); // Navigation using Expo Router
  return (
    <View style={styles.container}>
      <Text style={styles.title}>Dashboard Menu</Text>

      {/* Card List for Menu */}
      <View style={styles.cardContainer}>
        <TouchableOpacity style={styles.card} onPress={() => router.push('./EmployeeListScreen')}>
          <Text style={styles.cardText}>Employee</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.card} onPress={() => navigation.navigate('Company')}>
          <Text style={styles.cardText}>Company</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.card} onPress={() => navigation.navigate('Task')}>
          <Text style={styles.cardText}>Task</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.card} onPress={() => navigation.navigate('Shift')}>
          <Text style={styles.cardText}>Shift</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.card} onPress={() => navigation.navigate('Report')}>
          <Text style={styles.cardText}>Report</Text>
        </TouchableOpacity>
        <TouchableOpacity style={styles.card} onPress={() => navigation.navigate('Attendance')}>
          <Text style={styles.cardText}>Attendance</Text>
        </TouchableOpacity>
      </View>
    </View>
  );
};

// Styles for Menu Screen
const styles = StyleSheet.create({
  container: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
    padding: 20,
    backgroundColor: '#f5f5f5',
  },
  title: {
    fontSize: 24,
    fontWeight: 'bold',
    color: '#000',
    marginBottom: 20,
  },
  cardContainer: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'center',
    marginTop: 10,
  },
  card: {
    backgroundColor: '#fff',
    width: '45%',
    margin: 10,
    padding: 20,
    borderRadius: 10,
    elevation: 5,
    justifyContent: 'center',
    alignItems: 'center',
  },
  cardText: {
    fontSize: 18,
    color: '#333',
  },
});

export default MenuScreen;
