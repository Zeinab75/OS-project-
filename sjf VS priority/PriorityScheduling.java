import java.util.*;

public class PriorityScheduling {

    // Preemptive results 
    List<GanttEntry> gantt    = new ArrayList<>();
    List<String>     queueLog = new ArrayList<>();
    double avgWT  = 0;
    double avgTAT = 0;
    double avgRT  = 0;

    //  Non-Preemptive result
    List<GanttEntry> ganttNP    = new ArrayList<>();
    List<String>     queueLogNP = new ArrayList<>();
    double avgWTNP  = 0;
    double avgTATNP = 0;
    double avgRTNP  = 0;

   
    //  Preemptive Priority  (original — unchanged logic)

    public void simulate(List<Process> original) {

        List<Process> procs = deepCopy(original);
        procs.sort(Comparator.comparingInt(p -> p.arrivalTime));

        int n    = procs.size();
        int done = 0;
        int time = 0;

        gantt.clear();
        queueLog.clear();

        String ganttPid   = null;
        int    ganttStart = 0;

        while (done < n) {

            List<Process> ready = new ArrayList<>();
            for (Process p : procs) {
                if (p.arrivalTime <= time && p.remainingTime > 0)
                    ready.add(p);
            }

            if (ready.isEmpty()) {
                if (ganttPid != null) {
                    gantt.add(new GanttEntry(ganttPid, ganttStart, time));
                    ganttPid = null;
                }
                int nextAt = Integer.MAX_VALUE;
                for (Process p : procs) {
                    if (p.remainingTime > 0 && p.arrivalTime > time)
                        nextAt = Math.min(nextAt, p.arrivalTime);
                }
                gantt.add(new GanttEntry("IDLE", time, nextAt));
                time = nextAt;
                continue;
            }

            ready.sort(Comparator.comparingInt((Process p) -> p.priority)
                                 .thenComparingInt(p -> p.arrivalTime)
                                 .thenComparing(p -> p.pid));

            Process current = ready.get(0);

            if (!current.pid.equals(ganttPid)) {
                StringBuilder snap = new StringBuilder("t=" + time + " | Ready: ");
                for (int i = 0; i < ready.size(); i++) {
                    if (i > 0) snap.append(", ");
                    snap.append(ready.get(i).pid)
                        .append("(PR=").append(ready.get(i).priority).append(")");
                }
                queueLog.add(snap.toString());
            }

            if (current.firstRun) {
                current.responseTime = time - current.arrivalTime;
                current.firstRun = false;
            }

            if (!current.pid.equals(ganttPid)) {
                if (ganttPid != null)
                    gantt.add(new GanttEntry(ganttPid, ganttStart, time));
                ganttPid   = current.pid;
                ganttStart = time;
            }

            current.remainingTime--;
            time++;

            if (current.remainingTime == 0) {
                gantt.add(new GanttEntry(ganttPid, ganttStart, time));
                ganttPid = null;

                current.completionTime  = time;
                current.turnaroundTime  = time - current.arrivalTime;
                current.waitingTime     = current.turnaroundTime - current.burstTime;
                done++;
            }
        }

        if (ganttPid != null)
            gantt.add(new GanttEntry(ganttPid, ganttStart, time));

        double sumWT = 0, sumTAT = 0, sumRT = 0;
        for (Process p : procs) {
            sumWT  += p.waitingTime;
            sumTAT += p.turnaroundTime;
            sumRT  += p.responseTime;
        }
        avgWT  = sumWT  / n;
        avgTAT = sumTAT / n;
        avgRT  = sumRT  / n;

        writeBack(original, procs);
    }

    //  Non-Preemptive Priority
   
    public void simulateNonPreemptive(List<Process> original) {

        List<Process> procs = deepCopy(original);
        procs.sort(Comparator.comparingInt(p -> p.arrivalTime));

        int n    = procs.size();
        int done = 0;
        int time = 0;

        ganttNP.clear();
        queueLogNP.clear();

        while (done < n) {

            List<Process> ready = new ArrayList<>();
            for (Process p : procs) {
                if (p.arrivalTime <= time && p.remainingTime > 0)
                    ready.add(p);
            }

            if (ready.isEmpty()) {
                int nextAt = Integer.MAX_VALUE;
                for (Process p : procs) {
                    if (p.remainingTime > 0 && p.arrivalTime > time)
                        nextAt = Math.min(nextAt, p.arrivalTime);
                }
                ganttNP.add(new GanttEntry("IDLE", time, nextAt));
                time = nextAt;
                continue;
            }

            // Pick highest priority (lowest number) — no preemption
            ready.sort(Comparator.comparingInt((Process p) -> p.priority)
                                 .thenComparingInt(p -> p.arrivalTime)
                                 .thenComparing(p -> p.pid));

            StringBuilder snap = new StringBuilder("t=" + time + " | Ready: ");
            for (int i = 0; i < ready.size(); i++) {
                if (i > 0) snap.append(", ");
                snap.append(ready.get(i).pid)
                    .append("(PR=").append(ready.get(i).priority).append(")");
            }
            queueLogNP.add(snap.toString());

            Process current = ready.get(0);

            if (current.firstRun) {
                current.responseTime = time - current.arrivalTime;
                current.firstRun = false;
            }

            int start = time;
            time += current.burstTime;
            current.remainingTime   = 0;
            current.completionTime  = time;
            current.turnaroundTime  = time - current.arrivalTime;
            current.waitingTime     = current.turnaroundTime - current.burstTime;

            ganttNP.add(new GanttEntry(current.pid, start, time));
            done++;
        }

        double sumWT = 0, sumTAT = 0, sumRT = 0;
        for (Process p : procs) {
            sumWT  += p.waitingTime;
            sumTAT += p.turnaroundTime;
            sumRT  += p.responseTime;
        }
        avgWTNP  = sumWT  / n;
        avgTATNP = sumTAT / n;
        avgRTNP  = sumRT  / n;

        writeBackNP(original, procs);
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private void writeBack(List<Process> original, List<Process> procs) {
        for (Process orig : original)
            for (Process sim : procs)
                if (orig.pid.equals(sim.pid)) {
                    orig.completionTime = sim.completionTime;
                    orig.waitingTime    = sim.waitingTime;
                    orig.turnaroundTime = sim.turnaroundTime;
                    orig.responseTime   = sim.responseTime;
                    break;
                }
    }

    private void writeBackNP(List<Process> original, List<Process> procs) {
        for (Process orig : original)
            for (Process sim : procs)
                if (orig.pid.equals(sim.pid)) {
                    orig.completionTimeNP = sim.completionTime;
                    orig.waitingTimeNP    = sim.waitingTime;
                    orig.turnaroundTimeNP = sim.turnaroundTime;
                    orig.responseTimeNP   = sim.responseTime;
                    break;
                }
    }

    private List<Process> deepCopy(List<Process> src) {
        List<Process> copy = new ArrayList<>();
        for (Process p : src)
            copy.add(new Process(p.pid, p.arrivalTime, p.burstTime, p.priority));
        return copy;
    }
}
