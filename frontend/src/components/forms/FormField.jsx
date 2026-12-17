export default function FormField({ label, name, register, errors, rules, type = 'text', options, col = 'col-md-6', ...rest }) {
  const error = errors?.[name]?.message;
  const id = `field-${name}`;
  const props = { id, ...register(name, rules), 'aria-invalid': !!error, ...rest };
  return (
    <div className={col}>
      <label className="form-label" htmlFor={id}>{label}{rules?.required && ' *'}</label>
      {type === 'select' ? (
        <select className={`form-select ${error ? 'is-invalid' : ''}`} {...props}>
          {options.map((o) => <option key={o.value} value={o.value}>{o.label}</option>)}
        </select>
      ) : type === 'textarea' ? (
        <textarea className={`form-control ${error ? 'is-invalid' : ''}`} rows={3} {...props} />
      ) : (
        <input type={type} className={`form-control ${error ? 'is-invalid' : ''}`} {...props} />
      )}
      {error && <div className="invalid-feedback d-block">{error}</div>}
    </div>
  );
}

export const required = (label, max) => ({
  required: `${label} is required`,
  validate: (v) => String(v).trim() !== '' || `${label} is required`,
  ...(max && { maxLength: { value: max, message: `At most ${max} characters` } }),
});
export const positiveInt = (label) => ({
  required: `${label} is required`,
  validate: (v) => (Number.isInteger(Number(v)) && Number(v) > 0) || `${label} must be a positive whole number`,
});
export const emailRules = {
  ...required('Email', 150),
  pattern: { value: /^[^\s@]+@[^\s@]+\.[^\s@]+$/, message: 'Enter a valid email address' },
};
export const phoneRules = {
  validate: (v) => !v?.trim() || (/^[0-9+()\- ]{7,20}$/.test(v) && v.replace(/\D/g, '').length >= 7 && v.replace(/\D/g, '').length <= 15)
    || 'Enter 7 to 15 digits (spaces, +, -, ( ) allowed)',
};
