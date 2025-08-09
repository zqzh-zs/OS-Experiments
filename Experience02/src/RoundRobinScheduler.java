import java.util.*;

class PCB1 {
    String name;
    int needTime;
    int alreadyRunTime = 0;
    int cpuTime = 0;
    String state = "ready";
    PCB1 next;
    int waitingTime = -1;
    int roundTime = -1;
    boolean started = false;

    PCB1(String name, int needTime) {
        this.name = name;
        this.needTime = needTime;
    }
}

public class RoundRobinScheduler {
    static PCB1 head;
    static int globalCpuTime = 0;
    static int processCount = 5;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        PCB1[] processes = new PCB1[processCount];
        System.out.println("请输入5个进程的要求运行时间：");
        for (int i = 0; i < processCount; i++) {
            System.out.print("Q" + (i + 1) + " NEEDTIME: ");
            int needTime = scanner.nextInt();
            processes[i] = new PCB1("Q" + (i + 1), needTime);
        }

        // 构造循环链表
        for (int i = 0; i < processCount; i++) {
            processes[i].next = processes[(i + 1) % processCount];
        }
        head = processes[0];

        // 模拟轮转调度
        PCB1 current = head;
        System.out.println("\n========== ROUND ROBIN SCHEDULER START ==========");
        while (!allFinished(processes)) {
            System.out.println("CPUTIME:" + globalCpuTime);
            // 输出状态
            printProcessStates(processes, current.name);
            // 如果当前进程尚未完成，调度运行
            if (!current.state.equals("finish")) {
                if (!current.started) {
                    current.started = true;
                    current.waitingTime = globalCpuTime;
                }

                current.state = "working";
                current.alreadyRunTime += 1;
            }
            // 所有运行中进程 CPUtime +1（从第一次 working 开始）
            for (PCB1 pcb : processes) {
                if (pcb.started && !pcb.state.equals("finish")) {
                    pcb.cpuTime++;
                }
            }
            // 判断是否完成
            if (current.alreadyRunTime >= current.needTime) {
                current.state = "finish";
                current.roundTime = globalCpuTime + 1;
            } else {
                current.state = "ready";
            }
            // 指向下一个未完成进程
            do {
                current = current.next;
            } while (current.state.equals("finish") && !allFinished(processes));
            globalCpuTime++;
        }

        // 最终输出
        System.out.println("\n========== PROCESS FINISHED ==========");
        System.out.printf("%-5s %-10s %-12s\n", "NAME", "RoundTime", "WaitingTime");
        for (PCB1 pcb : processes) {
            System.out.printf("%-5s %-10d %-12d\n", pcb.name, pcb.roundTime, pcb.waitingTime);
        }
    }

    static boolean allFinished(PCB1[] processes) {
        for (PCB1 pcb : processes) {
            if (!pcb.state.equals("finish")) {
                return false;
            }
        }
        return true;
    }

    static void printProcessStates(PCB1[] processes, String workingName) {
        System.out.printf("%-5s %-10s %-16s %-10s %-10s\n", "NAME", "CPUtime", "ALREADYRUNTIME", "NEEDTIME", "STATE");
        for (PCB1 pcb : processes) {
            String displayState = pcb.state;
            if (pcb.name.equals(workingName) && !pcb.state.equals("finish")) {
                displayState = "working";
            }
            System.out.printf("%-5s %-10d %-16d %-10d %-10s\n",
                    pcb.name, pcb.cpuTime, pcb.alreadyRunTime, pcb.needTime, displayState);
        }
    }
}