import java.util.*;

public class ScenarioRunner {

    private SJF                sjf      = new SJF();
    private PriorityScheduling priority = new PriorityScheduling();


    public List<Process> sjfNPProcs;   
    public List<Process> sjfPProcs;    
    public List<Process> prPProcs;     
    public List<Process> prNPProcs;    

    public SJF                 sjfResult;
    public PriorityScheduling  priorityResult;

    public void run(List<Process> processes) {
        sjfNPProcs = copy(processes);
        sjfPProcs  = copy(processes);
        prPProcs   = copy(processes);
        prNPProcs  = copy(processes);

        sjf.simulate(sjfNPProcs);               
        sjf.simulatePreemptive(sjfPProcs);      
        priority.simulate(prPProcs);            
        priority.simulateNonPreemptive(prNPProcs); 

        sjfResult      = sjf;
        priorityResult = priority;
    }

    private List<Process> copy(List<Process> src) {
        List<Process> out = new ArrayList<>();
        for (Process p : src)
            out.add(new Process(p.pid, p.arrivalTime, p.burstTime, p.priority));
        return out;
    }
}
