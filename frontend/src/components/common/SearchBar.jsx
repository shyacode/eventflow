export default function SearchBar({ value, onChange, placeholder = 'Search' }) {
  return (
    <div className="input-group" style={{ maxWidth: 320 }}>
      <span className="input-group-text"><i className="bi bi-search" /></span>
      <input type="search" className="form-control" value={value} placeholder={placeholder}
        aria-label={placeholder} onChange={(e) => onChange(e.target.value)} />
    </div>
  );
}
