import java.util.Scanner;

class PCB {
    String name;
    int cputime = 0;            // 从第一次进入working后每轮+1，直到finish
    int needtime;
    int priority;
    String state = "ready";
    int roundTime = -1;         // 进程完成时的全局cputime
    int waitingTime = -1;       // 第一次进入working的时间
    boolean hasStarted = false; // 是否曾经进入过working状态
    PCB next;

    PCB(String name, int needtime, int priority) {
        this.name = name;
        this.needtime = needtime;
        this.priority = priority;
    }
}

public class PriorityScheduler {
    PCB head = null;
    PCB[] allProcesses = new PCB[5];
    int cputime = 0;

    public void inputProcesses() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("INPUT NAME , NEEDTIME AND PRIORITY");

        for (int i = 0; i < 5; i++) {
            System.out.printf("Process %d: ", i + 1);
            String name = "P" + (i + 1);
            int needtime = scanner.nextInt();
            int priority = scanner.nextInt();
            PCB pcb = new PCB(name, needtime, priority);
            allProcesses[i] = pcb;
            insertIntoQueue(pcb);
        }
    }

    private void insertIntoQueue(PCB pcb) {
        pcb.next = null;
        if (head == null || pcb.priority > head.priority) {
            pcb.next = head;
            head = pcb;
        } else {
            PCB current = head;
            while (current.next != null && current.next.priority >= pcb.priority) {
                current = current.next;
            }
            pcb.next = current.next;
            current.next = pcb;
        }
    }

    private void printStatus(PCB running) {
        System.out.println("NAME\tCPUTIME\tNEEDTIME\tPRIORITY\tSTATE");
        for (PCB pcb : allProcesses) {
            String state = pcb.state;
            if (pcb == running && !state.equals("finish")) {
                state = "working";
            }
            System.out.printf("%s\t%d\t%d\t\t%d\t\t%s\n",
                    pcb.name, pcb.cputime, pcb.needtime, pcb.priority, state);
        }
    }

    private void printFinalTimes() {
        System.out.println("\nNAME\tRoundTime\tWaitingTime");
        for (PCB pcb : allProcesses) {
            System.out.printf("%s\t%d\t\t%d\n", pcb.name, pcb.roundTime, pcb.waitingTime);
        }
    }

    public void runScheduler() {
        System.out.println("\nOUTPUT OF PRIORITY：");
        // 初始状态输出
        System.out.println("CPUTIME:" + cputime);
        printStatus(null);
        while (head != null) {
            PCB current = head;
            head = head.next;
            // 第一次开始运行，记录等待时间
            if (!current.hasStarted) {
                current.waitingTime = cputime;
                current.hasStarted = true;
            }
            // 设置状态为 working
            current.state = "working";
            // 如果 needtime 为 1，执行完就 finish
            if (current.needtime == 1) {
                current.needtime = 0;
                current.priority--;
                cputime++;
                for (PCB pcb : allProcesses) {
                    if (pcb.hasStarted && !pcb.state.equals("finish")) {
                        pcb.cputime++;
                    }
                }
                current.state = "finish";
                current.roundTime = cputime;
                System.out.println("\nCPUTIME:" + cputime);
                printStatus(current);
                continue;
            }
            // 正常执行一轮
            current.needtime--;
            current.priority--;
            cputime++;
            for (PCB pcb : allProcesses) {
                if (pcb.hasStarted && !pcb.state.equals("finish")) {
                    pcb.cputime++;
                }
            }
            System.out.println("\nCPUTIME:" + cputime);
            printStatus(current);
            // 是否完成
            if (current.needtime == 0) {
                current.state = "finish";
                current.roundTime = cputime;
            } else {
                current.state = "ready";
                insertIntoQueue(current);
            }
        }
        printFinalTimes();
    }

    public static void main(String[] args) {
        PriorityScheduler scheduler = new PriorityScheduler();
        scheduler.inputProcesses();
        scheduler.runScheduler();
    }
}