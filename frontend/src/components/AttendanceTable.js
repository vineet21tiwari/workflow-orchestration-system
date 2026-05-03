import React from 'react';
import '../styles/attendanceTable.css';

const AttendanceTable = ({ data }) => {
  return (
    <div className="attendance-table-container">
      <table className="attendance-table">
        <thead>
          <tr>
            <th>Working Count</th>
            <th>No Show Count</th>
            <th>Late Arrival Count</th>
            <th>Early Leave Count</th>
            <th>Missing Clock Out Count</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td>{data.workingCount}</td>
            <td>{data.noShowCount}</td>
            <td>{data.lateArrivalCount}</td>
            <td>{data.earlyLeaveCount}</td>
            <td>{data.missingClockOutCount}</td>
          </tr>
        </tbody>
      </table>
    </div>
  );
};

export default AttendanceTable;
