// A label + input pair, so forms stay short and every input has a real label.
export default function Field({ label, id, children, ...inputProps }) {
  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      {children ?? <input id={id} {...inputProps} />}
    </div>
  );
}
