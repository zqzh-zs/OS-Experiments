import java.util.*;

class PageTableEntry1 {
    int pageNumber;
    int flag; // 1: 在主存, 0: 不在主存
    int memoryBlockNumber;
    int modify; // 1: 被修改过, 0: 没有被修改
    String diskPosition;

    public PageTableEntry1(int pageNumber, int flag, int memoryBlockNumber, int modify, String diskPosition) {
        this.pageNumber = pageNumber;
        this.flag = flag;
        this.memoryBlockNumber = memoryBlockNumber;
        this.modify = modify;
        this.diskPosition = diskPosition;
    }

    public String toString() {
        return String.format("页号:%d 标志:%d 主存块号:%d 修改标志:%d 磁盘位置:%s",
                pageNumber, flag, memoryBlockNumber, modify, diskPosition);
    }
}

public class FIFOPageReplacement {
    static final int BLOCK_SIZE = 128;
    static final int MEMORY_SIZE = 4;
    static int[] memoryBlocks = {5, 8, 9, 1}; // 初始主存块
    static int[] P = {0, 1, 2, 3}; // 初始在主存中的页号
    static int pointer = 0;

    public static void main(String[] args) {
        // 初始化页表
        PageTableEntry1[] pageTable = new PageTableEntry1[7];
        pageTable[0] = new PageTableEntry1(0, 1, 8, 0, "011");
        pageTable[1] = new PageTableEntry1(1, 1, 9, 0, "012");
        pageTable[2] = new PageTableEntry1(2, 1, 10, 0, "013");
        pageTable[3] = new PageTableEntry1(3, 1, 1, 0, "021");
        pageTable[4] = new PageTableEntry1(4, 0, -1, 0, "022");
        pageTable[5] = new PageTableEntry1(5, 0, -1, 0, "023");
        pageTable[6] = new PageTableEntry1(6, 0, -1, 0, "121");

        // 打印初始页表
        System.out.println("📘 初始页表信息：");
        for (PageTableEntry1 entry : pageTable) {
            System.out.println(entry);
        }

        // 指令访问序列
        int[][] logicalAddresses = {
                {0, 70}, {1, 50}, {2, 15}, {3, 21},
                {0, 56}, {4, 53}, {5, 23}, {1, 37},
                {2, 78}, {4, 1}, {6, 40}, {6, 84}
        };

        System.out.println("\n🔍 开始页面访问模拟：\n");
        for (int[] addr : logicalAddresses) {
            int page = addr[0];
            int offset = addr[1];
            PageTableEntry1 entry = pageTable[page];
            if (entry.flag == 1) {
                int absoluteAddress = entry.memoryBlockNumber * BLOCK_SIZE + offset;
                System.out.println("✅ 访问页 " + page + " 成功，逻辑地址 (" + page + "," + offset + ") => 绝对地址：" + absoluteAddress);
                entry.modify = 1; // 模拟修改页面
            } else {
                System.out.println("⚠️ 缺页中断：页 " + page + " 不在主存（磁盘位置：" + entry.diskPosition + "）");
                // 替换页面
                int oldPage = P[pointer];
                PageTableEntry1 oldEntry = pageTable[oldPage];

                if (oldEntry.modify == 1) {
                    System.out.println("  🔁 调出页 " + oldPage + "（被修改过）");
                } else {
                    System.out.println("  🔁 覆盖页 " + oldPage + "（未修改）");
                }
                // 更新旧页
                oldEntry.flag = 0;
                oldEntry.memoryBlockNumber = -1;
                oldEntry.modify = 0;
                // 装入新页
                entry.flag = 1;
                entry.memoryBlockNumber = memoryBlocks[pointer];
                entry.modify = 1;
                System.out.println("  📥 装入页 " + page + " 到主存块 " + memoryBlocks[pointer]);
                // 更新 FIFO 队列
                P[pointer] = page;
                pointer = (pointer + 1) % MEMORY_SIZE;
            }
        }
        // 最终主存页面状态
        System.out.println("\n📦 执行结束后主存中的页面号数组 P：");
        for (int i = 0; i < P.length; i++) {
            System.out.println("P[" + i + "] = " + P[i]);
        }
    }
}