import { useState } from 'react';
import { Alert, Button, Card, Col, Container, Form, Row } from 'react-bootstrap';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { errMsg } from '../../api/client';

export default function Register() {
  const { register } = useAuth();
  const nav = useNavigate();
  const [f, setF] = useState({ fullName: '', email: '', password: '', phone: '', dateOfBirth: '', licenseNumber: '', licenseExpiry: '' });
  const [err, setErr] = useState('');
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault(); setErr('');
    const body = { ...f, licenseExpiry: f.licenseExpiry || null, licenseNumber: f.licenseNumber || null };
    try { await register(body); nav('/customer/verify'); } catch (ex) { setErr(errMsg(ex)); }
  };
  return (
    <Container className="py-4">
      <Row className="justify-content-center"><Col md={8} lg={6}>
        <Card className="shadow-sm"><Card.Body>
          <Card.Title>Create a customer account</Card.Title>
          {err && <Alert variant="danger">{err}</Alert>}
          <Form onSubmit={submit}>
            <Row className="g-3">
              <Col xs={12}><Form.Label>Full name *</Form.Label><Form.Control required value={f.fullName} onChange={set('fullName')} /></Col>
              <Col sm={6}><Form.Label>Email *</Form.Label><Form.Control type="email" required value={f.email} onChange={set('email')} /></Col>
              <Col sm={6}><Form.Label>Password * (min 6)</Form.Label><Form.Control type="password" required minLength={6} value={f.password} onChange={set('password')} /></Col>
              <Col sm={6}><Form.Label>Phone</Form.Label><Form.Control value={f.phone} onChange={set('phone')} /></Col>
              <Col sm={6}><Form.Label>Date of birth *</Form.Label><Form.Control type="date" required value={f.dateOfBirth} onChange={set('dateOfBirth')} /></Col>
              <Col sm={6}><Form.Label>Driving licence no.</Form.Label><Form.Control value={f.licenseNumber} onChange={set('licenseNumber')} /></Col>
              <Col sm={6}><Form.Label>Licence expiry</Form.Label><Form.Control type="date" value={f.licenseExpiry} onChange={set('licenseExpiry')} /></Col>
              <Col xs={12}><Form.Text>Customers under 21, or with an expired licence, can only book with a driver.</Form.Text></Col>
              <Col xs={12}><Button type="submit" className="w-100">Sign up</Button></Col>
            </Row>
          </Form>
          <div className="text-center mt-3">Already registered? <Link to="/login">Login</Link></div>
        </Card.Body></Card>
      </Col></Row>
    </Container>
  );
}
