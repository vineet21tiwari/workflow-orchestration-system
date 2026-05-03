import React, { useEffect, useState } from 'react';
import Navbar from '../components/Navbar';
import Sidebar from '../components/Sidebar';
import Card from '../components/Card';
import { fetchDashboardData, fetchAttendanceOverview } from '../services/Api'; // Import your API service

const Dashboard = () => {
  const [dashboardData, setDashboardData] = useState({});
  const [attendanceData, setAttendanceData] = useState({});
  const [loading, setLoading] = useState(true); // Track loading state

  useEffect(() => {
    const fetchData = async () => {
      setLoading(true); // Start loading
      try {
        const dashboardResponse = await fetchDashboardData();
        setDashboardData(dashboardResponse); // Assuming this returns the dashboard data

        const attendanceResponse = await fetchAttendanceOverview(); // You might need to pass dates if required
        setAttendanceData(attendanceResponse); // Assuming this returns the attendance data
      } catch (error) {
        console.error('Error fetching data:', error);
      } finally {
        setLoading(false); // End loading
      }
    };

    fetchData();
  }, []);

  const cards = [
    {
      title: 'Tentative Shifts',
      count: dashboardData.tentativeShifts || 0,
      status: 0, // Adjust as needed
      updateDate: new Date().toLocaleDateString(),
      logo: '/path/to/tentative-shifts-logo.svg',
    },
    {
      title: 'Open Shifts',
      count: dashboardData.openShifts || 0,
      status: 0,
      updateDate: new Date().toLocaleDateString(),
      logo: '/path/to/open-shifts-logo.svg',
    },
    {
      title: 'Leave Requests',
      count: dashboardData.leaveRequests || 0,
      status: 0,
      updateDate: new Date().toLocaleDateString(),
      logo: '/path/to/leave-requests-logo.svg',
    },
    {
      title: 'No Show Shifts',
      count: dashboardData.noShowShifts || 0,
      status: 0,
      updateDate: new Date().toLocaleDateString(),
      logo: '/path/to/no-show-logo.svg',
    },
  ];

  if (loading) {
    return <div>Loading...</div>; // Display loading state
  }

  return (
    <div className="dashboard-container">
      <Sidebar />
      <div className="main-content">
        <Navbar userName="Sourabh" /> {/* Pass user name as a prop */}
        <div className="dashboard">
          <h2>Hello Sourabh 👋</h2>
          <div className="cards-container">
            {cards.map((card, index) => (
              <Card
                key={index}
                title={card.title}
                count={card.count}
                status={card.status}
                updateDate={card.updateDate}
                logo={card.logo}
              />
            ))}
          </div>
          <div className="attendance-table-container">
            <h3>Attendance Overview</h3>
            <div className="overview-cards">
              <p>Working Count: {attendanceData.workingCount}</p>
              <p>No Show Count: {attendanceData.noShowCount}</p>
              <p>Late Arrival Count: {attendanceData.lateArrivalCount}</p>
              <p>Early Leave Count: {attendanceData.earlyLeaveCount}</p>
              <p>Missing Clock Out Count: {attendanceData.missingClockOutCount}</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
