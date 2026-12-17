#!/usr/bin/env node
/* eslint-disable no-console */
/**
 * EventFlow native-binary audit (no dependencies, plain Node.js).
 *
 * Why: Windows Smart App Control (SAC) blocks unsigned / untrusted native code such as the
 * .node files shipped by Rollup, Rolldown, esbuild, SWC, lightningcss, etc.
 *
 * What it checks
 *   1. package.json          direct dependencies that are known to ship native code.
 *   2. package-lock.json     every package npm would install on THIS platform, flagged when it
 *                            has an install script, is a platform-specific binary package
 *                            (os/cpu fields), is a node-gyp package, or matches a known native name.
 *   3. node_modules/         the real files on disk: native extensions (.node .dll .exe .sys ...)
 *                            and any file whose bytes start like a Windows executable (MZ + PE header),
 *                            even if it has a misleading extension.
 *
 * Usage
 *   node scripts/audit-native-deps.cjs              run all checks
 *   node scripts/audit-native-deps.cjs --lock-only  skip the node_modules scan
 *   node scripts/audit-native-deps.cjs --modules-only
 *   node scripts/audit-native-deps.cjs --platform=win32 --arch=x64   audit for another target
 *   node scripts/audit-native-deps.cjs --json       machine-readable output
 *
 * Exit code: 0 = nothing flagged, 1 = something flagged, 2 = nothing could be audited.
 * See README.md ("What the audit cannot tell you") for limitations.
 */
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
const args = process.argv.slice(2);
const flag = (name) => args.includes(name);
const opt = (name, fallback) => {
  const hit = args.find((a) => a.startsWith(`${name}=`));
  return hit ? hit.slice(name.length + 1) : fallback;
};
const AS_JSON = flag('--json');
const LOCK_ONLY = flag('--lock-only');
const MODULES_ONLY = flag('--modules-only');
const PLATFORM = opt('--platform', process.platform);
const ARCH = opt('--arch', process.arch);

// Tools / packages that ship or download native code. Matching is on the package name.
const NATIVE_NAME_PATTERNS = [
  /^esbuild$/, /^@esbuild\//, /^esbuild-/,
  /^rollup$/, /^@rollup\/rollup-/,
  /^rolldown$/, /^@rolldown\/binding-/,
  /^vite$/, /^vitest$/,
  /^@swc\//, /^swc$/,
  /^lightningcss/, /^@parcel\/(watcher|css|bundler)/,
  /^sass-embedded/, /^node-sass$/,
  /^sharp$/, /^@img\/sharp-/, /^canvas$/, /^@napi-rs\//, /^@unrs\/resolver-binding-/, /^unrs-resolver$/,
  /^napi-/, /^node-gyp$/, /^node-gyp-build$/, /^node-pre-gyp$/, /^@mapbox\/node-pre-gyp$/, /^prebuild-install$/,
  /^bindings$/, /^node-addon-api$/, /^fsevents$/, /^bufferutil$/, /^utf-8-validate$/,
  /^@next\/swc-/, /^@biomejs\//, /^@oxc-(?!project\/types$)/, /^oxc-/, /^bun$/, /^deno$/,
];

const NATIVE_EXTENSIONS = new Set(['.node', '.dll', '.exe', '.sys', '.ocx', '.msi', '.scr', '.cpl', '.pyd', '.dylib', '.so']);
const SCRIPT_EXTENSIONS = new Set(['.bat', '.cmd', '.ps1', '.vbs']);
const INFO_EXTENSIONS = new Set(['.wasm']);

const findings = { directDependencies: [], lockfile: [], files: [], info: [], notes: [] };

// ---------- helpers
const readJson = (file) => {
  try { return JSON.parse(fs.readFileSync(file, 'utf8')); } catch { return null; }
};
const nameFromLockPath = (key) => key.slice(key.lastIndexOf('node_modules/') + 'node_modules/'.length);
const matchesNative = (name) => NATIVE_NAME_PATTERNS.some((re) => re.test(name));

/** npm semantics for "os"/"cpu": allow-list entries, or deny-list entries prefixed with "!". */
function allowedOn(list, value) {
  if (!Array.isArray(list) || list.length === 0) return true;
  const deny = list.filter((x) => x.startsWith('!')).map((x) => x.slice(1));
  const allow = list.filter((x) => !x.startsWith('!'));
  if (deny.includes(value)) return false;
  return allow.length === 0 || allow.includes(value);
}

// ---------- 1. package.json
function auditPackageJson() {
  const pkg = readJson(path.join(ROOT, 'package.json'));
  if (!pkg) { findings.notes.push('package.json not found or unreadable.'); return false; }
  for (const section of ['dependencies', 'devDependencies', 'optionalDependencies']) {
    for (const name of Object.keys(pkg[section] || {})) {
      if (matchesNative(name)) findings.directDependencies.push({ name, section, reason: 'known native/native-adjacent package' });
    }
  }
  return true;
}

// ---------- 2. package-lock.json
function auditLockfile() {
  const lockPath = path.join(ROOT, 'package-lock.json');
  const lock = readJson(lockPath);
  if (!lock || !lock.packages) {
    findings.notes.push('package-lock.json not found (run "npm install" first) - lockfile check skipped.');
    return false;
  }
  let installable = 0;
  let skipped = 0;
  for (const [key, meta] of Object.entries(lock.packages)) {
    if (!key) continue; // root project
    const name = meta.name || nameFromLockPath(key);
    const onThisPlatform = allowedOn(meta.os, PLATFORM) && allowedOn(meta.cpu, ARCH);
    if (!onThisPlatform) { skipped += 1; continue; }
    installable += 1;
    const reasons = [];
    if (meta.hasInstallScript) reasons.push('has an install script (can download or compile binaries)');
    if (meta.gypfile) reasons.push('node-gyp package (compiles native code)');
    if (Array.isArray(meta.os) && meta.os.length) reasons.push(`platform-specific package (os=${meta.os.join('|')}${meta.cpu ? `, cpu=${meta.cpu.join('|')}` : ''})`);
    else if (Array.isArray(meta.cpu) && meta.cpu.length) reasons.push(`cpu-specific package (cpu=${meta.cpu.join('|')})`);
    if (matchesNative(name)) reasons.push('name matches a known native tool');
    if (reasons.length) {
      findings.lockfile.push({ name, version: meta.version, path: key, optional: !!meta.optional, dev: !!(meta.dev || meta.devOptional), reasons });
    }
  }
  findings.notes.push(`Lockfile: ${installable} packages would install on ${PLATFORM}-${ARCH}; ${skipped} are for other platforms and were ignored.`);
  return true;
}

// ---------- 3. node_modules scan
function isWindowsPortableExecutable(file) {
  let fd;
  try {
    fd = fs.openSync(file, 'r');
    const head = Buffer.alloc(64);
    if (fs.readSync(fd, head, 0, 64, 0) < 64 || head[0] !== 0x4d || head[1] !== 0x5a) return false; // "MZ"
    const peOffset = head.readUInt32LE(0x3c);
    const sig = Buffer.alloc(4);
    if (peOffset > 0 && fs.readSync(fd, sig, 0, 4, peOffset) === 4) return sig.equals(Buffer.from([0x50, 0x45, 0, 0])); // "PE\0\0"
    return false;
  } catch { return false; } finally { if (fd !== undefined) fs.closeSync(fd); }
}

function scanNodeModules() {
  const base = path.join(ROOT, 'node_modules');
  if (!fs.existsSync(base)) {
    findings.notes.push('node_modules not found (run "npm install" first) - disk scan skipped.');
    return false;
  }
  let scanned = 0;
  const walk = (dir) => {
    let entries;
    try { entries = fs.readdirSync(dir, { withFileTypes: true }); } catch { return; }
    for (const entry of entries) {
      const full = path.join(dir, entry.name);
      if (entry.isSymbolicLink()) continue;
      if (entry.isDirectory()) { walk(full); continue; }
      if (!entry.isFile()) continue;
      scanned += 1;
      const rel = path.relative(ROOT, full).split(path.sep).join('/');
      const ext = path.extname(entry.name).toLowerCase();
      // npm's own command shims live in node_modules/.bin; they are generated, not shipped binaries.
      const inBin = rel.startsWith('node_modules/.bin/');
      if (NATIVE_EXTENSIONS.has(ext)) findings.files.push({ file: rel, kind: `native extension ${ext}` });
      else if (!inBin && SCRIPT_EXTENSIONS.has(ext)) findings.info.push({ file: rel, kind: `script (${ext})` });
      else if (INFO_EXTENSIONS.has(ext)) findings.info.push({ file: rel, kind: 'WebAssembly module (not native code)' });
      else if (!inBin && !['.js', '.cjs', '.mjs', '.json', '.md', '.map', '.ts', '.css', '.txt', '.d.ts'].includes(ext) && isWindowsPortableExecutable(full)) {
        findings.files.push({ file: rel, kind: 'Windows executable header (MZ/PE) with a non-standard extension' });
      } else if (ext === '.js' && isWindowsPortableExecutable(full)) {
        findings.files.push({ file: rel, kind: 'Windows executable header (MZ/PE) disguised as .js' });
      }
    }
  };
  walk(base);
  findings.notes.push(`node_modules: scanned ${scanned} files.`);
  return true;
}

// ---------- run
// Only the lockfile check and the disk scan count as "audited"; package.json alone is too weak a signal.
const ran = [];
if (!MODULES_ONLY) { auditPackageJson(); ran.push(auditLockfile()); }
if (!LOCK_ONLY) ran.push(scanNodeModules());

const flagged = findings.directDependencies.length + findings.lockfile.length + findings.files.length;
const exitCode = ran.some(Boolean) ? (flagged ? 1 : 0) : 2;

if (AS_JSON) {
  console.log(JSON.stringify({ platform: `${PLATFORM}-${ARCH}`, flagged, exitCode, ...findings }, null, 2));
  process.exit(exitCode);
}

console.log(`EventFlow native-binary audit  (target: ${PLATFORM}-${ARCH}, node ${process.version})`);
console.log('-'.repeat(78));
findings.notes.forEach((n) => console.log(`note: ${n}`));
const section = (title, rows, render) => {
  console.log(`\n${title}: ${rows.length}`);
  rows.forEach((r) => console.log(`  - ${render(r)}`));
};
section('Direct dependencies known to ship native code', findings.directDependencies, (r) => `${r.name} (${r.section}) - ${r.reason}`);
section('Lockfile packages flagged', findings.lockfile, (r) => `${r.name}@${r.version}${r.dev ? ' [dev]' : ''}${r.optional ? ' [optional]' : ''}: ${r.reasons.join('; ')}`);
section('Files on disk flagged', findings.files, (r) => `${r.file}  <-  ${r.kind}`);
if (findings.info.length) section('Informational (not flagged)', findings.info.slice(0, 25), (r) => `${r.file}  <-  ${r.kind}`);
if (findings.info.length > 25) console.log(`  ... and ${findings.info.length - 25} more (use --json to see all)`);

console.log('\n' + '-'.repeat(78));
if (exitCode === 2) console.log('RESULT: nothing could be audited. Run "npm install" first, then run this again.');
else if (flagged) console.log(`RESULT: ${flagged} item(s) flagged. Review them before trusting this install under Smart App Control.`);
else console.log('RESULT: nothing flagged. This does NOT prove Smart App Control will accept every file - see README "What the audit cannot tell you".');
process.exit(exitCode);
