import { createContext, useCallback, useContext, useState } from 'react';
import { Toast, ToastContainer } from 'react-bootstrap';

const ToastCtx = createContext(() => {});
export const useToast = () => useContext(ToastCtx);

export function ToastProvider({ children }) {
  const [items, setItems] = useState([]);
  const toast = useCallback((message, variant = 'success') => {
    const id = Date.now() + Math.random();
    setItems((x) => [...x, { id, message, variant }]);
  }, []);
  const close = (id) => setItems((x) => x.filter((i) => i.id !== id));
  return (
    <ToastCtx.Provider value={toast}>
      {children}
      <ToastContainer position="top-end" className="p-3" style={{ zIndex: 2000, position: 'fixed' }}>
        {items.map((i) => (
          <Toast key={i.id} bg={i.variant} onClose={() => close(i.id)} delay={4500} autohide>
            <Toast.Body className={i.variant === 'warning' ? '' : 'text-white'}>{i.message}</Toast.Body>
          </Toast>
        ))}
      </ToastContainer>
    </ToastCtx.Provider>
  );
}
