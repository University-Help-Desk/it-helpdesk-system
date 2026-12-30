# Quick-Start User Guide

For requesters, technicians and IT managers. How to start the application: [setup guide](setup-guide.md).

Open <http://localhost:8080/> and choose **Sign in**. The demo accounts and their password are in the
[setup guide](setup-guide.md#sign-in-and-seeded-users-bl-25-25). To change the account, use **Sign out** at the
top right first.

## Requester (`requester1`, `requester2`)

1. **Report a problem.** Choose **Submit ticket**, fill in title, description, category, type and location, and submit.
   As the location, enter building and room, or `Remote / Online`. If a field is missing, the page names it and nothing is saved.
2. **Follow it.** **My tickets** lists only your own tickets. Click a title to see the status, the technician and the history.
3. **Act on it.** The ticket page shows only what is possible in the current status:

| Status | What you can do |
|---|---|
| Open, Assigned, In Progress | Cancel the ticket with a reason |
| Waiting for Requester | Answer the technician, then choose **I have answered, continue the work**; or cancel |
| Resolved | **Confirm and close** if it works, or **Reopen ticket** if it does not |
| Closed | **Reopen ticket** until the end of the 7th day after closing |

A ticket can be reopened twice. After that, submit a new ticket and mention the old ID.

**Automatic closing:** If a `Resolved` ticket is not confirmed within 7 calendar days, the system closes it automatically (`SR-10`). If a `Waiting for Requester` ticket receives no reply for 3 business days, the system closes it automatically (`SR-08`); it can still be reopened within the standard 7-calendar-day window.

You cannot choose the priority. The IT staff sets it.

## Technician (`tech1`, `tech2`)

1. Open **Staff queue**. **Unassigned open tickets** shows new work; **Claim ticket** assigns a ticket to you.
2. Under **My assigned tickets**, choose **Start work**.
3. If you need information, choose **Ask requester**. The deadline is paused until the work continues.
4. When it is fixed, write what you did in **Resolution note** and choose **Resolve**. The note is required.
5. If needed, use **Set priority**, or **Reassign** with a handover reason. The requester can read this reason in the history.

## IT manager (`manager1`)

1. **Staff queue** shows all tickets. Choose a technician and **Assign**; use **Set priority** for the priority.
2. **Dashboard** shows how many tickets are open, unassigned, overdue (red) and resolved today and this week.
3. To reopen a resolved or closed ticket, click its title and choose **Reopen ticket**. The limits above apply here too.

## Priorities and deadlines

| Priority | First response | Resolution |
|---|---|---|
| Critical | 15 minutes | 2 hours |
| High | 1 hour | 4 hours |
| Medium | 4 hours | 2 business days |
| Low | 1 business day | 5 business days |

Only business time counts (Monday to Friday, 08:30 to 17:30, without public holidays), except for a Critical
campus-wide outage, which counts around the clock.

## Messages

| Message | Meaning |
|---|---|
| E-01 | Not possible in this status, or someone changed the ticket in the meantime. Reload the page. |
| E-02 | Your role or account may not do this. |
| E-03 | A note or a reason is missing. |
| E-04 | The 7 days for reopening are over. Submit a new ticket. |
| E-05 | The ticket was already reopened twice. Submit a new ticket. |
| Ticket not found | The ID is wrong, or the ticket belongs to someone else. |
