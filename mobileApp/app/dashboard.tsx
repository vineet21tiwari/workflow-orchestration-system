import React, { useState, useEffect } from 'react';
import { View, Text, StyleSheet, ActivityIndicator, ScrollView, Button } from 'react-native';
import { fetchDashboardData, fetchAttendanceOverview, fetchAllocatedShifts } from '../services/api'; // Import API functions
import { PieChart } from 'react-native-chart-kit'; // Import PieChart component
import { DataTable } from 'react-native-paper'; // Import table and pagination components
import DateTimePicker from '@react-native-community/datetimepicker'; // Import DateTimePicker
import { useRouter } from 'expo-router';

// Function to format the date in the required format (ISO 8601 format with T separator)
const formatDateForBackend = (date: Date) => {
  const year = date.getFullYear();
  const month = (date.getMonth() + 1).toString().padStart(2, '0');
  const day = date.getDate().toString().padStart(2, '0');
  const hours = date.getHours().toString().padStart(2, '0');
  const minutes = date.getMinutes().toString().padStart(2, '0');
  const seconds = date.getSeconds().toString().padStart(2, '0');

  // Return formatted date as yyyy-MM-ddTHH:mm:ss
  return `${year}-${month}-${day}T${hours}:${minutes}:${seconds}`;
};

interface DashboardStats {
  tentativeShifts: number;
  openShifts: number;
  noShowShifts: number;
  leaveRequests: number;
}

interface AttendanceOverview {
  workingCount: number;
  noShowCount: number;
  lateArrivalCount: number;
  earlyLeaveCount: number;
  missingClockOutCount: number;
}

interface AllocatedShift {
  id: number;
  employee: {
    firstName: string;
    lastName: string;
  };
  site: {
    siteLocationName: string;
  };
  status: string;
  startTime: string;
}

export default function Dashboard() {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const router = useRouter(); // Navigation using Expo Router
  const [attendanceOverview, setAttendanceOverview] = useState<AttendanceOverview | null>(null);
  const [allocatedShifts, setAllocatedShifts] = useState<AllocatedShift[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const [startDate, setStartDate] = useState(new Date()); // Initial start date (current date)
  const [endDate, setEndDate] = useState(new Date()); // Initial end date (current date)
  const [showStartDatePicker, setShowStartDatePicker] = useState(false);
  const [showEndDatePicker, setShowEndDatePicker] = useState(false);

  const [page, setPage] = useState(0); // For pagination
  const [perPage] = useState(5); // Rows per page

  useEffect(() => {
    const getDashboardData = async () => {
      try {
        // Fetching admin dashboard data
        const data = await fetchDashboardData();
        setStats(data);

        // Fetching attendance overview data
        const startDateFormatted = formatDateForBackend(startDate);
        const endDateFormatted = formatDateForBackend(endDate);
        const attendanceData = await fetchAttendanceOverview(startDateFormatted, endDateFormatted); // Pass dynamic date range
        setAttendanceOverview(attendanceData);

        // Fetching allocated shifts data
        const shiftsData = await fetchAllocatedShifts();
        setAllocatedShifts(shiftsData);

        setLoading(false);
      } catch (err) {
        setError('Error fetching dashboard data');
        setLoading(false);
      }
    };

    getDashboardData();
  }, [startDate, endDate]); // Re-fetch data when start or end date changes

  if (loading) {
    return <ActivityIndicator size="large" color="#000" style={styles.loader} />;
  }

  if (error) {
    return (
      <View style={styles.container}>
        <Text style={styles.errorText}>{error}</Text>
      </View>
    );
  }

  // Handle date change
  const onStartDateChange = (event: any, selectedDate: Date | undefined) => {
    setShowStartDatePicker(false);
    if (selectedDate) {
      setStartDate(selectedDate);
    }
  };

  const onEndDateChange = (event: any, selectedDate: Date | undefined) => {
    setShowEndDatePicker(false);
    if (selectedDate) {
      setEndDate(selectedDate);
    }
  };

  // Pie chart data for Attendance Overview
  const pieChartData = [
    {
      name: 'Working',
      population: attendanceOverview?.workingCount || 0,
      color: '#00CFFF',
      legendFontColor: '#000',
      legendFontSize: 15,
    },
    {
      name: 'No Show',
      population: attendanceOverview?.noShowCount || 0,
      color: '#FF7043',
      legendFontColor: '#000',
      legendFontSize: 15,
    },
    {
      name: 'Late Arrival',
      population: attendanceOverview?.lateArrivalCount || 0,
      color: '#FF9800',
      legendFontColor: '#000',
      legendFontSize: 15,
    },
    {
      name: 'Early Leave',
      population: attendanceOverview?.earlyLeaveCount || 0,
      color: '#8BC34A',
      legendFontColor: '#000',
      legendFontSize: 15,
    },
    {
      name: 'Missing Clock Out',
      population: attendanceOverview?.missingClockOutCount || 0,
      color: '#F44336',
      legendFontColor: '#000',
      legendFontSize: 15,
    },
  ];

  return (
    <ScrollView style={styles.container}>
      {/* Admin Dashboard Stats as Cards */}
      <Text style={styles.title}>Admin Dashboard Stats</Text>
      <View style={styles.cardsContainer}>
        <View style={styles.card}>
          <Text style={styles.cardTitle}>Tentative Shifts</Text>
          <Text style={styles.cardValue}>{stats?.tentativeShifts || 'N/A'}</Text>
        </View>

        <View style={styles.card}>
          <Text style={styles.cardTitle}>Open Shifts</Text>
          <Text style={styles.cardValue}>{stats?.openShifts || 'N/A'}</Text>
        </View>

        <View style={styles.card}>
          <Text style={styles.cardTitle}>No Show Shifts</Text>
          <Text style={styles.cardValue}>{stats?.noShowShifts || 'N/A'}</Text>
        </View>

        <View style={styles.card}>
          <Text style={styles.cardTitle}>Leave Requests</Text>
          <Text style={styles.cardValue}>{stats?.leaveRequests || 'N/A'}</Text>
        </View>
      </View>

      {/* Date Picker for Start and End Date */}
      <View style={styles.datePicker}>
        <View style={styles.dateRow}>
          <Text style={styles.dateLabel}>Start Date:</Text>
          <Button title={startDate.toLocaleDateString()} onPress={() => setShowStartDatePicker(true)} />
          {showStartDatePicker && (
            <DateTimePicker value={startDate} mode="date" display="default" onChange={onStartDateChange} />
          )}
        </View>

        <View style={styles.dateRow}>
          <Text style={styles.dateLabel}>End Date:</Text>
          <Button title={endDate.toLocaleDateString()} onPress={() => setShowEndDatePicker(true)} />
          {showEndDatePicker && (
            <DateTimePicker value={endDate} mode="date" display="default" onChange={onEndDateChange} />
          )}
        </View>
      </View>

      {/* Attendance Overview as Pie Chart */}
      <View style={styles.chartContainer}>
        <Text style={styles.title}>Attendance Overview</Text>
        <View style={styles.pieChartWrapper}>
          <View style={styles.leftColumn}>
            <Text style={styles.chartLabel}>Working: {attendanceOverview?.workingCount}</Text>
            <Text style={styles.chartLabel}>No Show: {attendanceOverview?.noShowCount}</Text>
            <Text style={styles.chartLabel}>Late Arrival: {attendanceOverview?.lateArrivalCount}</Text>
            <Text style={styles.chartLabel}>Early Leave: {attendanceOverview?.earlyLeaveCount}</Text>
            <Text style={styles.chartLabel}>Missing Clock Out: {attendanceOverview?.missingClockOutCount}</Text>
          </View>
          <PieChart
            data={pieChartData}
            width={160}
            height={160}
            chartConfig={{
              backgroundGradientFrom: '#ffffff',
              backgroundGradientTo: '#ffffff',
              color: (opacity = 1) => `rgba(0, 0, 0, ${opacity})`,
              strokeWidth: 2,
              barPercentage: 0.5,
              useShadowColorFromDataset: false,
            }}
            accessor="population"
            backgroundColor="transparent"
          />
        </View>
      </View>

      {/* Allocated Shifts in Table with Pagination */}
      <Text style={styles.title}>Allocated Shifts</Text>
      <DataTable>
        <DataTable.Header>
          <DataTable.Title>Employee</DataTable.Title>
          <DataTable.Title>Site</DataTable.Title>
          <DataTable.Title>Status</DataTable.Title>
          <DataTable.Title>Start Date</DataTable.Title>
        </DataTable.Header>

        {allocatedShifts
          .slice(page * perPage, (page + 1) * perPage)
          .map((shift) => (
            <DataTable.Row key={shift.id}>
              <DataTable.Cell>{`${shift.employee.firstName} ${shift.employee.lastName}`}</DataTable.Cell>
              <DataTable.Cell>{shift.site.siteLocationName}</DataTable.Cell>
              <DataTable.Cell>{shift.status}</DataTable.Cell>
              <DataTable.Cell>{new Date(shift.startTime).toLocaleString()}</DataTable.Cell>
            </DataTable.Row>
          ))}
      </DataTable>

      {/* Pagination Controls */}
      <View style={styles.pagination}>
        <Button
          title="Previous"
          onPress={() => setPage(page > 0 ? page - 1 : page)}
          disabled={page === 0}
        />
        <Text style={styles.pageText}>Page {page + 1}</Text>
        <Button
          title="Next"
          onPress={() =>
            setPage(page < Math.ceil(allocatedShifts.length / perPage) - 1 ? page + 1 : page)
          }
          disabled={page >= Math.ceil(allocatedShifts.length / perPage) - 1}
        />
      </View>
      <View style={styles.footer}>
      <Button title="Menu" onPress={() => router.push('./screens/MenuScreen')} />
        <Button title="Settings" onPress={() => {}} />
        <Button title="Profile" onPress={() => {}} />
        <Button title="Leave" onPress={() => {}} />
      </View>
    </ScrollView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    padding: 20,
    backgroundColor: '#fff',
  },
  footer: {
    marginTop: 20,
    position: 'absolute',
    bottom: 15,
    width: '99%',
    flexDirection: 'row'
    
  },
  loader: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  title: {
    fontSize: 26,
    fontWeight: 'bold',
    color: '#000',
    marginBottom: 20,
  },
  cardsContainer: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    justifyContent: 'space-between',
    marginTop: 20,
  },
  card: {
    backgroundColor: '#f4f4f4',
    width: '48%',
    marginBottom: 20,
    padding: 15,
    borderRadius: 10,
    elevation: 5,
  },
  cardTitle: {
    fontSize: 18,
    color: '#000',
    marginBottom: 5,
  },
  cardValue: {
    fontSize: 22,
    fontWeight: 'bold',
    color: '#3498db',
  },
  datePicker: {
    marginBottom: 20,
  },
  dateRow: {
    flexDirection: 'row', 
    justifyContent: 'space-between', 
    alignItems: 'center', 
    marginBottom: 10,
  },
  dateLabel: {
    fontSize: 14,
    color: '#000',
    marginRight: 10,
  },
  chartContainer: {
    marginTop: 20,
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  pieChartWrapper: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  leftColumn: {
    width: '50%',
    paddingRight: 10,
  },
  chartLabel: {
    fontSize: 16,
    color: '#000',
    marginBottom: 5,
  },
  pagination: {
    flexDirection: 'row',
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 20,
  },
  pageText: {
    color: '#000',
    marginHorizontal: 20,
    fontSize: 16,
  },
  errorText: {
    color: 'red',
    fontSize: 18,
    textAlign: 'center',
  },
});
