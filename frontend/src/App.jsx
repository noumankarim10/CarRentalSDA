import { Navigate, Route, Routes } from 'react-router-dom';
import ProtectedRoute from './components/ProtectedRoute';
import RoleGuard from './components/RoleGuard';
import { ROLE_HOME, useAuth } from './context/AuthContext';
import Login from './pages/auth/Login';
import Register from './pages/auth/Register';
import CustomerDashboard from './pages/customer/Dashboard';
import Search from './pages/customer/Search';
import MyBookings from './pages/customer/MyBookings';
import Verification from './pages/customer/Verification';
import Feedback from './pages/customer/Feedback';
import StaffDashboard from './pages/staff/Dashboard';
import VerifyCustomers from './pages/staff/VerifyCustomers';
import StaffBookings from './pages/staff/Bookings';
import Pickup from './pages/staff/Pickup';
import ReturnAndBill from './pages/staff/ReturnAndBill';
import StaffComplaints from './pages/staff/Complaints';
import DriverDashboard from './pages/driver/Dashboard';
import MyTrips from './pages/driver/MyTrips';
import Availability from './pages/driver/Availability';
import Fleet from './pages/fleet/Fleet';
import Maintenance from './pages/fleet/Maintenance';
import FleetBookings from './pages/fleet/Bookings';
import Reports from './pages/fleet/Reports';
import AdminDashboard from './pages/admin/Dashboard';
import Branches from './pages/admin/Branches';
import Users from './pages/admin/Users';
import Categories from './pages/admin/Categories';
import AdminBookings from './pages/admin/Bookings';
import AdminComplaints from './pages/admin/Complaints';

function Home() {
  const { user } = useAuth();
  return <Navigate to={ROLE_HOME[user.role]} replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route element={<ProtectedRoute />}>
        <Route path="/" element={<Home />} />
        <Route element={<RoleGuard roles={['CUSTOMER']} />}>
          <Route path="/customer" element={<CustomerDashboard />} />
          <Route path="/customer/search" element={<Search />} />
          <Route path="/customer/bookings" element={<MyBookings />} />
          <Route path="/customer/verify" element={<Verification />} />
          <Route path="/customer/feedback" element={<Feedback />} />
        </Route>
        <Route element={<RoleGuard roles={['STAFF']} />}>
          <Route path="/staff" element={<StaffDashboard />} />
          <Route path="/staff/verify" element={<VerifyCustomers />} />
          <Route path="/staff/bookings" element={<StaffBookings />} />
          <Route path="/staff/pickup" element={<Pickup />} />
          <Route path="/staff/return" element={<ReturnAndBill />} />
          <Route path="/staff/complaints" element={<StaffComplaints />} />
        </Route>
        <Route element={<RoleGuard roles={['DRIVER']} />}>
          <Route path="/driver" element={<DriverDashboard />} />
          <Route path="/driver/trips" element={<MyTrips />} />
          <Route path="/driver/availability" element={<Availability />} />
        </Route>
        <Route element={<RoleGuard roles={['FLEET_MANAGER']} />}>
          <Route path="/fleet" element={<AdminDashboard />} />
          <Route path="/fleet/vehicles" element={<Fleet />} />
          <Route path="/fleet/maintenance" element={<Maintenance />} />
          <Route path="/fleet/bookings" element={<FleetBookings />} />
          <Route path="/fleet/reports" element={<Reports />} />
        </Route>
        <Route element={<RoleGuard roles={['ADMIN']} />}>
          <Route path="/admin" element={<AdminDashboard />} />
          <Route path="/admin/branches" element={<Branches />} />
          <Route path="/admin/categories" element={<Categories />} />
          <Route path="/admin/users" element={<Users />} />
          <Route path="/admin/fleet" element={<Fleet />} />
          <Route path="/admin/bookings" element={<AdminBookings />} />
          <Route path="/admin/complaints" element={<AdminComplaints />} />
          <Route path="/admin/reports" element={<Reports />} />
        </Route>
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
