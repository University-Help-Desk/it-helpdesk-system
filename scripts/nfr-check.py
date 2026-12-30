#!/usr/bin/env python3
"""#43: measures NFR-01 (load) and NFR-02 (concurrent changes) against the local Docker Compose application.

Usage: python3 scripts/nfr-check.py <folder with compose.yaml> <output folder>
Deletes all data of the local demo database. Uses only the Python standard library.
"""
import http.cookiejar, json, re, statistics, subprocess, sys, threading, time, urllib.error, urllib.parse, urllib.request

BASE, PASSWORD = "http://localhost:8080", "helpdesk-demo-only"
USERS, REQUESTS, TICKETS, ROUNDS, PARALLEL, LIMIT_MS = 20, 50, 1000, 20, 10, 500


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *args):
        return None


class Session:
    """One browser session: cookies and the CSRF token."""

    def __init__(self, user):
        self.http = urllib.request.build_opener(
            urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()), NoRedirect)
        self.token = self.csrf("/login")
        status, location, _ = self.request("/login", username=user, password=PASSWORD)
        if status != 302 or "error" in (location or ""):
            sys.exit(f"STOP: sign-in of {user} failed ({status})")
        self.token = self.csrf("/tickets/new")

    def csrf(self, path):
        body = self.request(path)[2]
        found = re.search(r'name="_csrf"[^>]*value="([^"]+)"', body)
        if not found:
            sys.exit(f"STOP: no form token on {path}")
        return found[1]

    def request(self, path, **form):
        data = urllib.parse.urlencode({**form, "_csrf": self.token}).encode() if form else None
        try:
            with self.http.open(BASE + path, data, timeout=30) as answer:
                return answer.status, None, answer.read().decode()
        except urllib.error.HTTPError as error:
            return error.code, error.headers.get("Location"), error.read().decode(errors="replace")


def sql(folder, text):
    done = subprocess.run(["docker", "compose", "exec", "-T", "db", "sh", "-c",
                           'psql -X -q -At -v ON_ERROR_STOP=1 -U "$POSTGRES_USER" -d "$POSTGRES_DB"'],
                          cwd=folder, input=text, capture_output=True, text=True)
    if done.returncode:
        sys.exit("STOP: SQL: " + done.stderr[-500:])
    return done.stdout.strip()


def load_tickets(folder):
    """1,000 synthetic tickets: 500 per requester, 250 each Open, Assigned, In Progress and Resolved."""
    sql(folder, f"""
BEGIN;
TRUNCATE TABLE ticket_audit, tickets;
CREATE TEMP TABLE g AS SELECT gen_random_uuid() AS id, n, n % 4 AS s, now() - (n % 200) * interval '1 hour' AS at,
  CASE n / 4 % 2 WHEN 0 THEN 'a1' ELSE 'a2' END AS r, CASE n / 8 % 2 WHEN 0 THEN 'b1' ELSE 'b2' END AS t
  FROM generate_series(0, {TICKETS - 1}) n;
INSERT INTO tickets (id, title, description, category, request_type, location, blocks_workflow, priority, status,
  requester_id, assignee_id, created_at, status_changed_at, resolved_at, reopen_count, resolution_note)
SELECT id, 'Load ticket ' || n, 'Synthetic ticket for the load check.', 'HARDWARE', 'INCIDENT', 'Lab 1', FALSE,
  (ARRAY['LOW','MEDIUM','HIGH','CRITICAL'])[n / 4 % 4 + 1], (ARRAY['OPEN','ASSIGNED','IN_PROGRESS','RESOLVED'])[s + 1],
  ('00000000-0000-4000-8000-0000000000' || r)::uuid,
  CASE WHEN s > 0 THEN ('00000000-0000-4000-8000-0000000000' || t)::uuid END,
  at, at, CASE WHEN s = 3 THEN at END, 0, CASE WHEN s = 3 THEN 'Fixed' END FROM g;
INSERT INTO ticket_audit (ticket_id, occurred_at, action, from_status, to_status, note, actor_type, actor_id)
SELECT id, at, 'CREATED', NULL, 'OPEN', NULL, 'USER', ('00000000-0000-4000-8000-0000000000' || r)::uuid FROM g ORDER BY n;
INSERT INTO ticket_audit (ticket_id, occurred_at, action, from_status, to_status, new_value, actor_type, actor_id)
SELECT id, at, 'ASSIGNED', 'OPEN', 'ASSIGNED', '00000000-0000-4000-8000-0000000000' || t, 'USER',
  '00000000-0000-4000-8000-0000000000c1'::uuid FROM g WHERE s > 0 ORDER BY n;
INSERT INTO ticket_audit (ticket_id, occurred_at, action, from_status, to_status, note, actor_type, actor_id)
SELECT id, at, 'STATUS_CHANGED', 'ASSIGNED', 'IN_PROGRESS', NULL, 'USER', ('00000000-0000-4000-8000-0000000000' || t)::uuid
  FROM g WHERE s > 1 ORDER BY n;
INSERT INTO ticket_audit (ticket_id, occurred_at, action, from_status, to_status, note, actor_type, actor_id)
SELECT id, at, 'STATUS_CHANGED', 'IN_PROGRESS', 'RESOLVED', 'Fixed', 'USER', ('00000000-0000-4000-8000-0000000000' || t)::uuid
  FROM g WHERE s = 3 ORDER BY n;
COMMIT;
ANALYZE;""")
    count = int(sql(folder, "SELECT count(*) FROM tickets;"))
    if count != TICKETS:
        sys.exit(f"STOP: {count} tickets instead of {TICKETS}")


def together(actions):
    """Runs all actions at the same moment and returns their results."""
    results, gate = [None] * len(actions), threading.Barrier(len(actions))

    def run(i):
        gate.wait()
        results[i] = actions[i]()
    threads = [threading.Thread(target=run, args=(i,)) for i in range(len(actions))]
    [t.start() for t in threads]
    [t.join() for t in threads]
    return results


def p95(values):
    return sorted(values)[-(-95 * len(values) // 100) - 1]


def check_load():
    pages = {"/tickets": "requester1", "/manager/dashboard": "manager1"}
    users = [(list(pages)[i % 2], Session(list(pages.values())[i % 2])) for i in range(USERS)]

    def visit(path, session, count):
        times, errors = [], 0
        for _ in range(count):
            start = time.perf_counter()
            status = session.request(path)[0]
            times.append((time.perf_counter() - start) * 1000)
            errors += status != 200
        return path, times, errors
    together([lambda u=u: visit(*u, 10) for u in users])        # warm-up, not counted
    runs = together([lambda u=u: visit(*u, REQUESTS) for u in users])
    result = {}
    for path in [*pages, "all"]:
        chosen = [r for r in runs if path in (r[0], "all")]
        times = [t for r in chosen for t in r[1]]
        result[path] = {"requests": len(times), "errors": sum(r[2] for r in chosen),
                        "median_ms": round(statistics.median(times)), "p95_ms": round(p95(times)),
                        "max_ms": round(max(times))}
    return result


def check_conflicts(folder):
    managers, techs = [Session("manager1") for _ in range(PARALLEL)], [Session("tech1") for _ in range(PARALLEL)]
    result = {}
    for name, status, actions, where in (
            ("assign", "OPEN", managers, "action = 'ASSIGNED'"),
            ("resolve", "IN_PROGRESS", techs, "to_status = 'RESOLVED'")):
        owner = "" if status == "OPEN" else "AND assignee_id = '00000000-0000-4000-8000-0000000000b1'"
        rows = sql(folder, f"SELECT id || ' ' || version FROM tickets WHERE status = '{status}' {owner} "
                           f"ORDER BY id LIMIT {ROUNDS};").split("\n")
        good, server_errors = 0, 0
        for row in rows:
            ticket, version = row.split()
            answers = together([lambda s=s, i=i: s.request(
                f"/staff/tickets/{ticket}/{name}", version=version, technician=f"tech{i % 2 + 1}", note="Fixed")[0]
                for i, s in enumerate(actions)])
            server_errors += sum(a != 302 for a in answers)
            after = sql(folder, f"SELECT (SELECT version FROM tickets WHERE id = '{ticket}') || ' ' || "
                                f"(SELECT count(*) FROM ticket_audit WHERE ticket_id = '{ticket}' AND {where});")
            good += after == f"{int(version) + 1} 1"
        result[name] = {"rounds": len(rows), "parallel": PARALLEL, "exactly_one_update": good,
                        "unexpected_answers": server_errors}
    return result


def main():
    folder, out = sys.argv[1:3]
    print(f"{TICKETS} tickets are loaded ...")
    load_tickets(folder)
    load = check_load()
    print(json.dumps(load, indent=1))
    conflicts = check_conflicts(folder)
    print(json.dumps(conflicts, indent=1))
    env = urllib.request.Request(BASE + "/actuator/env")
    try:
        actuator = urllib.request.urlopen(env, timeout=10).status
    except urllib.error.HTTPError as error:
        actuator = error.code
    passed1 = load["all"]["p95_ms"] <= LIMIT_MS and load["all"]["errors"] == 0
    passed2 = all(c["exactly_one_update"] == c["rounds"] and not c["unexpected_answers"] for c in conflicts.values())
    json.dump({"load": load, "conflicts": conflicts, "actuator_env": actuator, "nfr01": passed1, "nfr02": passed2},
              open(out + "/nfr.json", "w"), indent=1)
    print("NFR-01", "OK" if passed1 else "NOT MET", "| NFR-02", "OK" if passed2 else "NOT MET", "| /actuator/env", actuator)


if __name__ == "__main__":
    main()
