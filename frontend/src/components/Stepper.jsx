/** Numbered progress steps (active = 1-based index). */
export default function Stepper({ steps, active }) {
  return (
    <div className="stepper">
      {steps.map((label, i) => (
        <div key={label} className={`step ${i + 1 === active ? 'active' : i + 1 < active ? 'done' : ''}`}>
          <div className="step-dot">{i + 1 < active ? '✓' : i + 1}</div>
          <div className="step-label">{label}</div>
        </div>
      ))}
    </div>
  );
}
