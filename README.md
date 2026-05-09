SJF vs Priority Scheduling — CPU Scheduling Simulator
A Java Swing desktop application that simulates and compares four CPU scheduling algorithms:
•	Shortest Job First (SJF — Non-Preemptive)
•	Shortest Remaining Time First (SJF — Preemptive)
•	Priority Scheduling (Non-Preemptive)
•	Priority Scheduling (Preemptive)
________________________________________
Project Overview
Item	Details
Algorithms	SJF (Preemptive & Non-Preemptive) vs Priority Scheduling (Preemptive & Non-Preemptive)
Main Focus	Comparing burst-time optimization against urgency-based scheduling under both preemptive and non-preemptive environments
Special Input	Priority value for each process
Language	Java (Swing GUI)
Course	Operating Systems — Category C4 Comparison Project
________________________________________
How to Run
Requirements: Java 8 or newer
# 1. Compile all files
javac *.java

# 2. Run the application
java MainWindow
________________________________________
File Structure
File	Role
Process.java	Stores process data (PID, AT, BT, Priority) and computed metrics (WT, TAT, RT, CT) for all algorithms
GanttEntry.java	Represents one block on a Gantt chart (pid, start time, end time)
SJF.java	Implements both Non-Preemptive SJF and Preemptive SJF (SRTF) scheduling
PriorityScheduling.java	Implements both Preemptive and Non-Preemptive Priority Scheduling
ScenarioRunner.java	Runs all four algorithm variants on the same process list and stores all results
GanttPanel.java	Custom painted Gantt chart component drawn with Java2D
MainWindow.java	Main GUI window — assembles all panels and handles simulation
________________________________________
Interface Sections
Section	Description
Input Panel	Enter PID, Arrival Time, Burst Time, and Priority for each process
Add / Remove Buttons	Dynamically add or remove process rows
Run Simulation	Validates input and runs all four algorithms
Clear	Clears all input and output
Scenario Buttons	Load predefined test scenarios instantly
Gantt Chart (SJF NP)	Visual timeline of Non-Preemptive SJF execution
Gantt Chart (SJF P)	Visual timeline of Preemptive SJF (SRTF) execution
Gantt Chart (Priority NP)	Visual timeline of Non-Preemptive Priority execution
Gantt Chart (Priority P)	Visual timeline of Preemptive Priority execution
Ready Queue Log	Snapshot of the ready queue at each scheduling decision point
Results Tables	Per-process AT, BT, Priority, CT, TAT, WT, RT + averages for each algorithm
Comparison Summary	Side-by-side metric comparison with winner highlighted
Final Conclusion	Auto-generated analysis and recommendation
________________________________________
Metrics Calculated
Metric	Formula	Meaning
CT (Completion Time)	Finish Time	Time when process execution completes
TAT (Turnaround Time)	CT − Arrival Time	Total time spent in system
WT (Waiting Time)	TAT − Burst Time	Total waiting time in ready queue
RT (Response Time)	First CPU Time − Arrival Time	Delay before first execution
Avg WT / TAT / RT	Sum ÷ Number of Processes	Overall algorithm efficiency
________________________________________
Algorithm Rules
SJF (Non-Preemptive)
•	At each scheduling decision point, select the process with the shortest burst time among arrived processes
•	Once selected, the process runs until completion
•	No interruption is allowed
•	Tie-break: lower Process ID wins
•	Idle handling: CPU jumps to next arrival if no process is ready
________________________________________
SJF (Preemptive — SRTF)
•	At every time unit, the scheduler selects the process with the shortest remaining burst time
•	If a newly arrived process has a shorter remaining time, the current process is preempted immediately
•	Tie-break: lower remaining time first, then lower Process ID
•	Idle handling: CPU advances to next arrival if ready queue is empty
________________________________________
Priority Scheduling (Non-Preemptive)
•	At each scheduling decision point, select the process with the highest priority (lowest priority number)
•	Once selected, the process runs until completion
•	No interruption is allowed
•	Tie-break: lower priority number first, then lower Process ID
•	Idle handling: CPU jumps to next arrival if no process is ready
________________________________________
Priority Scheduling (Preemptive)
•	At every time unit, the scheduler selects the highest-priority process currently available
•	If a newly arrived process has a higher priority, the current process is preempted immediately
•	Priority value 1 represents the highest priority
•	Tie-break: lower priority number first, then lower Process ID
•	Idle handling: CPU advances to next arrival if ready queue is empty
________________________________________
Input Validation
The application validates all input before simulation and rejects:
Validation	Rule
Empty PID	PID field cannot be blank
Duplicate PID	Each process must have a unique ID
Arrival Time	Must be an integer ≥ 0
Burst Time	Must be an integer ≥ 1
Priority	Must be an integer between 1 and 10 (1 = highest priority)
Non-integer Input	Caught and displayed as a clear error message
Empty Table	At least 1 process required before running
________________________________________
Test Scenarios
Scenario	Description
A — Basic Mixed	Different arrival times, burst times, and priorities
B — Conflict Case	A short low-priority job vs a long high-priority job — algorithms behave differently
C — Starvation Case	Demonstrates starvation in SJF or Priority scheduling
D — Validation Demo	Invalid inputs (negative AT, BT=0, duplicate PID, invalid priority)
________________________________________
Comparison Focus
Question	Answer
Which minimizes average WT/TAT?	SJF and SRTF generally produce the lowest averages
Which serves urgent processes better?	Priority Scheduling
Which responds faster to new short jobs?	Preemptive SJF (SRTF)
Which responds faster to urgent arrivals?	Preemptive Priority
Which risks starvation most?	SRTF and Priority may starve long or low-priority processes
When do preemptive and non-preemptive versions differ?	When new processes arrive during execution
________________________________________
Conclusion Template (Auto-Generated in App)
After each simulation, the application generates a final analysis covering:
•	Which algorithm performed best on WT, TAT, and RT
•	Effects of preemption on responsiveness
•	Starvation and fairness analysis
•	Impact of burst time vs priority on scheduling order
•	Recommendation for the tested workload

