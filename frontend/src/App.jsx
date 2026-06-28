import React, { useEffect, useMemo, useState } from "react";
import { Building2, CalendarPlus, KeyRound, RefreshCw, UserPlus, XCircle } from "lucide-react";
import { api, readAccessToken, saveAccessToken } from "./services/api";

const tabs = [
  { id: "rooms", label: "Rooms", icon: Building2 },
  { id: "employees", label: "Employees", icon: UserPlus },
  { id: "bookings", label: "Bookings", icon: CalendarPlus }
];

function App() {
  const [activeTab, setActiveTab] = useState("rooms");
  const [rooms, setRooms] = useState([]);
  const [employees, setEmployees] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [status, setStatus] = useState("");
  const [token, setToken] = useState(readAccessToken());

  const dashboard = useMemo(() => [
    { label: "Active Rooms", value: rooms.length },
    { label: "Employees", value: employees.length },
    { label: "Bookings", value: bookings.length }
  ], [rooms.length, employees.length, bookings.length]);

  async function loadData() {
    try {
      setStatus("Loading data...");
      const [roomData, employeeData, bookingData] = await Promise.all([
        api.getRooms(),
        api.getEmployees(),
        api.getBookings()
      ]);
      setRooms(roomData || []);
      setEmployees(employeeData || []);
      setBookings(bookingData || []);
      setStatus("Data synced");
    } catch (error) {
      setStatus(error.message);
    }
  }

  useEffect(() => {
    loadData();
  }, []);

  function handleTokenSave(event) {
    event.preventDefault();
    saveAccessToken(token.trim());
    setStatus(token.trim() ? "OAuth token saved" : "OAuth token cleared");
  }

  return (
    <main className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark">MR</span>
          <div>
            <h1>Meeting Rooms</h1>
            <p>Booking workspace</p>
          </div>
        </div>

        <nav className="tab-list" aria-label="Dashboard sections">
          {tabs.map((tab) => {
            const Icon = tab.icon;
            return (
              <button
                key={tab.id}
                className={activeTab === tab.id ? "tab active" : "tab"}
                onClick={() => setActiveTab(tab.id)}
                type="button"
              >
                <Icon size={18} />
                <span>{tab.label}</span>
              </button>
            );
          })}
        </nav>
      </aside>

      <section className="content">
        <header className="topbar">
          <div>
            <h2>Room Reservation Console</h2>
            <p>Manage rooms, people, and reservations from one API-backed UI.</p>
          </div>
          <button className="icon-button" onClick={loadData} type="button" title="Refresh data">
            <RefreshCw size={18} />
          </button>
        </header>

        <section className="metrics" aria-label="Dashboard summary">
          {dashboard.map((item) => (
            <div className="metric" key={item.label}>
              <span>{item.label}</span>
              <strong>{item.value}</strong>
            </div>
          ))}
        </section>

        <form className="token-row" onSubmit={handleTokenSave}>
          <KeyRound size={18} />
          <input
            aria-label="OAuth access token"
            placeholder="Paste OAuth access token"
            value={token}
            onChange={(event) => setToken(event.target.value)}
          />
          <button type="submit">Save</button>
        </form>

        {status && <p className="status">{status}</p>}

        {activeTab === "rooms" && <RoomsPanel rooms={rooms} onCreated={loadData} />}
        {activeTab === "employees" && <EmployeesPanel employees={employees} onCreated={loadData} />}
        {activeTab === "bookings" && (
          <BookingsPanel bookings={bookings} rooms={rooms} employees={employees} onChanged={loadData} />
        )}
      </section>
    </main>
  );
}

function RoomsPanel({ rooms, onCreated }) {
  const [form, setForm] = useState({ roomCode: "", name: "", capacity: 4, floor: "", equipment: "" });

  async function submit(event) {
    event.preventDefault();
    await api.createRoom({
      ...form,
      capacity: Number(form.capacity),
      equipment: form.equipment.split(",").map((item) => item.trim()).filter(Boolean)
    });
    setForm({ roomCode: "", name: "", capacity: 4, floor: "", equipment: "" });
    onCreated();
  }

  return (
    <section className="panel">
      <FormGrid title="Add Room" onSubmit={submit}>
        <input placeholder="Room code" value={form.roomCode} onChange={(e) => setForm({ ...form, roomCode: e.target.value })} />
        <input placeholder="Room name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
        <input placeholder="Capacity" type="number" min="1" value={form.capacity} onChange={(e) => setForm({ ...form, capacity: e.target.value })} />
        <input placeholder="Floor" value={form.floor} onChange={(e) => setForm({ ...form, floor: e.target.value })} />
        <input className="wide" placeholder="Equipment, comma separated" value={form.equipment} onChange={(e) => setForm({ ...form, equipment: e.target.value })} />
      </FormGrid>

      <DataTable
        columns={["Code", "Name", "Capacity", "Floor", "Equipment"]}
        rows={rooms.map((room) => [
          room.roomCode,
          room.name,
          room.capacity,
          room.floor || "-",
          room.equipment?.join(", ") || "-"
        ])}
      />
    </section>
  );
}

function EmployeesPanel({ employees, onCreated }) {
  const [form, setForm] = useState({ employeeCode: "", name: "", email: "", department: "" });

  async function submit(event) {
    event.preventDefault();
    await api.createEmployee(form);
    setForm({ employeeCode: "", name: "", email: "", department: "" });
    onCreated();
  }

  return (
    <section className="panel">
      <FormGrid title="Add Employee" onSubmit={submit}>
        <input placeholder="Employee code" value={form.employeeCode} onChange={(e) => setForm({ ...form, employeeCode: e.target.value })} />
        <input placeholder="Name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
        <input placeholder="Email" type="email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
        <input placeholder="Department" value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })} />
      </FormGrid>

      <DataTable
        columns={["Code", "Name", "Email", "Department"]}
        rows={employees.map((employee) => [
          employee.employeeCode,
          employee.name,
          employee.email,
          employee.department || "-"
        ])}
      />
    </section>
  );
}

function BookingsPanel({ bookings, rooms, employees, onChanged }) {
  const today = new Date().toISOString().slice(0, 10);
  const [form, setForm] = useState({
    roomCode: "",
    employeeCode: "",
    meetingDate: today,
    startTime: "09:00",
    endTime: "10:00",
    purpose: ""
  });

  async function submit(event) {
    event.preventDefault();
    await api.createBooking(form);
    setForm({ ...form, purpose: "" });
    onChanged();
  }

  async function cancel(id) {
    await api.cancelBooking(id);
    onChanged();
  }

  return (
    <section className="panel">
      <FormGrid title="Create Booking" onSubmit={submit}>
        <select value={form.roomCode} onChange={(e) => setForm({ ...form, roomCode: e.target.value })}>
          <option value="">Select room</option>
          {rooms.map((room) => <option key={room.id} value={room.roomCode}>{room.roomCode} - {room.name}</option>)}
        </select>
        <select value={form.employeeCode} onChange={(e) => setForm({ ...form, employeeCode: e.target.value })}>
          <option value="">Select employee</option>
          {employees.map((employee) => <option key={employee.id} value={employee.employeeCode}>{employee.employeeCode} - {employee.name}</option>)}
        </select>
        <input type="date" value={form.meetingDate} onChange={(e) => setForm({ ...form, meetingDate: e.target.value })} />
        <input type="time" value={form.startTime} onChange={(e) => setForm({ ...form, startTime: e.target.value })} />
        <input type="time" value={form.endTime} onChange={(e) => setForm({ ...form, endTime: e.target.value })} />
        <input placeholder="Purpose" value={form.purpose} onChange={(e) => setForm({ ...form, purpose: e.target.value })} />
      </FormGrid>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Room</th>
              <th>Employee</th>
              <th>Date</th>
              <th>Time</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {bookings.map((booking) => (
              <tr key={booking.id}>
                <td>{booking.roomCode}</td>
                <td>{booking.employeeCode}</td>
                <td>{booking.meetingDate}</td>
                <td>{booking.startTime} - {booking.endTime}</td>
                <td>{booking.status}</td>
                <td>
                  <button className="icon-button danger" type="button" onClick={() => cancel(booking.id)} title="Cancel booking">
                    <XCircle size={17} />
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}

function FormGrid({ title, onSubmit, children }) {
  return (
    <form className="form-grid" onSubmit={onSubmit}>
      <h3>{title}</h3>
      {children}
      <button type="submit">Submit</button>
    </form>
  );
}

function DataTable({ columns, rows }) {
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>{columns.map((column) => <th key={column}>{column}</th>)}</tr>
        </thead>
        <tbody>
          {rows.map((row, index) => (
            <tr key={index}>
              {row.map((cell, cellIndex) => <td key={cellIndex}>{cell}</td>)}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default App;
