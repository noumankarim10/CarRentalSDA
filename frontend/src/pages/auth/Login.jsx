import { useState } from 'react';
import { Alert, Button, Card, Col, Container, Form, Row } from 'react-bootstrap';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { ROLE_HOME, useAuth } from '../../context/AuthContext';
import { errMsg } from '../../api/client';

const DEMO = [['Admin', 'admin@driveeasy.pk', 'admin123'], ['Staff', 'staff@driveeasy.pk', 'staff123'], ['Driver', 'driver@driveeasy.pk', 'driver123'],
  ['Customer', 'nouman@driveeasy.pk', 'cust123'], ['Fleet', 'fleet@driveeasy.pk', 'fleet123']];

export default function Login() {
  const { user, login } = useAuth();
  const nav = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [err, setErr] = useState('');
  if (user) return <Navigate to={ROLE_HOME[user.role]} replace />;

  const submit = async (e) => {
    e.preventDefault(); setErr('');
    try { const u = await login(email, password); nav(ROLE_HOME[u.role]); } catch (ex) { setErr(errMsg(ex)); }
  };
  return (
    <Container className="py-5">
      <Row className="justify-content-center"><Col md={7} lg={5}>
        <h2 className="text-center brand mb-4">🚗 DriveEasy Rentals</h2>
        <Card className="shadow-sm"><Card.Body>
          <Card.Title>Sign in</Card.Title>
          {err && <Alert variant="danger">{err}</Alert>}
          <Form onSubmit={submit}>
            <Form.Group className="mb-3"><Form.Label>Email</Form.Label><Form.Control type="email" required value={email} onChange={(e) => setEmail(e.target.value)} /></Form.Group>
            <Form.Group className="mb-3"><Form.Label>Password</Form.Label><Form.Control type="password" required value={password} onChange={(e) => setPassword(e.target.value)} /></Form.Group>
            <Button type="submit" className="w-100">Login</Button>
          </Form>
          <div className="text-center mt-3">New customer? <Link to="/register">Create an account</Link></div>
        </Card.Body></Card>
        <Card className="mt-3"><Card.Body className="small">
          <strong>Demo accounts</strong> (click to fill)
          <div className="d-flex flex-wrap gap-2 mt-2">
            {DEMO.map(([r, e, p]) => <Button key={r} size="sm" variant="outline-secondary" onClick={() => { setEmail(e); setPassword(p); }}>{r}</Button>)}
          </div>
        </Card.Body></Card>
      </Col></Row>
    </Container>
  );
}
