import { useEffect, useState } from 'react';
import { Badge, Container, Dropdown, Nav, Navbar } from 'react-bootstrap';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import { ROLE_HOME, useAuth } from '../context/AuthContext';
import { notificationApi } from '../api/notificationApi';
import { dt } from '../utils/format';

const NAV = {
  CUSTOMER: [['', 'Dashboard'], ['search', 'Search & Book'], ['bookings', 'My Bookings'], ['verify', 'Verification'], ['feedback', 'Feedback']],
  STAFF: [['', 'Dashboard'], ['verify', 'Verify Customers'], ['bookings', 'Bookings'], ['pickup', 'Pickup'], ['return', 'Return & Bill'], ['complaints', 'Complaints']],
  DRIVER: [['', 'Dashboard'], ['trips', 'My Trips'], ['availability', 'Availability']],
  FLEET_MANAGER: [['', 'Dashboard'], ['vehicles', 'Fleet'], ['maintenance', 'Maintenance'], ['bookings', 'Bookings'], ['reports', 'Reports']],
  ADMIN: [['', 'Dashboard'], ['branches', 'Branches'], ['categories', 'Categories & Rates'], ['users', 'Users'], ['fleet', 'Fleet'], ['bookings', 'Bookings'], ['complaints', 'Complaints'], ['reports', 'Reports']],
};

function Bell() {
  const [items, setItems] = useState([]);
  const load = () => notificationApi.list().then(setItems).catch(() => {});
  useEffect(() => { load(); const t = setInterval(load, 20000); return () => clearInterval(t); }, []);   // polling
  const unread = items.filter((n) => !n.read).length;
  const open = async (n) => { if (!n.read) { await notificationApi.read(n.id); load(); } };
  return (
    <Dropdown align="end">
      <Dropdown.Toggle variant="outline-secondary" size="sm" className="bell-btn">🔔 {unread > 0 && <Badge bg="danger">{unread}</Badge>}</Dropdown.Toggle>
      <Dropdown.Menu style={{ width: 'min(360px, 90vw)', maxHeight: 420, overflowY: 'auto' }}>
        {items.length === 0 && <Dropdown.ItemText className="text-muted">No notifications</Dropdown.ItemText>}
        {items.map((n) => (
          <Dropdown.Item key={n.id} as="div" onClick={() => open(n)} className="border-bottom" style={{ whiteSpace: 'normal', cursor: 'pointer' }}>
            <div className={n.read ? 'text-muted' : 'fw-semibold'}>{n.message}</div>
            <small className="text-muted">{n.type} · {dt(n.createdAt)}</small>
          </Dropdown.Item>
        ))}
      </Dropdown.Menu>
    </Dropdown>
  );
}

export default function Layout({ children }) {
  const { user, logout } = useAuth();
  const nav = useNavigate();
  const base = ROLE_HOME[user.role];
  const [banner, setBanner] = useState(true);
  const doLogout = async () => { await logout(); nav('/login'); };
  return (
    <>
      {banner && (
        <div className="top-banner no-print">DriveEasy demo system - payments are simulated, no real orders are fulfilled. <a href="#dismiss" onClick={(e) => { e.preventDefault(); setBanner(false); }}>Dismiss</a></div>
      )}
      <Navbar bg="white" variant="light" expand="lg" className="site-nav no-print">
        <Container fluid>
          <Navbar.Brand className="brand">🚗 Drive<span>Easy</span></Navbar.Brand>
          <Navbar.Toggle aria-controls="main-nav" />
          <Navbar.Collapse id="main-nav">
            <Nav className="me-auto">
              {NAV[user.role].map(([path, label]) => (
                <Nav.Link key={label} as={NavLink} end={path === ''} to={path ? `${base}/${path}` : base}>{label}</Nav.Link>
              ))}
            </Nav>
            <div className="d-flex align-items-center gap-2 mt-2 mt-lg-0">
              <Bell />
              <span className="user-chip small">{user.fullName} <Badge bg="warning" text="dark">{user.role.replace('_', ' ')}</Badge></span>
              <button className="btn btn-sm btn-outline-primary" onClick={doLogout}>Logout</button>
            </div>
          </Navbar.Collapse>
        </Container>
      </Navbar>
      <Container fluid="xl" className="py-4">{children}</Container>
      {user.role === 'CUSTOMER' && <Link to="/customer/search" className="float-book no-print">🚗 Book a Car with a Driver?</Link>}
    </>
  );
}
