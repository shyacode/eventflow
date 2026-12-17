import { Area, AreaChart, Bar, BarChart, CartesianGrid, Cell, Line, LineChart, Pie, PieChart,
  ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { useTheme } from '../../context/ThemeContext';
import EmptyState from './EmptyState';

function usePalette() {
  const { theme } = useTheme();
  return theme === 'dark'
    ? { main: '#d08a98', grid: '#47303a', text: '#c0a6ae', card: '#27171e',
        status: { DRAFT: '#8d747c', UPCOMING: '#c4677f', ONGOING: '#e8c8c8', COMPLETED: '#8a5263', CANCELLED: '#c9a27e' } }
    : { main: '#762f46', grid: '#eadbd7', text: '#806b73', card: '#fff9f6',
        status: { DRAFT: '#b79a8f', UPCOMING: '#762f46', ONGOING: '#b97883', COMPLETED: '#431d2a', CANCELLED: '#d9a9a9' } };
}

/** Chart card with a title, an empty state and the same figures as a table for accessibility. */
export function ChartCard({ title, data, labelHeader = 'Name', children }) {
  const empty = !data?.some((d) => d.value > 0);
  return (
    <section className="card h-100">
      <div className="card-body">
        <h2 className="section-title">{title}</h2>
        {empty ? <EmptyState icon="bi-bar-chart" title="No data yet" /> : (
          <>
            {children}
            <details className="mt-2">
              <summary className="text-muted">View as table</summary>
              <table className="table table-sm mt-2">
                <thead><tr><th>{labelHeader}</th><th>Count</th></tr></thead>
                <tbody>{data.map((d) => <tr key={d.name}><td>{d.name}</td><td>{d.value}</td></tr>)}</tbody>
              </table>
            </details>
          </>
        )}
      </div>
    </section>
  );
}

function useCommon() {
  const p = usePalette();
  const tick = { fill: p.text, fontSize: 12 };
  const tooltip = <Tooltip cursor={{ fill: p.grid, opacity: 0.35 }} itemStyle={{ color: 'var(--text)' }}
    contentStyle={{ background: p.card, border: `1px solid ${p.grid}`, borderRadius: 8, color: 'var(--text)' }} />;
  return { p, tick, tooltip };
}

export function TrendChart({ data, area = false }) {
  const { p, tick, tooltip } = useCommon();
  const Chart = area ? AreaChart : LineChart;
  return (
    <ResponsiveContainer width="100%" height={240}>
      <Chart data={data} margin={{ left: -20, right: 8, top: 8 }}>
        <CartesianGrid stroke={p.grid} vertical={false} />
        <XAxis dataKey="name" tick={tick} tickLine={false} axisLine={{ stroke: p.grid }} />
        <YAxis allowDecimals={false} tick={tick} tickLine={false} axisLine={false} />
        {tooltip}
        {area
          ? <Area dataKey="value" name="Count" type="monotone" stroke={p.main} strokeWidth={2} fill={p.main} fillOpacity={0.18} isAnimationActive={false} />
          : <Line dataKey="value" name="Count" type="monotone" stroke={p.main} strokeWidth={2} dot={{ r: 4, fill: p.main }} isAnimationActive={false} />}
      </Chart>
    </ResponsiveContainer>
  );
}

export function RankChart({ data }) {
  const { p, tick, tooltip } = useCommon();
  const shorten = (s) => (s.length > 20 ? `${s.slice(0, 19)}…` : s);
  return (
    <ResponsiveContainer width="100%" height={Math.max(160, data.length * 36 + 30)}>
      <BarChart data={data} layout="vertical" margin={{ left: 8, right: 16 }}>
        <CartesianGrid stroke={p.grid} horizontal={false} />
        <XAxis type="number" allowDecimals={false} tick={tick} tickLine={false} axisLine={false} />
        <YAxis type="category" dataKey="name" width={130} tick={tick} tickFormatter={shorten} tickLine={false} axisLine={{ stroke: p.grid }} />
        {tooltip}
        <Bar dataKey="value" name="Count" fill={p.main} radius={[0, 4, 4, 0]} barSize={18} isAnimationActive={false} />
      </BarChart>
    </ResponsiveContainer>
  );
}

export function StatusDonut({ data }) {
  const { p, tooltip } = useCommon();
  const total = data.reduce((sum, d) => sum + d.value, 0);
  return (
    <>
      <ResponsiveContainer width="100%" height={200}>
        <PieChart>
          <Pie data={data.filter((d) => d.value > 0)} dataKey="value" nameKey="name" innerRadius={55} outerRadius={85}
            stroke={p.card} strokeWidth={2} isAnimationActive={false}>
            {data.filter((d) => d.value > 0).map((d) => <Cell key={d.name} fill={p.status[d.name]} />)}
          </Pie>
          {tooltip}
        </PieChart>
      </ResponsiveContainer>
      <ul className="list-unstyled d-flex flex-wrap justify-content-center gap-3 m-0">
        {data.map((d) => (
          <li key={d.name}>
            <span className="d-inline-block rounded-circle me-1" style={{ width: 10, height: 10, background: p.status[d.name] }} />
            {d.name.charAt(0) + d.name.slice(1).toLowerCase()} {d.value} ({total ? Math.round((d.value / total) * 100) : 0}%)
          </li>
        ))}
      </ul>
    </>
  );
}
