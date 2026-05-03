import React from 'react';
import Calendar from 'react-calendar';
import 'react-calendar/dist/Calendar.css';
import '../styles/datePicker.css';

const DatePicker = ({ selectedDate, onDateChange }) => {
  return (
    <div className="date-picker">
      <Calendar
        onChange={onDateChange}
        value={selectedDate}
        className="calendar"
      />
    </div>
  );
};

export default DatePicker;
