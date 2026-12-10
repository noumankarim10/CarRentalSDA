import { Modal } from 'react-bootstrap';

export default function AppModal({ show, onClose, title, children, footer, size }) {
  return (
    <Modal show={show} onHide={onClose} centered size={size} scrollable>
      <Modal.Header closeButton className="no-print"><Modal.Title>{title}</Modal.Title></Modal.Header>
      <Modal.Body>{children}</Modal.Body>
      {footer && <Modal.Footer className="no-print">{footer}</Modal.Footer>}
    </Modal>
  );
}
