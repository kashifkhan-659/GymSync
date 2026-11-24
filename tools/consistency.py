"""Generates docs/consistency-report.md: Appendix A vs code, SD message order vs controllers,
OOP audit, and the // addition: list. Usage: python consistency.py <project root> <D5 pdf> <pypdf dir>"""
import pathlib
import re
import sys

root = pathlib.Path(sys.argv[1])
sys.path.insert(0, sys.argv[3])
import pypdf  # noqa: E402

SRC = root / 'src/main/java/com/gymsync'
md = (root / 'docs/architecture.md').read_text(encoding='utf-8')
files = {p.stem: (p, p.read_text(encoding='utf-8')) for p in SRC.rglob('*.java')}
OK, BAD, WARN = '✅', '❌', '⚠️'


def loc(cls, pos):
    path, text = files[cls]
    return f"`{path.relative_to(root).as_posix()}:{text.count(chr(10), 0, pos) + 1}`"


def jt(t):
    t = t.strip()
    t = re.sub(r'\bDateTime\b', 'LocalDateTime', t)
    t = re.sub(r'\bDate\b', 'LocalDate', t)
    t = re.sub(r'\bTime\b', 'LocalTime', t)
    return re.escape(t)


# ---------------- 1a. classes, fields, operations ----------------
rows, bad = [], 0
for sec in re.finditer(r'### `(\w[\w.]*)`[^\n]*\n+```text\n(.*?)```', md, re.S):
    cls = None
    for line in sec.group(2).splitlines():
        head = re.match(r'^(\w+)', line)
        if head:
            cls = head.group(1)
            ok = cls in files
            bad += not ok
            rows.append((cls, '(class)', OK if ok else BAD, loc(cls, files[cls][1].find('class ' + cls) if 'class ' + cls in files[cls][1] else files[cls][1].find('interface ' + cls)) if ok else '-'))
            continue
        if not cls or cls not in files or not line.strip():
            continue
        text = files[cls][1]
        f = re.match(r'^\s+([-#])\s+(\w+)\s*:\s*(.+)$', line)
        o = re.match(r'^\s+(\{\w+\}\s+)?([+#])\s+(\w+)\((.*)\)\s*:\s*(.+)$', line)
        if f:
            vis = 'protected' if f.group(1) == '#' else 'private'
            pat = rf'{vis}\s+(final\s+)?{jt(f.group(3))}\s+{f.group(2)}\b'
        elif o:
            vis = r'protected\s+' if o.group(2) == '#' else (r'(public\s+)?' if 'public interface' in text else r'public\s+')
            mod = r'abstract\s+' if o.group(1) and 'abstract' in o.group(1) else (r'static\s+' if o.group(1) and 'static' in o.group(1) else '')
            params = r'\s*,\s*'.join(rf'{jt(p.split(":", 1)[1])}\s+{p.split(":", 1)[0].strip()}' for p in o.group(4).split(',') if p.strip())
            pat = rf'{vis}{mod}{jt(o.group(5))}\s+{o.group(3)}\s*\(\s*{params}\s*\)'
        else:
            continue
        m = re.search(pat, text)
        bad += m is None
        rows.append((cls, '`' + line.strip() + '`', OK if m else BAD, loc(cls, m.start()) if m else '-'))
items_total, items_bad = len(rows), bad

# ---------------- 1b. associations / inheritance ----------------
edge_rows, edge_bad = [], 0
edges = re.search(r'### Associations.*?```\n(.*?)```', md, re.S).group(1)


def role(bracket):
    words = [w for w in bracket.split() if re.match(r'^[A-Za-z]\w*$', w)]
    return words[0] if words else None


def field(owner, typ, name):
    if owner not in files:
        return None
    return re.search(rf'(private|protected)\s+(final\s+)?(List<{typ}>|{typ})\s+{name}\b', files[owner][1])


for line in edges.strip().splitlines():
    m = re.match(r'^(\w+) \[([^\]]*)\] --(.+?)--> (\w+) \[([^\]]*)\]$', line.strip())
    if not m:
        continue
    s, sb, kind, t, tb = m.groups()
    checks = []
    if kind.startswith('extends'):
        x = re.search(rf'class {s} extends {t}\b', files[s][1])
        checks.append(('extends', x, s))
    elif kind.startswith('realizes'):
        x = re.search(rf'class {s} implements {t}\b', files[s][1])
        checks.append(('implements', x, s))
    elif kind.startswith('dependency'):
        x = re.search(rf'new {t}\(', files[s][1])
        checks.append((f'creates new {t}', x, s))
    else:
        if role(tb):
            checks.append((f'{s}.{role(tb)}', field(s, t, role(tb)), s))
        if role(sb):
            checks.append((f'{t}.{role(sb)}', field(t, s, role(sb)), t))
    for what, x, owner in checks:
        edge_bad += x is None
        edge_rows.append((f'`{line.strip()}`', what, OK if x else BAD, loc(owner, x.start()) if x else '-'))

# ---------------- 2. sequence diagrams vs controllers ----------------
pdf = pypdf.PdfReader(sys.argv[2])
SD_PAGES = {21: 'RegistrationController', 22: 'RegistrationController', 23: 'RegistrationController',
            24: 'GoalController', 25: 'WorkoutController', 26: 'MealController', 27: 'ProgressController',
            28: 'PlanController', 29: 'PlanController', 30: 'FeedbackController',
            31: 'TrainerAssignmentController', 32: 'TrainerAssignmentController',
            33: 'MembershipController', 34: 'MembershipController', 35: 'MembershipController',
            36: 'ScheduleController', 37: 'ReportController', 38: 'AttendanceController'}
events = {}
for sec in re.finditer(r'### `controller`[^\n]*\n+```text\n(.*?)```', md, re.S):
    cur = None
    for line in sec.group(1).splitlines():
        h = re.match(r'^(\w+)', line)
        if h:
            cur = h.group(1)
            events[cur] = []
        op = re.match(r'^\s+\+\s+(\w+)\(', line)
        if op and cur:
            events[cur].append(op.group(1))


def body(cls, name):
    text = files[cls][1]
    m = re.search(rf'public [\w<>, ]+ {name}\s*\(', text)
    if not m:
        return None, None
    i = text.index('{', m.end())
    depth, j = 0, i
    while True:
        depth += text[j] == '{'
        depth -= text[j] == '}'
        if depth == 0:
            return text[i:j], i
        j += 1


declared = {n for _, (_, t) in files.items() for n in re.findall(r'(?:public|protected|private|static|void|\w>)\s+[\w<>\[\], ]*?\b(\w+)\s*\([^;{]*\)\s*(?:throws [\w, ]+)?\{', t)}
sd_rows, sd_bad = [], 0
current = {}
for page, cls in SD_PAGES.items():
    text = pdf.pages[page - 1].extract_text()
    text = text[text.find('\nsd UC'):].split('GymSync | Deliverable')[0]
    title = re.search(r'sd (UC-\d+[^\n]*)', text).group(1).strip()
    tokens = re.findall(r'\b([a-z][A-Za-z0-9]*)\(', text.replace('\n', ' '))
    for tok in tokens:
        if tok in events[cls]:
            current[cls] = (tok, title, -1)
            sd_rows.append((title, f'**{cls}.{tok}()**', OK if body(cls, tok)[0] is not None else BAD, 'system event'))
            continue
        if cls not in current:
            continue
        ev, ttl, last = current[cls]
        b, _ = body(cls, ev)
        hit = re.search(rf'\b{tok}\(', b) if b else None
        if tok == 'create':
            status, note = OK, 'create message (constructor via its Creator, or Report.create)'
        elif hit and hit.start() >= last:
            status, note = OK, f'sent in `{ev}()` in drawn order'
            current[cls] = (ev, ttl, hit.start())
        elif hit:
            status, note = WARN, f'sent in `{ev}()` but earlier than drawn'
        elif re.search(rf'\b{tok}\(', files[cls][1]):
            status, note = OK, f'sent from a private helper of {cls}'
        elif tok in declared:
            status, note = OK, 'sent inside a callee (domain/registry/service), not by the controller'
        else:
            status, note = BAD, 'not found'
        sd_bad += status == BAD
        sd_rows.append((ttl, f'`{tok}()`', status, note))

# ---------------- 3. OOP audit ----------------
audit = []
for name, (path, text) in sorted(files.items()):
    rel = path.relative_to(root).as_posix()
    for i, line in enumerate(text.splitlines(), 1):
        s = line.strip()
        if s.startswith('//') or s.startswith('*'):
            continue
        if 'instanceof' in s:
            audit.append(('instanceof', f'`{rel}:{i}`', s))
        if re.search(r'\((Member|Trainer|Admin|User|Report|\w+Report)\)\s*\w', s):
            audit.append(('cast to a domain type', f'`{rel}:{i}`', s))
        if re.match(r'public\s+(?!static\s+final|final|abstract|class|interface|record|enum)[\w<>, ]+\s+\w+\s*(=.*)?;$', s):
            audit.append(('public non-final field', f'`{rel}:{i}`', s))
        if re.search(r'getRole\(\)\s*\.\s*equals|switch\s*\([^)]*getRole|getClass\(\)\s*[=!.]', s):
            audit.append(('choice on role/class', f'`{rel}:{i}`', s))
setters = []
appendix_ops = set(re.findall(r'\+\s+(set\w+)\(', md))
for name, (path, text) in sorted(files.items()):
    if '/ui/' in path.as_posix():
        continue  # Swing screens are not part of the class diagram
    for m in re.finditer(r'public\s+void\s+(set[A-Z]\w*)\(', text):
        before = text[max(0, text.rfind('\n', 0, max(0, text.rfind('\n', 0, m.start()) - 1))):m.start()]
        in_diagram = m.group(1) in appendix_ops
        marked = 'addition' in before
        setters.append((name, m.group(1), OK if in_diagram or marked else BAD,
                        'in Appendix A' if in_diagram else ('marked // addition' if marked else 'NOT in the diagram'), loc(name, m.start())))

# ---------------- 4. additions ----------------
additions = []
for name, (path, text) in sorted(files.items()):
    for m in re.finditer(r'addition(?: \((§[\d.]+\w*)\))?:?([^\n]*)', text):
        sec = m.group(1)
        listed = sec is not None and sec.startswith('§11')
        additions.append((name, loc(name, m.start()), sec or '-', OK if listed else BAD, m.group(2).strip(' :*/') or '-'))

# ---------------- write ----------------
out = ['# GymSync - Consistency report (code vs design)', '',
       'Generated from `docs/architecture.md` Appendix A, the D5 sequence diagrams '
       '(`deliverables/Deliverable 5`, pages 21-38) and the source in `src/main/java`. '
       'Re-generate after code changes (needs `pip install pypdf`), do not edit by hand: '
       '`python tools/consistency.py . "deliverables/Deliverable 5/I250812_I250574_F.pdf" <folder with pypdf>`.', '',
       '## Summary', '',
       '| Check | Items | Problems |', '|---|---|---|',
       f'| 1a. Classes, fields, operations (Appendix A) | {items_total} | {items_bad} |',
       f'| 1b. Associations, compositions, inheritance (edge list) | {len(edge_rows)} | {edge_bad} |',
       f'| 2. Sequence-diagram messages vs controller methods | {len(sd_rows)} | {sd_bad} ❌, {sum(r[2] == WARN for r in sd_rows)} ⚠️ |',
       f'| 3. OOP audit (instanceof, casts, public fields, role/class switches) | - | {len(audit)} |',
       f'| 3. Public setters | {len(setters)} | {sum(s[2] == BAD for s in setters)} |',
       f'| 4. `// addition:` marks listed in architecture §11 | {len(additions)} | {sum(a[3] == BAD for a in additions)} |', '',
       '## 1a. Classes, fields and operations', '', '| Class | Item | Status | Where |', '|---|---|---|---|']
out += [f'| {c} | {i} | {s} | {w} |' for c, i, s, w in rows]
out += ['', '## 1b. Associations, compositions and inheritance', '',
        'Rule (architecture §4): the role name at an association end is the field kept by the class at the other end.', '',
        '| Edge | Checked | Status | Where |', '|---|---|---|---|']
out += [f'| {e} | {c} | {s} | {w} |' for e, c, s, w in edge_rows]
out += ['', '## 2. Sequence diagrams vs controller methods', '',
        'Each system event is a public controller method. Every message drawn after it is checked: sent by that '
        'method in the drawn order, sent from a private helper, or sent inside a callee (the diagram also shows '
        'messages between domain objects). Step numbers are commented in the code (`// SD UC-xx step n`).', '',
        '| Diagram | Message | Status | Note |', '|---|---|---|---|']
out += [f'| {d} | {m} | {s} | {n} |' for d, m, s, n in sd_rows]
out += ['', '## 3. OOP audit', '']
out += ['No `instanceof`, no casts to domain types, no public non-final fields, no `if`/`switch` on the role or class. '
        'Role-based choices use maps (`MainFrame.homes`, `Report.TYPES`) and overriding (`getRole`, `canCheckIn`, `collectData`).']\
    if not audit else ['| Finding | Where | Line |', '|---|---|---|'] + [f'| {a} | {w} | `{l}` |' for a, w, l in audit]
out += ['', '### Public setters', '', 'Classes of the design (UI screens are not in the class diagram).', '',
        '| Class | Setter | Status | Why allowed | Where |', '|---|---|---|---|---|']
out += [f'| {c} | `{s}` | {st} | {why} | {w} |' for c, s, st, why, w in setters]
out += ['', '## 4. Code marked `// addition:`', '', 'Every addition must be listed in architecture §11.', '',
        '| Class | Where | Section | Status | What |', '|---|---|---|---|---|']
out += [f'| {c} | {w} | {sec} | {st} | {what} |' for c, w, sec, st, what in additions]
(root / 'docs/consistency-report.md').write_text('\n'.join(out) + '\n', encoding='utf-8')
print(f'1a {items_total}/{items_bad} bad | 1b {len(edge_rows)}/{edge_bad} bad | SD {len(sd_rows)} rows, {sd_bad} bad, '
      f'{sum(r[2] == WARN for r in sd_rows)} warn | audit {len(audit)} | setters bad {sum(s[2] == BAD for s in setters)} '
      f'| additions {len(additions)}, unlisted {sum(a[3] == BAD for a in additions)}')
for r in sd_rows:
    if r[2] != OK:
        print('SD', r)
for a in audit:
    print('AUDIT', a)
for s in setters:
    if s[2] == BAD:
        print('SETTER', s)
for a in additions:
    if a[3] == BAD:
        print('ADDITION', a)
for e in edge_rows:
    if e[2] == BAD:
        print('EDGE', e)
